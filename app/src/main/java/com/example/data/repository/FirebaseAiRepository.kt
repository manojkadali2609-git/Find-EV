package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.domain.model.ActiveEvConfig
import com.example.domain.model.BatteryPackSpecs
import com.example.domain.model.ChargeCurvePoint
import com.example.domain.model.ChargingSpecs
import com.example.domain.model.DimensionsSpecs
import com.example.domain.model.EvCategory
import com.example.domain.model.EvRegion
import com.example.domain.model.EvSegment
import com.example.domain.model.EvTrim
import com.example.domain.model.EvVehicle
import com.example.domain.model.InteriorOption
import com.example.domain.model.LaunchStatus
import com.example.domain.model.LifecycleMilestone
import com.example.domain.model.OfficialSiteRegistry
import com.example.domain.model.PaintOption
import com.example.domain.model.RangeCycle
import com.example.domain.model.RangeRatings
import com.example.domain.model.SafetySpecs
import com.example.domain.model.UnitFormatter
import com.example.domain.model.UnitSystem
import com.example.domain.model.VehicleLifecycle
import com.example.domain.model.WheelOption
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.roundToInt

private const val TAG = "FirebaseAiRepo"
private const val AI_TIMEOUT_MS = 60_000L

data class EvVisionAnalysis(
  val identifiedVehicle: String,
  val vehicleCategory: String,
  val confidence: String,
  val matchingCatalogId: String,
  val originAndManufacturing: String,
  val lifecycleAndHistory: String,
  val batteryAndChargingInsight: String,
  val exteriorAndAeroNotes: String,
  val safetyAndTechNotes: String,
  val summary: String,
)

class FirebaseAiRepository {

  // gemini-4-argon for deep multimodal EV engineering vision inspection
  private val visionAnalysisSchema = Schema.obj(
    properties = mapOf(
      "identifiedVehicle" to Schema.string(description = "Detected EV make, model, probable trim, or component/charger type"),
      "vehicleCategory" to Schema.string(description = "Category: Car, Electric Motorcycle/Scooter, Pickup Truck, Heavy Lorry/Semi, Electric Bus, Van/Micro EV, or Charging/Pack Hardware"),
      "confidence" to Schema.string(description = "High, Medium, or Low confidence"),
      "matchingCatalogId" to Schema.string(
        description = "Exact matching catalog ID if present (e.g. lucid_air, porsche_taycan, tesla_model_s, tesla_model_3, tesla_cybertruck, tesla_semi, rivian_r1t, rimac_nevera_r, hyundai_ioniq5_n, kia_ev9, xiaomi_su7, byd_seal, nio_et9, xpeng_g9, mercedes_eqs, mercedes_eactros_600, renault_5_etech, citroen_ami, nissan_sakura, lotus_emeya, bmw_i7, bmw_ce04, volvo_ex90, volvo_fh_electric, ultraviolette_f77_mach2, ather_450_apex, ola_s1_pro_plus, zero_srf, energica_ego_rs, kawasaki_ninja_e1, gogoro_pulse, wuling_mini_ev, yutong_u12_bus, solaris_urbino_18_electric, olectra_e9_bus, ford_etransit, tata_nexon_ev, mahindra_be6, vinfast_vf9, rolls_royce_spectre) or 'none'",
      ),
      "originAndManufacturing" to Schema.string(description = "Country of origin, where it was invented/engineered, and manufacturing factory location"),
      "lifecycleAndHistory" to Schema.string(description = "Planning/concept origin, production start year, key updates, and battery lifecycle/recycling notes"),
      "batteryAndChargingInsight" to Schema.string(description = "Likely battery chemistry, voltage architecture (48V-1000V), kWh capacity, peak DC charging rate, or visible connector"),
      "exteriorAndAeroNotes" to Schema.string(description = "Observations on body shell, paint finish, wheel aero design, or commercial axle/chassis configuration"),
      "safetyAndTechNotes" to Schema.string(description = "Visible ADAS sensors (LiDAR, radar, cameras), braking/ABS, or structural safety cues"),
      "summary" to Schema.string(description = "Concise 2-4 sentence expert EV engineering verdict directly answering any user question"),
    ),
  )

  private val visionModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-argon",
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = visionAnalysisSchema
        temperature = 0.25f
      },
      systemInstruction = content {
        text(
          "You are Find EV's Chief Electric Vehicle Vision Engineer. " +
            "You accurately identify ALL electric vehicles worldwide — passenger cars, electric motorcycles, e-scooters, pickup trucks, heavy Class 8 lorries/semis, transit/coach buses, delivery vans, micro-EVs, battery packs, and chargers. " +
            "Always provide precise origin country, invention R&D city, manufacturing factory, lifecycle history, and battery/charging telemetry.",
        )
      },
    )
  }

  // gemini-nano-banana-2.1 for creating & editing high-detail EV concept images
  private val imageGenModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-nano-banana-2.1",
      generationConfig = generationConfig {
        responseModalities = listOf(ResponseModality.IMAGE)
      },
    )
  }

  // gemini-3.8-flash for structured global EV catalog synthesis (Cars, Bikes, Trucks, Lorries, Buses, Vans)
  private val evLookupSchema = Schema.obj(
    properties = mapOf(
      "brand" to Schema.string(description = "Manufacturer brand name"),
      "model" to Schema.string(description = "EV model name"),
      "year" to Schema.integer(description = "Model year"),
      "category" to Schema.enumeration(listOf("CAR", "MOTORCYCLE_BIKE", "PICKUP_TRUCK", "HEAVY_LORRY", "BUS", "VAN_MICRO")),
      "country" to Schema.string(description = "Primary country name, e.g. India, USA, China, Germany, Japan, UK, Sweden, Italy, France"),
      "region" to Schema.enumeration(listOf("NORTH_AMERICA", "EUROPE", "CHINA", "INDIA", "KOREA_JAPAN", "OTHER")),
      "segment" to Schema.enumeration(
        listOf(
          "HYPER_SEDAN", "PERFORMANCE_SUV", "COMPACT_HATCH", "GRAND_TOURER",
          "PICKUP_UTILITY", "SUPERBIKE_MOTO", "SCOOTER_COMMUTER",
          "HEAVY_LORRY", "TRANSIT_BUS", "COMMERCIAL_VAN", "CITY_MICRO",
        ),
      ),
      "tagline" to Schema.string(description = "1-sentence engineering highlight"),
      "trimName" to Schema.string(description = "Flagship or primary trim name"),
      "drivetrain" to Schema.string(description = "Drivetrain topology e.g. Dual-Motor AWD, Mid-Drive Chain, eAxle Tandem"),
      "motorType" to Schema.string(description = "Motor technology e.g. PMSM, SiC IPM, Hub Motor"),
      "peakPowerKw" to Schema.integer(description = "Peak motor output in kW"),
      "torqueNm" to Schema.integer(description = "Peak torque in Nm"),
      "zeroToHundredSec" to Schema.double(description = "0-100 km/h sprint in seconds (or 0-top speed estimate for urban micro/bus)"),
      "topSpeedKmh" to Schema.integer(description = "Top speed in km/h"),
      "dragCoefficient" to Schema.double(description = "Aerodynamic Cd value, e.g. 0.23"),
      "priceUsd" to Schema.integer(description = "Estimated price in USD"),
      "chemistry" to Schema.string(description = "Battery chemistry e.g. NMC 811, LFP Blade, NCA, Sodium-Ion, Solid-State"),
      "cellSupplier" to Schema.string(description = "Cell supplier name"),
      "grossKwh" to Schema.double(description = "Gross battery kWh"),
      "usableKwh" to Schema.double(description = "Usable battery kWh"),
      "architectureVolts" to Schema.integer(description = "System voltage e.g. 48, 72, 400, 800, 900, 1000"),
      "cellFormat" to Schema.string(description = "Prismatic, Cylindrical 4680/21700, Pouch, or Blade"),
      "thermalManagement" to Schema.string(description = "Cooling & heat pump architecture"),
      "peakDcKw" to Schema.integer(description = "Peak DC fast charge power kW (or max charge kW)"),
      "tenToEightyMinutes" to Schema.integer(description = "10-80% fast charge time in minutes"),
      "acOnboardKw" to Schema.double(description = "AC onboard charger kW"),
      "connectorStandard" to Schema.string(description = "CCS2, NACS, MCS, GB/T, Type-2, or Swappable"),
      "bidirectionalV2L" to Schema.string(description = "V2L capability description"),
      "bidirectionalV2H" to Schema.boolean(description = "Whether V2H is supported"),
      "wltpKm" to Schema.integer(description = "WLTP or IDC range in km"),
      "epaKm" to Schema.integer(description = "EPA real range in km"),
      "cltcKm" to Schema.integer(description = "CLTC / city cycle range in km"),
      "realHighwayKm" to Schema.integer(description = "Real-world highway range in km"),
      "crashRatingSummary" to Schema.string(description = "Safety / NCAP / AIS certification summary"),
      "airbagCount" to Schema.integer(description = "Airbag count (0 for motorcycles/buses)"),
      "adasHardware" to Schema.string(description = "LiDAR, radar, ABS, or camera suite"),
      "autonomousLevel" to Schema.string(description = "Autonomy/Assist level"),
      "computeTops" to Schema.integer(description = "ADAS compute TOPS"),
      "activeFeatures" to Schema.array(items = Schema.string(), description = "4 to 6 key active safety features"),
      "lengthMm" to Schema.integer(description = "Length in mm"),
      "widthMm" to Schema.integer(description = "Width in mm"),
      "heightMm" to Schema.integer(description = "Height in mm"),
      "wheelbaseMm" to Schema.integer(description = "Wheelbase in mm"),
      "groundClearanceMm" to Schema.integer(description = "Ground clearance in mm"),
      "curbWeightKg" to Schema.integer(description = "Curb weight in kg"),
      "cargoLiters" to Schema.integer(description = "Cargo/storage volume in liters"),
      "frunkLiters" to Schema.integer(description = "Front trunk liters (0 if none)"),
      "interiorSummary" to Schema.string(description = "Cabin/cockpit materials, displays, and audio"),
      "seatingCapacity" to Schema.integer(description = "Number of seats"),
      "inventedLocation" to Schema.string(description = "City and country where this EV was invented / R&D engineered"),
      "manufacturedLocation" to Schema.string(description = "Exact factory / plant city and country where it is made and assembled"),
      "planningAndConcept" to Schema.string(description = "Planning origins, concept year, and engineering rationale"),
      "productionStart" to Schema.string(description = "Start of series production date and launch story"),
      "evolutionAndUpdates" to Schema.string(description = "Key revisions, software/battery upgrades, and model evolution"),
      "endOfLifeAndRecycling" to Schema.string(description = "Production status, expected battery lifespan, second-life ESS, and recycling process"),
      "launchStatus" to Schema.enumeration(
        values = listOf("RELEASED", "COMING_SOON"),
        description = "Use RELEASED if already commercially launched/delivered to customers. Use COMING_SOON if upcoming, prototype, concept, or not yet officially launched.",
      ),
      "expectedLaunchWindow" to Schema.string(description = "Launch timeline e.g. 'Launched 2025' or 'Coming Soon — Expected 2027 (Not Yet Launched Officially)'"),
      "officialWebsiteUrl" to Schema.string(description = "Official manufacturer product webpage HTTPS URL, e.g. https://ev.tatamotors.com or https://rivian.com"),
      "deepEngineeringStudy" to Schema.array(
        items = Schema.string(),
        description = "3 to 5 deep technical engineering notes exceeding standard consumer brochures (inverter topology, rotor design, cell cooling, busbar I2R, crash structure).",
      ),
    ),
  )

  private val evLookupModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = evLookupSchema
        temperature = 0.2f
      },
      systemInstruction = content {
        text(
          "You are Find EV's Global Electric Vehicle Encyclopedia Engine (current reference year: 2026). " +
            "You hold encyclopedic automotive, two-wheeler, truck, lorry, bus, and micro-EV knowledge worldwide across every country (India, USA, China, Germany, Japan, Korea, UK, Sweden, France, Italy, etc.). " +
            "CRITICAL RULE ON UPCOMING EVs: If the queried vehicle has NOT been officially commercially launched yet (e.g., future concepts, prototypes, next-gen previews like Tesla Roadster Gen 2, Tata Avinya, Mahindra Thar.e, Porsche K1, Sony Honda Afeela SUV, Apple Car, Ola Diamondhead, etc.), you MUST set launchStatus = 'COMING_SOON' and state 'Coming Soon — Not Yet Officially Launched' in expectedLaunchWindow. Never invent release claims for unlaunched vehicles. " +
            "Always provide accurate specifications, the real official manufacturer HTTPS website URL, invention & manufacturing plant cities, full planning-to-recycling lifecycle, and deep electrical/thermal engineering notes that go deeper than official OEM brochures.",
        )
      },
    )
  }

  // Streaming Engineering Advisor & Comparison Verdict Model (gemini-3.8-flash for fast TTFT + high reasoning)
  private val advisorModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig = generationConfig {
        temperature = 0.3f
      },
      systemInstruction = content {
        text(
          "You are Find EV AI — a world-class electric powertrain, battery chemistry, charging infrastructure, and global EV automotive historian. " +
            "Cover cars, electric motorcycles/scooters, pickup trucks, heavy Class 8 lorries, transit buses, and micro-EVs from India, China, North America, Europe, Korea, and Japan with equal mastery. " +
            "If a user asks about a future or unlaunched vehicle, explicitly clarify that it is Coming Soon / Not Yet Launched Officially and separate confirmed targets from speculation. " +
            "Always cite concrete numbers (kWh, volts, kW, C-rates, motor rotor type, factory plant city, and official OEM domain) cleanly using concise bold headings and bullets.",
        )
      },
    )
  }

  suspend fun analyzeEvImage(bitmap: Bitmap, userQuestion: String): Result<EvVisionAnalysis> {
    return try {
      val scaled = scaleBitmapForPayload(bitmap, maxDim = 1280)
      val promptText = if (userQuestion.isBlank()) {
        "Identify this electric vehicle (car, bike/scooter, truck, lorry, bus, van, or EV component/charger). " +
          "Provide its origin country, invention/manufacturing plant, full lifecycle history, battery chemistry, charging architecture, aero, and safety suite."
      } else {
        "Analyze this electric vehicle photo with full engineering, origin, manufacturing, and lifecycle context, and answer: $userQuestion"
      }
      val response = withTimeout(AI_TIMEOUT_MS) {
        visionModel.generateContent(
          content {
            image(scaled)
            text(promptText)
          },
        )
      }
      val raw = response.text ?: throw IllegalStateException("Gemini returned an empty analysis.")
      val json = JSONObject(raw)
      Result.success(
        EvVisionAnalysis(
          identifiedVehicle = json.optString("identifiedVehicle", "Electric Vehicle"),
          vehicleCategory = json.optString("vehicleCategory", "Electric Vehicle"),
          confidence = json.optString("confidence", "Medium"),
          matchingCatalogId = json.optString("matchingCatalogId", "none"),
          originAndManufacturing = json.optString("originAndManufacturing", ""),
          lifecycleAndHistory = json.optString("lifecycleAndHistory", ""),
          batteryAndChargingInsight = json.optString("batteryAndChargingInsight", ""),
          exteriorAndAeroNotes = json.optString("exteriorAndAeroNotes", ""),
          safetyAndTechNotes = json.optString("safetyAndTechNotes", ""),
          summary = json.optString("summary", raw),
        ),
      )
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "EV image analysis timed out", e)
      Result.failure(Exception("Vision analysis timed out after 60 seconds. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "EV image analysis failed", e)
      Result.failure(Exception(e.localizedMessage ?: "Failed to analyze vehicle image."))
    }
  }

  suspend fun generateOrEditEvImage(
    prompt: String,
    referenceBitmap: Bitmap? = null,
    styleTag: String = "",
  ): Result<Bitmap> {
    return try {
      val enrichedPrompt = if (referenceBitmap != null) {
        "Preserve exact vehicle proportions and scene consistency while precisely applying this edit: $prompt"
      } else if (styleTag.isNotBlank()) {
        "$prompt. Visual style: $styleTag, ultra-sharp automotive photography, crisp lighting, clean surfaces, no text or watermarks."
      } else {
        "$prompt, ultra-sharp automotive studio photography, photorealistic lighting, no text or watermarks."
      }

      val response = withTimeout(AI_TIMEOUT_MS) {
        if (referenceBitmap != null) {
          val scaled = scaleBitmapForPayload(referenceBitmap, maxDim = 1024)
          imageGenModel.generateContent(
            content {
              image(scaled)
              text(enrichedPrompt)
            },
          )
        } else {
          imageGenModel.generateContent(enrichedPrompt)
        }
      }
      val imagePart = response.candidates.firstOrNull()
        ?.content?.parts?.filterIsInstance<ImagePart>()
        ?.firstOrNull()
      val output = imagePart?.image
        ?: throw IllegalStateException("No image was generated by Gemini Nano Banana 2.1.")
      Result.success(output)
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Image generation timed out", e)
      Result.failure(Exception("Image rendering timed out after 60 seconds. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Image generation failed", e)
      Result.failure(Exception(e.localizedMessage ?: "Image generation failed."))
    }
  }

  suspend fun lookupGlobalEvModel(query: String): Result<EvVehicle> {
    return try {
      val response = withTimeout(AI_TIMEOUT_MS) {
        evLookupModel.generateContent(
          "Provide accurate production or historical specifications for the electric vehicle: \"$query\". " +
            "This could be any electric car, motorcycle, scooter, pickup truck, heavy semi/lorry, bus, or commercial van worldwide. " +
            "Include where it was invented, where it is manufactured, and its complete lifecycle from planning to production to end-of-life/recycling.",
        )
      }
      val raw = response.text ?: throw IllegalStateException("Empty response while looking up $query.")
      val json = JSONObject(raw)
      val brand = json.getString("brand")
      val model = json.getString("model")
      val year = json.optInt("year", 2026)
      val country = json.optString("country", "Global")
      val peakDc = json.optInt("peakDcKw", 150).coerceAtLeast(1)
      val usable = json.optDouble("usableKwh", 75.0).coerceAtLeast(1.5)
      val wltp = json.optInt("wltpKm", 450).coerceAtLeast(40)

      val featuresArray = json.optJSONArray("activeFeatures")
      val features = if (featuresArray != null) {
        (0 until featuresArray.length()).map { featuresArray.getString(it) }
      } else {
        listOf("AEB Pedestrian & Cyclist", "Adaptive Braking", "Thermal Battery Monitor", "Stability Control")
      }
      val slug = "${brand}_${model}".lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
      val curve = listOf(
        ChargeCurvePoint(5, (peakDc * 0.90).roundToInt().coerceAtLeast(1)),
        ChargeCurvePoint(15, peakDc),
        ChargeCurvePoint(35, (peakDc * 0.88).roundToInt().coerceAtLeast(1)),
        ChargeCurvePoint(55, (peakDc * 0.68).roundToInt().coerceAtLeast(1)),
        ChargeCurvePoint(75, (peakDc * 0.45).roundToInt().coerceAtLeast(1)),
        ChargeCurvePoint(80, (peakDc * 0.36).roundToInt().coerceAtLeast(1)),
        ChargeCurvePoint(90, (peakDc * 0.20).roundToInt().coerceAtLeast(1)),
      )
      val category = runCatching { EvCategory.valueOf(json.optString("category", "CAR")) }
        .getOrDefault(EvCategory.CAR)
      val region = runCatching { EvRegion.valueOf(json.optString("region", "EUROPE")) }
        .getOrDefault(EvRegion.EUROPE)
      val segment = runCatching { EvSegment.valueOf(json.optString("segment", "PERFORMANCE_SUV")) }
        .getOrDefault(EvSegment.PERFORMANCE_SUV)

      val launchStatus = runCatching { LaunchStatus.valueOf(json.optString("launchStatus", "RELEASED")) }
        .getOrDefault(LaunchStatus.RELEASED)
      val expectedWindow = json.optString("expectedLaunchWindow", if (launchStatus == LaunchStatus.COMING_SOON) "Coming Soon — Not Yet Officially Launched" else "Launched $year")
      val officialUrlRaw = json.optString("officialWebsiteUrl", "")
      val officialUrl = if (officialUrlRaw.startsWith("https://")) officialUrlRaw else OfficialSiteRegistry.urlForBrand(brand)
      val studyArray = json.optJSONArray("deepEngineeringStudy")
      val deepStudy = if (studyArray != null) {
        (0 until studyArray.length()).mapNotNull { studyArray.optString(it).takeIf { s -> s.isNotBlank() } }
      } else {
        emptyList()
      }

      val invented = json.optString("inventedLocation", "$country R&D Center")
      val manufactured = json.optString("manufacturedLocation", "$country Main EV Plant")
      val planning = json.optString("planningAndConcept", "Conceived in $invented as a dedicated electric platform.")
      val sop = json.optString("productionStart", "$year series manufacturing ramp-up at $manufactured.")
      val evolution = json.optString("evolutionAndUpdates", "Continuous OTA BMS and software telemetry upgrades.")
      val eol = json.optString("endOfLifeAndRecycling", "Second-life stationary energy storage followed by closed-loop mineral recovery.")

      val vehicle = EvVehicle(
        id = "ai_${slug}_${System.currentTimeMillis() % 10000}",
        brand = brand,
        model = model,
        year = year,
        category = category,
        region = region,
        segment = segment,
        country = country,
        tagline = json.optString("tagline", "AI-synthesized global EV specification profile."),
        accentHex = if (launchStatus == LaunchStatus.COMING_SOON) "#FF6B00" else "#38BDF8",
        trims = listOf(
          EvTrim(
            id = "ai_flagship",
            name = json.optString("trimName", "Flagship Spec"),
            drivetrain = json.optString("drivetrain", "Electric Drive"),
            motorType = json.optString("motorType", "Permanent Magnet Synchronous"),
            peakPowerKw = json.optInt("peakPowerKw", 250),
            torqueNm = json.optInt("torqueNm", 500),
            zeroToHundredSec = json.optDouble("zeroToHundredSec", 5.2),
            topSpeedKmh = json.optInt("topSpeedKmh", 180),
            dragCoefficient = json.optDouble("dragCoefficient", 0.28),
            priceUsd = json.optInt("priceUsd", 45000),
            battery = BatteryPackSpecs(
              chemistry = json.optString("chemistry", "NMC / LFP"),
              cellSupplier = json.optString("cellSupplier", "CATL / LG Energy"),
              grossKwh = json.optDouble("grossKwh", usable + 3.0),
              usableKwh = usable,
              architectureVolts = json.optInt("architectureVolts", 400),
              cellFormat = json.optString("cellFormat", "Prismatic"),
              moduleLayout = "Integrated Structural Pack",
              thermalManagement = json.optString("thermalManagement", "Active Liquid Cooling + Heat Pump"),
              warrantySummary = "8 yr / 160,000 km",
            ),
            charging = ChargingSpecs(
              peakDcKw = peakDc,
              avgDcKw10To80 = (peakDc * 0.72).roundToInt().coerceAtLeast(1),
              tenToEightyMinutes = json.optInt("tenToEightyMinutes", 28),
              acOnboardKw = json.optDouble("acOnboardKw", 11.0),
              connectorStandard = json.optString("connectorStandard", "CCS2 / NACS"),
              bidirectionalV2L = json.optString("bidirectionalV2L", "3.6 kW V2L"),
              bidirectionalV2H = json.optBoolean("bidirectionalV2H", false),
              preconditioningNav = true,
              curvePoints = curve,
            ),
            range = RangeRatings(
              wltpKm = wltp,
              epaKm = json.optInt("epaKm", (wltp * 0.88).roundToInt()),
              cltcKm = json.optInt("cltcKm", (wltp * 1.14).roundToInt()),
              realHighwayKm = json.optInt("realHighwayKm", (wltp * 0.80).roundToInt()),
              efficiencyWhPerKm = ((usable * 1000.0) / wltp).roundToInt().coerceAtLeast(12),
            ),
          ),
        ),
        paints = listOf(
          PaintOption("Midnight Sapphire", "#1E293B"),
          PaintOption("Volt Orange Crest", "#FF6B00"),
          PaintOption("Titanium Mist", "#94A3B8"),
        ),
        wheels = listOf(
          WheelOption(18, "Standard Aero Wheel", 1.00, 0),
          WheelOption(20, "Performance Option", 0.94, 1500),
        ),
        interiors = listOf(
          InteriorOption(
            name = "Standard Cockpit",
            material = json.optString("interiorSummary", "Vegan Leather + Digital Telemetry"),
            seatingCapacity = json.optInt("seatingCapacity", 5),
            displaySummary = "Digital Cockpit + Telematics",
            audioSystem = "Integrated Audio Suite",
          ),
        ),
        safety = SafetySpecs(
          crashRatingSummary = json.optString("crashRatingSummary", "5-Star Regional Safety"),
          airbagCount = json.optInt("airbagCount", 6),
          adasHardware = json.optString("adasHardware", "Radar + Camera Safety Suite"),
          autonomousLevel = json.optString("autonomousLevel", "Level 2 Assist"),
          computeTops = json.optInt("computeTops", 64),
          activeFeatures = features,
          batteryProtection = "Reinforced IP67 thermal-shielded pack enclosure",
        ),
        dimensions = DimensionsSpecs(
          lengthMm = json.optInt("lengthMm", 4600),
          widthMm = json.optInt("widthMm", 1880),
          heightMm = json.optInt("heightMm", 1550),
          wheelbaseMm = json.optInt("wheelbaseMm", 2800),
          groundClearanceMm = json.optInt("groundClearanceMm", 155),
          curbWeightKg = json.optInt("curbWeightKg", 1950),
          cargoLiters = json.optInt("cargoLiters", 450),
          frunkLiters = json.optInt("frunkLiters", 0),
          turningCircleM = 11.2,
          towingKg = 1000,
        ),
        lifecycle = VehicleLifecycle(
          inventedLocation = invented,
          manufacturedLocation = manufactured,
          planningAndConcept = planning,
          productionStart = sop,
          evolutionAndUpdates = evolution,
          endOfLifeAndRecycling = eol,
          timeline = listOf(
            LifecycleMilestone("${year - 3}", "Planning & Invention", planning),
            LifecycleMilestone("${year - 1}", if (launchStatus == LaunchStatus.COMING_SOON) "Pre-Production" else "Manufacturing Start", sop),
            LifecycleMilestone("$year", if (launchStatus == LaunchStatus.COMING_SOON) "Projected Launch" else "Evolution & Updates", evolution),
            LifecycleMilestone("${year + 10}+", "End-of-Life & Recycling", eol),
          ),
        ),
        isAiGenerated = true,
        launchStatus = launchStatus,
        expectedLaunchWindow = expectedWindow,
        officialWebsiteUrl = officialUrl,
        deepEngineeringStudy = deepStudy,
      ).withCompleteBatteryTiers()
      Result.success(vehicle)
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "EV catalog lookup timed out", e)
      Result.failure(Exception("EV specification lookup timed out after 60 seconds."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "EV catalog lookup failed", e)
      Result.failure(Exception(e.localizedMessage ?: "Failed to look up EV specification."))
    }
  }

  fun streamComparisonVerdict(
    slots: List<ActiveEvConfig>,
    rangeCycle: RangeCycle,
    unitSystem: UnitSystem,
  ): Flow<String> = flow {
    val summaryPrompt = buildString {
      appendLine("Compare these ${slots.size} electric vehicles side by side and deliver an expert engineering verdict:")
      slots.forEachIndexed { idx, cfg ->
        val t = cfg.trim
        appendLine(
          "${idx + 1}. ${cfg.vehicle.brand} ${cfg.vehicle.model} (${t.name}) [${cfg.vehicle.category.label}, ${cfg.vehicle.country}]: " +
            "Origin=${cfg.vehicle.resolvedLifecycle().inventedLocation}; Plant=${cfg.vehicle.resolvedLifecycle().manufacturedLocation}; " +
            "${rangeCycle.label}=${UnitFormatter.formatDistance(cfg.effectiveRangeKm(rangeCycle), unitSystem)}; " +
            "Pack=${t.battery.usableKwh} kWh ${t.battery.chemistry} (${t.battery.architectureVolts}V); " +
            "DC=${t.charging.peakDcKw} kW (${t.charging.tenToEightyMinutes}m 10-80%); " +
            "Power=${t.peakPowerKw} kW; Weight=${cfg.vehicle.dimensions.curbWeightKg} kg; Price=${UnitFormatter.formatBothPrices(cfg.totalPriceUsd)}.",
        )
      }
      appendLine()
      appendLine("Give: (1) Overall Winner & Why, (2) Battery Longevity & Fast-Charging Curve Tradeoff, (3) Best Use Case for each vehicle, and (4) Country/Manufacturing Heritage highlight.")
    }

    val sb = StringBuilder()
    withTimeout(AI_TIMEOUT_MS) {
      advisorModel.generateContentStream(summaryPrompt).collect { chunk ->
        val txt = chunk.text.orEmpty()
        if (txt.isNotEmpty()) {
          sb.append(txt)
          emit(sb.toString())
        }
      }
    }
    if (sb.isBlank()) {
      throw IllegalStateException("AI Advisor returned an empty verdict.")
    }
  }

  fun streamEvAdvisorReply(
    history: List<Pair<Boolean, String>>,
    userPrompt: String,
  ): Flow<String> = flow {
    val chatHistory: List<Content> = history.dropLast(1).map { (isUser, text) ->
      content(if (isUser) "user" else "model") { text(text) }
    }
    val chat = advisorModel.startChat(history = chatHistory)
    val sb = StringBuilder()
    withTimeout(AI_TIMEOUT_MS) {
      chat.sendMessageStream(userPrompt).collect { chunk ->
        val txt = chunk.text.orEmpty()
        if (txt.isNotEmpty()) {
          sb.append(txt)
          emit(sb.toString())
        }
      }
    }
    if (sb.isBlank()) {
      throw IllegalStateException("AI Advisor returned an empty response.")
    }
  }

  private fun scaleBitmapForPayload(bitmap: Bitmap, maxDim: Int): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= maxDim && height <= maxDim) return bitmap
    val ratio = width.toFloat() / height.toFloat()
    val targetW = if (width >= height) maxDim else (maxDim * ratio).roundToInt().coerceAtLeast(1)
    val targetH = if (height > width) maxDim else (maxDim / ratio).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }
}
