package com.example.data.remote

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.catalog.EvPhotoRegistry
import com.example.domain.model.EvVehicle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private const val TAG = "EvPhotoResolver"
private const val PREFS_NAME = "findev_real_photos_v1"
private const val USER_AGENT = "FindEV/1.0 (https://findev.app; android-client)"

object FindEvHttp {
  val client: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .followRedirects(true)
      .addInterceptor { chain ->
        val req = chain.request().newBuilder()
          .header("User-Agent", USER_AGENT)
          .header("Accept", "application/json, image/*")
          .build()
        chain.proceed(req)
      }
      .build()
  }

  @Volatile
  private var cachedImageLoader: ImageLoader? = null

  fun imageLoader(context: Context): ImageLoader {
    val existing = cachedImageLoader
    if (existing != null) return existing
    return synchronized(this) {
      cachedImageLoader ?: ImageLoader.Builder(context.applicationContext)
        .okHttpClient(client)
        .memoryCache {
          MemoryCache.Builder(context.applicationContext)
            .maxSizePercent(0.22)
            .build()
        }
        .diskCache {
          DiskCache.Builder()
            .directory(File(context.applicationContext.cacheDir, "ev_real_photo_cache"))
            .maxSizeBytes(96L * 1024L * 1024L)
            .build()
        }
        .crossfade(true)
        .build()
        .also { cachedImageLoader = it }
    }
  }
}

object EvPhotoResolver {
  private val _photoUrls = MutableStateFlow<Map<String, String>>(emptyMap())
  val photoUrls: StateFlow<Map<String, String>> = _photoUrls.asStateFlow()

  private val prewarmMutex = Mutex()
  private val inFlightIds = ConcurrentHashMap.newKeySet<String>()
  private val failedUrlsByVehicle = ConcurrentHashMap<String, MutableSet<String>>()
  private val exhaustedFallbackIds = ConcurrentHashMap.newKeySet<String>()
  @Volatile
  private var prefsLoaded = false

  private fun prefs(context: Context): SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun ensurePrefsLoaded(context: Context) {
    if (prefsLoaded) return
    synchronized(this) {
      if (prefsLoaded) return
      val stored = prefs(context).all.mapNotNull { (k, v) ->
        val str = v as? String
        if (str != null && str.startsWith("https://")) k to str else null
      }.toMap()
      val seeded = buildMap {
        EvPhotoRegistry.entries.keys.forEach { id ->
          EvPhotoRegistry.directPhotoUrl(id)?.let { put(id, it) }
        }
        putAll(stored)
      }
      _photoUrls.value = seeded
      prefsLoaded = true
    }
  }

  fun currentUrlFor(vehicle: EvVehicle): String? {
    val fromResolver = _photoUrls.value[vehicle.id]
    if (!fromResolver.isNullOrBlank() && !isFailedUrl(vehicle.id, fromResolver)) {
      return fromResolver
    }
    val fromModel = vehicle.imageUrl
    if (fromModel.isNotBlank() && !isFailedUrl(vehicle.id, fromModel)) {
      return fromModel
    }
    val fromRegistry = EvPhotoRegistry.directPhotoUrl(vehicle.id)
    if (!fromRegistry.isNullOrBlank() && !isFailedUrl(vehicle.id, fromRegistry)) {
      return fromRegistry
    }
    return null
  }

  private fun isFailedUrl(vehicleId: String, url: String): Boolean =
    failedUrlsByVehicle[vehicleId]?.contains(url) == true

  suspend fun prewarmCatalog(context: Context, vehicles: List<EvVehicle>) {
    ensurePrefsLoaded(context)
    prewarmMutex.withLock {
      withContext(Dispatchers.IO) {
        val current = _photoUrls.value
        val unresolved = vehicles.filter { ev ->
          val existing = current[ev.id] ?: ev.imageUrl.takeIf { it.isNotBlank() }
          existing.isNullOrBlank()
        }
        if (unresolved.isEmpty()) return@withContext

        val byWikiTitle = mutableMapOf<String, MutableList<EvVehicle>>()
        unresolved.forEach { ev ->
          val title = EvPhotoRegistry.specFor(ev).wikiTitle.replace('_', ' ')
          byWikiTitle.getOrPut(title) { mutableListOf() }.add(ev)
        }

        val discovered = mutableMapOf<String, String>()
        val chunks = byWikiTitle.keys.toList().chunked(40)
        for (chunk in chunks) {
          runCatching {
            val resolvedMap = fetchWikipediaBatchThumbnails(chunk)
            chunk.forEach { requestedTitle ->
              val thumbUrl = resolvedMap[requestedTitle]
              if (!thumbUrl.isNullOrBlank()) {
                byWikiTitle[requestedTitle]?.forEach { ev ->
                  if (!isFailedUrl(ev.id, thumbUrl)) {
                    discovered[ev.id] = thumbUrl
                  }
                }
              }
            }
          }.onFailure { e ->
            Log.w(TAG, "Batch Wikipedia thumbnail fetch error: ${e.message}")
          }
        }

        if (discovered.isNotEmpty()) {
          saveDiscoveredUrls(context, discovered)
        }
      }
    }
  }

  suspend fun resolveForVehicle(
    context: Context,
    vehicle: EvVehicle,
    forceRefresh: Boolean = false,
  ) {
    ensurePrefsLoaded(context)
    if (!forceRefresh && currentUrlFor(vehicle) != null) return
    if (!forceRefresh && exhaustedFallbackIds.contains(vehicle.id)) return
    if (!inFlightIds.add(vehicle.id)) return

    try {
      withContext(Dispatchers.IO) {
        val spec = EvPhotoRegistry.specFor(vehicle)
        val candidates = mutableListOf<String>()

        // 1. Wikipedia exact article pageimage
        if (!forceRefresh) {
          val batch = runCatching {
            fetchWikipediaBatchThumbnails(listOf(spec.wikiTitle.replace('_', ' ')))
          }.getOrDefault(emptyMap())
          batch.values.forEach { if (isAcceptablePhotoUrl(it)) candidates += it }
        }

        // 2. Wikipedia Article Search with pageimage
        if (candidates.none { !isFailedUrl(vehicle.id, it) }) {
          runCatching {
            fetchWikipediaSearchThumbnail(spec.commonsQuery)
          }.getOrNull()?.let { if (isAcceptablePhotoUrl(it)) candidates += it }
        }

        // 3. Wikimedia Commons File Search (most reliable for newer 2025/2026 & Indian 2-wheelers)
        if (candidates.none { !isFailedUrl(vehicle.id, it) }) {
          runCatching {
            fetchWikimediaCommonsPhoto(spec.commonsQuery)
          }.getOrNull()?.let { if (isAcceptablePhotoUrl(it)) candidates += it }
        }

        // 4. Broad model search on Wikimedia Commons
        if (candidates.none { !isFailedUrl(vehicle.id, it) }) {
          runCatching {
            fetchWikimediaCommonsPhoto("${vehicle.brand} ${vehicle.model}")
          }.getOrNull()?.let { if (isAcceptablePhotoUrl(it)) candidates += it }
        }

        val chosen = candidates.firstOrNull { !isFailedUrl(vehicle.id, it) }
        if (chosen != null) {
          saveDiscoveredUrls(context, mapOf(vehicle.id to chosen))
        } else {
          exhaustedFallbackIds.add(vehicle.id)
        }
      }
    } finally {
      inFlightIds.remove(vehicle.id)
    }
  }

  suspend fun reportFailedUrl(context: Context, vehicle: EvVehicle, failedUrl: String) {
    failedUrlsByVehicle.getOrPut(vehicle.id) { ConcurrentHashMap.newKeySet() }.add(failedUrl)
    _photoUrls.update { map ->
      if (map[vehicle.id] == failedUrl) map - vehicle.id else map
    }
    prefs(context).edit().remove(vehicle.id).apply()
    exhaustedFallbackIds.remove(vehicle.id)
    resolveForVehicle(context, vehicle, forceRefresh = true)
  }

  private fun saveDiscoveredUrls(context: Context, discovered: Map<String, String>) {
    if (discovered.isEmpty()) return
    _photoUrls.update { existing -> existing + discovered }
    val editor = prefs(context).edit()
    discovered.forEach { (id, url) -> editor.putString(id, url) }
    editor.apply()
  }

  private fun fetchWikipediaBatchThumbnails(titles: List<String>): Map<String, String> {
    if (titles.isEmpty()) return emptyMap()
    val joined = titles.joinToString("|")
    val encoded = URLEncoder.encode(joined, "UTF-8")
    val url = "https://en.wikipedia.org/w/api.php?action=query&titles=$encoded" +
      "&prop=pageimages&piprop=thumbnail&pithumbsize=800&redirects=1&format=json"

    val body = executeGet(url) ?: return emptyMap()
    val json = JSONObject(body)
    val query = json.optJSONObject("query") ?: return emptyMap()

    val normalizedMap = mutableMapOf<String, String>()
    query.optJSONArray("normalized")?.let { arr ->
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        normalizedMap[obj.getString("from")] = obj.getString("to")
      }
    }
    val redirectsMap = mutableMapOf<String, String>()
    query.optJSONArray("redirects")?.let { arr ->
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        redirectsMap[obj.getString("from")] = obj.getString("to")
      }
    }

    val titleToThumb = mutableMapOf<String, String>()
    val pages = query.optJSONObject("pages") ?: return emptyMap()
    val keys = pages.keys()
    while (keys.hasNext()) {
      val key = keys.next()
      val page = pages.optJSONObject(key) ?: continue
      val pageTitle = page.optString("title")
      val thumb = page.optJSONObject("thumbnail")?.optString("source")
      if (!thumb.isNullOrBlank() && isAcceptablePhotoUrl(thumb)) {
        titleToThumb[pageTitle] = thumb
      }
    }

    val result = mutableMapOf<String, String>()
    titles.forEach { orig ->
      val norm = normalizedMap[orig] ?: orig
      val finalTitle = redirectsMap[norm] ?: norm
      val thumb = titleToThumb[finalTitle] ?: titleToThumb[norm] ?: titleToThumb[orig]
      if (!thumb.isNullOrBlank()) {
        result[orig] = thumb
      }
    }
    return result
  }

  private fun fetchWikipediaSearchThumbnail(searchText: String): String? {
    val encoded = URLEncoder.encode(searchText, "UTF-8")
    val url = "https://en.wikipedia.org/w/api.php?action=query&generator=search" +
      "&gsrsearch=$encoded&gsrlimit=4&prop=pageimages&piprop=thumbnail&pithumbsize=800&format=json"
    val body = executeGet(url) ?: return null
    val query = JSONObject(body).optJSONObject("query") ?: return null
    val pages = query.optJSONObject("pages") ?: return null
    val ranked = mutableListOf<Pair<Int, String>>()
    val keys = pages.keys()
    while (keys.hasNext()) {
      val page = pages.optJSONObject(keys.next()) ?: continue
      val index = page.optInt("index", 99)
      val thumb = page.optJSONObject("thumbnail")?.optString("source")
      if (!thumb.isNullOrBlank() && isAcceptablePhotoUrl(thumb)) {
        ranked.add(index to thumb)
      }
    }
    return ranked.minByOrNull { it.first }?.second
  }

  private fun fetchWikimediaCommonsPhoto(searchText: String): String? {
    val encoded = URLEncoder.encode(searchText, "UTF-8")
    val url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search" +
      "&gsrnamespace=6&gsrlimit=8&prop=imageinfo&iiprop=url|mime&iiurlwidth=800&format=json&gsrsearch=$encoded"
    val body = executeGet(url) ?: return null
    val query = JSONObject(body).optJSONObject("query") ?: return null
    val pages = query.optJSONObject("pages") ?: return null

    val ranked = mutableListOf<Pair<Int, String>>()
    val keys = pages.keys()
    while (keys.hasNext()) {
      val page = pages.optJSONObject(keys.next()) ?: continue
      val title = page.optString("title", "")
      val index = page.optInt("index", 99)
      val infoArr = page.optJSONArray("imageinfo") ?: continue
      val info = infoArr.optJSONObject(0) ?: continue
      val mime = info.optString("mime", "")
      val thumb = info.optString("thumburl").ifBlank { info.optString("url") }
      val isPhotoMime = mime == "image/jpeg" || mime == "image/png" || mime == "image/webp"
      if (isPhotoMime && thumb.startsWith("https://") && isAcceptablePhotoUrl(title) && isAcceptablePhotoUrl(thumb)) {
        ranked.add(index to thumb)
      }
    }
    return ranked.minByOrNull { it.first }?.second
  }

  private fun isAcceptablePhotoUrl(urlOrTitle: String): Boolean {
    val lower = urlOrTitle.lowercase()
    if (lower.endsWith(".svg") || lower.endsWith(".gif") || lower.contains(".svg.")) return false
    val blocked = listOf("logo", "wordmark", "emblem", "flag_of", "icon", "diagram", "locator", "map_")
    return blocked.none { lower.contains(it) }
  }

  private fun executeGet(url: String): String? {
    val request = Request.Builder().url(url).get().build()
    FindEvHttp.client.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        Log.w(TAG, "HTTP ${response.code} for $url")
        return null
      }
      return response.body?.string()
    }
  }
}
