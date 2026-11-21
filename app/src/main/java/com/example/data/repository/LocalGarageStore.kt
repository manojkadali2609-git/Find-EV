package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.model.SavedComparison
import com.example.domain.model.SavedEvConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val LOCAL_GARAGE_PREFS = "findev_local_garage_v1"
private const val KEY_CONFIGS = "saved_configs_json"
private const val KEY_COMPARISONS = "saved_comparisons_json"

class LocalGarageStore(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(LOCAL_GARAGE_PREFS, Context.MODE_PRIVATE)

  private val _configs = MutableStateFlow(loadConfigs())
  val configs: StateFlow<List<SavedEvConfig>> = _configs.asStateFlow()

  private val _comparisons = MutableStateFlow(loadComparisons())
  val comparisons: StateFlow<List<SavedComparison>> = _comparisons.asStateFlow()

  fun saveConfig(config: SavedEvConfig): String {
    val id = config.id.ifBlank { "local_cfg_${UUID.randomUUID().toString().take(8)}" }
    val entry = config.copy(id = id, userId = "local_tester")
    val updated = listOf(entry) + _configs.value.filterNot { it.id == id }
    _configs.value = updated
    persistConfigs(updated)
    return id
  }

  fun deleteConfig(configId: String) {
    val updated = _configs.value.filterNot { it.id == configId }
    _configs.value = updated
    persistConfigs(updated)
  }

  fun saveComparison(comparison: SavedComparison): String {
    val id = comparison.id.ifBlank { "local_cmp_${UUID.randomUUID().toString().take(8)}" }
    val entry = comparison.copy(id = id, userId = "local_tester")
    val updated = listOf(entry) + _comparisons.value.filterNot { it.id == id }
    _comparisons.value = updated
    persistComparisons(updated)
    return id
  }

  fun deleteComparison(comparisonId: String) {
    val updated = _comparisons.value.filterNot { it.id == comparisonId }
    _comparisons.value = updated
    persistComparisons(updated)
  }

  private fun loadConfigs(): List<SavedEvConfig> {
    val raw = prefs.getString(KEY_CONFIGS, null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            SavedEvConfig(
              id = o.optString("id"),
              userId = o.optString("userId", "local_tester"),
              evId = o.optString("evId"),
              brand = o.optString("brand"),
              model = o.optString("model"),
              trimId = o.optString("trimId"),
              trimName = o.optString("trimName"),
              paintName = o.optString("paintName"),
              paintHex = o.optString("paintHex", "#FF6B74"),
              wheelSizeInches = o.optInt("wheelSizeInches", 20),
              interiorName = o.optString("interiorName"),
              estimatedRangeWltpKm = o.optInt("estimatedRangeWltpKm", 500),
              batteryChemistry = o.optString("batteryChemistry"),
              batteryKwh = o.optDouble("batteryKwh", 75.0),
              peakDcKw = o.optInt("peakDcKw", 200),
              priceUsd = o.optInt("priceUsd", 45000),
              notes = o.optString("notes", "").takeIf { it.isNotBlank() },
            ),
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun persistConfigs(list: List<SavedEvConfig>) {
    val arr = JSONArray()
    list.forEach { c ->
      arr.put(
        JSONObject().apply {
          put("id", c.id)
          put("userId", c.userId)
          put("evId", c.evId)
          put("brand", c.brand)
          put("model", c.model)
          put("trimId", c.trimId)
          put("trimName", c.trimName)
          put("paintName", c.paintName)
          put("paintHex", c.paintHex)
          put("wheelSizeInches", c.wheelSizeInches)
          put("interiorName", c.interiorName)
          put("estimatedRangeWltpKm", c.estimatedRangeWltpKm)
          put("batteryChemistry", c.batteryChemistry)
          put("batteryKwh", c.batteryKwh)
          put("peakDcKw", c.peakDcKw)
          put("priceUsd", c.priceUsd)
          if (!c.notes.isNullOrBlank()) put("notes", c.notes)
        },
      )
    }
    prefs.edit().putString(KEY_CONFIGS, arr.toString()).apply()
  }

  private fun loadComparisons(): List<SavedComparison> {
    val raw = prefs.getString(KEY_COMPARISONS, null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          val keysJson = o.optJSONArray("slotKeys") ?: JSONArray()
          val labelsJson = o.optJSONArray("slotLabels") ?: JSONArray()
          add(
            SavedComparison(
              id = o.optString("id"),
              userId = o.optString("userId", "local_tester"),
              title = o.optString("title"),
              slotKeys = List(keysJson.length()) { idx -> keysJson.optString(idx) },
              slotLabels = List(labelsJson.length()) { idx -> labelsJson.optString(idx) },
              rangeCycle = o.optString("rangeCycle", "WLTP"),
            ),
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun persistComparisons(list: List<SavedComparison>) {
    val arr = JSONArray()
    list.forEach { cmp ->
      arr.put(
        JSONObject().apply {
          put("id", cmp.id)
          put("userId", cmp.userId)
          put("title", cmp.title)
          put("slotKeys", JSONArray(cmp.slotKeys))
          put("slotLabels", JSONArray(cmp.slotLabels))
          put("rangeCycle", cmp.rangeCycle)
        },
      )
    }
    prefs.edit().putString(KEY_COMPARISONS, arr.toString()).apply()
  }
}
