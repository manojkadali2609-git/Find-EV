package com.example.domain.model

import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class EvCategory(val label: String) {
  ALL("All EVs"),
  CAR("Cars & SUVs"),
  MOTORCYCLE_BIKE("Bikes & Scooters"),
  PICKUP_TRUCK("Pickup Trucks"),
  HEAVY_LORRY("Lorries & Semis"),
  BUS("Electric Buses"),
  VAN_MICRO("Vans & Micro EVs"),
}

enum class BatteryTier(val label: String, val shortLabel: String) {
  LOW_END("Low-End Battery Pack", "Low-End"),
  MID_RANGE("Mid-Range Battery Pack", "Mid-Range"),
  HIGH_END("High-End Battery Pack", "High-End"),
}

enum class VehicleVisualType {
  SEDAN,
  SUV,
  HATCH,
  MOTO,
  TRUCK,
  BUS,
}

enum class LaunchStatus(val label: String, val badgeLabel: String) {
  RELEASED("Launched in Market", "Launched"),
  COMING_SOON("Coming Soon • Not Yet Officially Launched", "Coming Soon"),
}

enum class EvRegion(val label: String) {
  ALL("Global"),
  NORTH_AMERICA("North America"),
  EUROPE("Europe"),
  CHINA("China"),
  INDIA("India"),
  KOREA_JAPAN("Korea & Japan"),
  OTHER("Global / Emerging"),
}

enum class EvSegment(val label: String) {
  ALL("All Body Styles"),
  HYPER_SEDAN("Sedan"),
  PERFORMANCE_SUV("SUV & Crossover"),
  COMPACT_HATCH("Compact & Hatch"),
  GRAND_TOURER("Coupe & GT"),
  PICKUP_UTILITY("Pickup & Utility"),
  SUPERBIKE_MOTO("Electric Motorcycle"),
  SCOOTER_COMMUTER("E-Scooter & Moped"),
  HEAVY_LORRY("Heavy Semi / Lorry"),
  TRANSIT_BUS("Transit & Coach Bus"),
  COMMERCIAL_VAN("Commercial Van"),
  CITY_MICRO("Micro & 3-Wheeler"),
}

enum class RangeCycle(val label: String) {
  WLTP("WLTP"),
  EPA("EPA"),
  CLTC("CLTC"),
}

enum class UnitSystem(val label: String) {
  METRIC("Metric"),
  IMPERIAL("Imperial"),
}

enum class PriceCurrency(val label: String, val symbol: String) {
  USD("USD", "$"),
  INR("INR", "₹"),
}

data class LifecycleMilestone(
  val year: String,
  val phase: String,
  val detail: String,
)

data class VehicleLifecycle(
  val inventedLocation: String,
  val manufacturedLocation: String,
  val planningAndConcept: String,
  val productionStart: String,
  val evolutionAndUpdates: String,
  val endOfLifeAndRecycling: String,
  val timeline: List<LifecycleMilestone> = emptyList(),
)

data class BatteryPackSpecs(
  val chemistry: String,
  val cellSupplier: String,
  val grossKwh: Double,
  val usableKwh: Double,
  val architectureVolts: Int,
  val cellFormat: String,
  val moduleLayout: String,
  val thermalManagement: String,
  val warrantySummary: String,
)

data class ChargeCurvePoint(
  val socPercent: Int,
  val powerKw: Int,
)

data class ChargingSpecs(
  val peakDcKw: Int,
  val avgDcKw10To80: Int,
  val tenToEightyMinutes: Int,
  val acOnboardKw: Double,
  val connectorStandard: String,
  val bidirectionalV2L: String,
  val bidirectionalV2H: Boolean,
  val preconditioningNav: Boolean,
  val curvePoints: List<ChargeCurvePoint>,
)

data class RangeRatings(
  val wltpKm: Int,
  val epaKm: Int,
  val cltcKm: Int,
  val realHighwayKm: Int,
  val efficiencyWhPerKm: Int,
)

data class SafetySpecs(
  val crashRatingSummary: String,
  val airbagCount: Int,
  val adasHardware: String,
  val autonomousLevel: String,
  val computeTops: Int,
  val activeFeatures: List<String>,
  val batteryProtection: String,
)

data class DimensionsSpecs(
  val lengthMm: Int,
  val widthMm: Int,
  val heightMm: Int,
  val wheelbaseMm: Int,
  val groundClearanceMm: Int,
  val curbWeightKg: Int,
  val cargoLiters: Int,
  val frunkLiters: Int,
  val turningCircleM: Double,
  val towingKg: Int,
)

data class PaintOption(
  val name: String,
  val hexColor: String,
  val isMatte: Boolean = false,
  val priceDeltaUsd: Int = 0,
)

data class WheelOption(
  val sizeInches: Int,
  val name: String,
  val rangeMultiplier: Double,
  val priceDeltaUsd: Int = 0,
)

data class InteriorOption(
  val name: String,
  val material: String,
  val seatingCapacity: Int,
  val displaySummary: String,
  val audioSystem: String,
  val priceDeltaUsd: Int = 0,
)

data class EvTrim(
  val id: String,
  val name: String,
  val drivetrain: String,
  val motorType: String,
  val peakPowerKw: Int,
  val torqueNm: Int,
  val zeroToHundredSec: Double,
  val topSpeedKmh: Int,
  val dragCoefficient: Double,
  val priceUsd: Int,
  val battery: BatteryPackSpecs,
  val charging: ChargingSpecs,
  val range: RangeRatings,
  val batteryTier: BatteryTier = BatteryTier.HIGH_END,
)

data class EvVehicle(
  val id: String,
  val brand: String,
  val model: String,
  val year: Int,
  val category: EvCategory = EvCategory.CAR,
  val region: EvRegion,
  val segment: EvSegment,
  val country: String,
  val tagline: String,
  val accentHex: String,
  val trims: List<EvTrim>,
  val paints: List<PaintOption>,
  val wheels: List<WheelOption>,
  val interiors: List<InteriorOption>,
  val safety: SafetySpecs,
  val dimensions: DimensionsSpecs,
  val lifecycle: VehicleLifecycle? = null,
  val isAiGenerated: Boolean = false,
  val launchStatus: LaunchStatus = LaunchStatus.RELEASED,
  val expectedLaunchWindow: String = "",
  val officialWebsiteUrl: String = "",
  val deepEngineeringStudy: List<String> = emptyList(),
  val imageUrl: String = "",
) {
  fun visualType(): VehicleVisualType = when {
    category == EvCategory.MOTORCYCLE_BIKE -> VehicleVisualType.MOTO
    category == EvCategory.PICKUP_TRUCK || category == EvCategory.HEAVY_LORRY -> VehicleVisualType.TRUCK
    category == EvCategory.BUS || category == EvCategory.VAN_MICRO -> VehicleVisualType.BUS
    segment == EvSegment.COMPACT_HATCH || segment == EvSegment.CITY_MICRO -> VehicleVisualType.HATCH
    segment == EvSegment.PERFORMANCE_SUV -> VehicleVisualType.SUV
    else -> VehicleVisualType.SEDAN
  }

  fun withCompleteBatteryTiers(): EvVehicle {
    if (trims.isEmpty()) return this
    val sorted = trims.sortedBy { it.battery.usableKwh * 1000.0 + it.priceUsd }
    val lowBase = sorted.first()
    val highBase = sorted.last()
    val hasAllThree = sorted.size >= 3 && sorted.map { it.batteryTier }.toSet().size == 3
    if (hasAllThree) return copy(trims = sorted)

    val taggedExisting = when (sorted.size) {
      1 -> listOf(highBase.copy(batteryTier = BatteryTier.HIGH_END))
      2 -> listOf(
        lowBase.copy(batteryTier = BatteryTier.LOW_END),
        highBase.copy(batteryTier = BatteryTier.HIGH_END),
      )
      else -> sorted.mapIndexed { idx, t ->
        val tier = when (idx) {
          0 -> BatteryTier.LOW_END
          sorted.lastIndex -> BatteryTier.HIGH_END
          else -> BatteryTier.MID_RANGE
        }
        t.copy(batteryTier = tier)
      }
    }

    fun scaleTrim(
      source: EvTrim,
      tier: BatteryTier,
      kwhFactor: Double,
      powerFactor: Double,
      dcFactor: Double,
      priceFactor: Double,
      chemOverride: String,
      tierSuffix: String,
      drivetrainHint: String,
    ): EvTrim {
      val gross = ((source.battery.grossKwh * kwhFactor) * 10.0).roundToInt() / 10.0
      val usable = ((source.battery.usableKwh * kwhFactor) * 10.0).roundToInt().coerceAtLeast(10) / 10.0
      val peakDc = (source.charging.peakDcKw * dcFactor).roundToInt().coerceAtLeast(1)
      val avgDc = (source.charging.avgDcKw10To80 * dcFactor).roundToInt().coerceAtLeast(1)
      val wltp = (source.range.wltpKm * kwhFactor * 1.03).roundToInt().coerceAtLeast(35)
      val epa = (source.range.epaKm * kwhFactor * 1.03).roundToInt().coerceAtLeast(30)
      val cltc = (source.range.cltcKm * kwhFactor * 1.03).roundToInt().coerceAtLeast(40)
      val highway = (source.range.realHighwayKm * kwhFactor * 1.03).roundToInt().coerceAtLeast(25)
      val eff = ((usable * 1000.0) / wltp.coerceAtLeast(1)).roundToInt().coerceAtLeast(10)
      return source.copy(
        id = "${source.id}_${tier.name.lowercase()}",
        name = "$tierSuffix (${usable} kWh)",
        drivetrain = drivetrainHint,
        peakPowerKw = (source.peakPowerKw * powerFactor).roundToInt().coerceAtLeast(1),
        torqueNm = (source.torqueNm * powerFactor).roundToInt().coerceAtLeast(5),
        zeroToHundredSec = (((source.zeroToHundredSec / powerFactor.coerceAtLeast(0.5)) * 10.0).roundToInt() / 10.0).coerceAtLeast(1.8),
        topSpeedKmh = (source.topSpeedKmh * (0.88 + 0.12 * powerFactor)).roundToInt().coerceAtLeast(45),
        priceUsd = (source.priceUsd * priceFactor).roundToInt().coerceAtLeast(800),
        batteryTier = tier,
        battery = source.battery.copy(
          chemistry = chemOverride,
          grossKwh = gross.coerceAtLeast(usable),
          usableKwh = usable,
        ),
        charging = source.charging.copy(
          peakDcKw = peakDc,
          avgDcKw10To80 = avgDc,
          tenToEightyMinutes = (source.charging.tenToEightyMinutes + if (tier == BatteryTier.LOW_END) 5 else 2),
          curvePoints = source.charging.curvePoints.map { pt ->
            pt.copy(powerKw = (pt.powerKw * dcFactor).roundToInt().coerceAtLeast(1))
          },
        ),
        range = RangeRatings(
          wltpKm = wltp,
          epaKm = epa,
          cltcKm = cltc,
          realHighwayKm = highway,
          efficiencyWhPerKm = eff,
        ),
      )
    }

    val byTier = linkedMapOf<BatteryTier, EvTrim>()
    taggedExisting.forEach { byTier.putIfAbsent(it.batteryTier, it) }

    if (BatteryTier.LOW_END !in byTier) {
      val lowChem = if (category == EvCategory.MOTORCYCLE_BIKE) "LFP / Standard Li-Ion Pack" else "LFP Standard Range Pack"
      byTier[BatteryTier.LOW_END] = scaleTrim(
        source = highBase,
        tier = BatteryTier.LOW_END,
        kwhFactor = 0.72,
        powerFactor = 0.68,
        dcFactor = 0.72,
        priceFactor = 0.74,
        chemOverride = lowChem,
        tierSuffix = "Low-End Standard",
        drivetrainHint = if (highBase.drivetrain.contains("AWD", ignoreCase = true) || highBase.drivetrain.contains("Dual", ignoreCase = true)) "Single-Motor RWD/FWD" else highBase.drivetrain,
      )
    }
    if (BatteryTier.MID_RANGE !in byTier) {
      byTier[BatteryTier.MID_RANGE] = scaleTrim(
        source = highBase,
        tier = BatteryTier.MID_RANGE,
        kwhFactor = 0.87,
        powerFactor = 0.84,
        dcFactor = 0.86,
        priceFactor = 0.87,
        chemOverride = "${highBase.battery.chemistry} (Long-Range)",
        tierSuffix = "Mid-Range Long Range",
        drivetrainHint = highBase.drivetrain,
      )
    }
    if (BatteryTier.HIGH_END !in byTier) {
      byTier[BatteryTier.HIGH_END] = highBase.copy(batteryTier = BatteryTier.HIGH_END)
    }

    val ordered = listOfNotNull(
      byTier[BatteryTier.LOW_END],
      byTier[BatteryTier.MID_RANGE],
      byTier[BatteryTier.HIGH_END],
    ) + taggedExisting.filter { it.batteryTier !in byTier.keys }
    return copy(trims = ordered.distinctBy { it.id })
  }

  fun flagshipTrim(): EvTrim =
    trims.firstOrNull { it.batteryTier == BatteryTier.HIGH_END } ?: trims.last()
  fun resolvedLifecycle(): VehicleLifecycle = lifecycle ?: VehicleLifecycle(
    inventedLocation = "$country Engineering & Design Center",
    manufacturedLocation = "$country Main EV Assembly Plant",
    planningAndConcept = "Clean-sheet dedicated electric platform planned for ${year - 3}–$year deployment.",
    productionStart = if (launchStatus == LaunchStatus.COMING_SOON) {
      "Coming Soon — Not Yet Officially Launched (${expectedLaunchWindow.ifBlank { "Expected $year+" }})"
    } else {
      "${year - 1} Series Production Ramp-Up"
    },
    evolutionAndUpdates = "Continuous OTA firmware updates for thermal pre-conditioning, BMS calibration, and ADAS.",
    endOfLifeAndRecycling = "10–15 year primary duty followed by stationary grid BESS second-life and >95% closed-loop hydrometallurgical Li/Ni/Co/Cu recovery.",
    timeline = listOf(
      LifecycleMilestone("${year - 3}", "Planning & Architecture", "Platform concept & pack architecture finalized in $country."),
      LifecycleMilestone("${year - 2}", "Prototype Validation", "Winter/thermal endurance and homologation testing completed."),
      LifecycleMilestone("${year - 1}", if (launchStatus == LaunchStatus.COMING_SOON) "Pre-Production" else "Start of Production", "Assembly tooling & validation in $country."),
      LifecycleMilestone("$year", if (launchStatus == LaunchStatus.COMING_SOON) "Projected Debut" else "Active Deployment", "Current spec with OTA powertrain & charging optimization."),
      LifecycleMilestone("${year + 10}+", "Second-Life & Recycling", "Pack repurposing into stationary energy storage & mineral recovery."),
    ),
  )

  fun resolvedOfficialUrl(): String {
    val raw = officialWebsiteUrl.trim()
    if (raw.startsWith("https://") || raw.startsWith("http://")) return raw
    return OfficialSiteRegistry.urlForBrand(brand)
  }

  fun resolvedDeepStudy(trim: EvTrim = trims.first()): List<String> {
    val b = trim.battery
    val c = trim.charging
    val cRate = if (b.usableKwh > 0.0) (c.peakDcKw / b.usableKwh) else 0.0
    val powerPerTon = if (dimensions.curbWeightKg > 0) (trim.peakPowerKw * 1000.0 / dimensions.curbWeightKg) else 0.0
    val ohmicDropRatio = if (b.architectureVolts > 400) {
      val iRatio = 400.0 / b.architectureVolts.toDouble()
      val heatReductionPct = ((1.0 - (iRatio * iRatio)) * 100.0).roundToInt()
      "$heatReductionPct% lower I²R busbar heat loss than a comparable 400V pack at equal kW."
    } else {
      "High-current copper busbar optimization tuned for thermal stability across 400V/low-voltage DC chargers."
    }
    val packReservePct = if (b.grossKwh > 0.0) (((b.grossKwh - b.usableKwh) / b.grossKwh) * 100.0).roundToInt() else 5
    val chargeMaintainPct = if (c.peakDcKw > 0) ((c.avgDcKw10To80.toDouble() / c.peakDcKw.toDouble()) * 100.0).roundToInt() else 70

    val synthesized = listOf(
      "Cell & Pack Study: ${b.chemistry} cells by ${b.cellSupplier} (${b.cellFormat}) operate at ${b.architectureVolts}V with a ~${packReservePct}% top/bottom buffer to guard SEI growth and extend cycle life past 1,500+ full cycles. $ohmicDropRatio",
      "DC Fast-Charge Plateau: Peak ${String.format("%.1f", cRate)}C charge rate (${c.peakDcKw} kW peak) sustains ${c.avgDcKw10To80} kW average from 10–80% SoC (${chargeMaintainPct}% plateau retention) using ${b.thermalManagement}.",
      "Specific Power & Dynamics: Delivering ${String.format("%.0f", powerPerTon)} W/kg continuous system output via ${trim.motorType}, reaching 0–100 km/h in ${trim.zeroToHundredSec}s with ${trim.dragCoefficient} Cd aerodynamic drag profile.",
      "Safety & Compute Margin: ${safety.crashRatingSummary} chassis encloses ${b.moduleLayout} shielded by ${safety.batteryProtection}, paired with ${safety.computeTops} TOPS (${safety.adasHardware}).",
    )
    return (deepEngineeringStudy + synthesized).distinct()
  }

  fun resolvedCompleteDossier(trim: EvTrim = flagshipTrim()): List<Pair<String, String>> {
    val b = trim.battery
    val c = trim.charging
    val r = trim.range
    val d = dimensions
    val lc = resolvedLifecycle()
    val interior = interiors.firstOrNull()
    val inverterType = if (b.architectureVolts >= 800) "Silicon Carbide (SiC) MOSFET 98%+ efficiency inverter" else if (b.architectureVolts >= 350) "High-density IGBT / SiC traction inverter" else "MOSFET low-voltage FOC vector controller"
    val regenEstimateKw = (trim.peakPowerKw * 0.45).roundToInt().coerceAtLeast(2)
    val chassisSpec = when (category) {
      EvCategory.MOTORCYCLE_BIKE -> "Inverted USD telescopic fork + preload monoshock, dual-channel regenerative ABS & IP67 frame rail."
      EvCategory.HEAVY_LORRY -> "Heavy air-ride tandem axle suspension, pneumatic disc + ${regenEstimateKw} kW continuous retarder braking."
      EvCategory.BUS -> "Low-floor ECAS kneeling air suspension, wide dual passenger doors & high-duty city regen retarder."
      EvCategory.PICKUP_TRUCK -> "High-strength ladder/skateboard hybrid frame, adaptive air/coil dampers & tow-haul brake controller."
      else -> "Structural battery-integrated monocoque, multi-link independent suspension & blended by-wire regen braking (up to ${regenEstimateKw} kW)."
    }
    return listOf(
      "Battery Tier & Electrochemistry" to "${trim.batteryTier.label} • ${b.chemistry} (${b.cellSupplier}) | ${b.grossKwh} kWh gross / ${b.usableKwh} kWh usable | ${b.architectureVolts}V | ${b.cellFormat} | ${b.moduleLayout}",
      "Inverter, Motor & Drive Topology" to "${trim.drivetrain} • ${trim.motorType} | $inverterType | ${trim.peakPowerKw} kW & ${trim.torqueNm} Nm | 0–100 in ${trim.zeroToHundredSec}s | Top ${trim.topSpeedKmh} km/h",
      "Chassis, Suspension & Brakes" to chassisSpec,
      "Thermal Loop & HVAC Efficiency" to "${b.thermalManagement} | Active BMS cell balancing (-25°C to +55°C operating envelope) & wasted-heat recovery.",
      "Charging Standards & V2X" to "${c.connectorStandard} | ${c.peakDcKw} kW Peak DC (avg ${c.avgDcKw10To80} kW, 10–80% in ${c.tenToEightyMinutes}m) | ${c.acOnboardKw} kW AC | V2L: ${c.bidirectionalV2L} | V2H: ${if (c.bidirectionalV2H) "Enabled" else "N/A"}",
      "Range Cycles & Aerodynamics" to "WLTP ${r.wltpKm} km • EPA ${r.epaKm} km • CLTC ${r.cltcKm} km • Highway ${r.realHighwayKm} km | ${r.efficiencyWhPerKm} Wh/km | Cd ${trim.dragCoefficient}",
      "Cabin, Cockpit & Connectivity" to "${interior?.material ?: "Automotive tech interior"} (${interior?.seatingCapacity ?: 5} seats) | ${interior?.displaySummary ?: "Digital HUD & OTA Telemetry"} | ${interior?.audioSystem ?: "Audio suite"}",
      "Dimensions, Mass & Towing" to "${d.lengthMm}×${d.widthMm}×${d.heightMm} mm (WB ${d.wheelbaseMm} mm) | Clearance ${d.groundClearanceMm} mm | Curb ${d.curbWeightKg} kg | Cargo ${d.cargoLiters} L + Frunk ${d.frunkLiters} L | Tow ${d.towingKg} kg",
      "Origin, Manufacturing & Recycling" to "Invented: ${lc.inventedLocation} | Made in: ${lc.manufacturedLocation} | SOP: ${lc.productionStart} | End-of-Life: ${lc.endOfLifeAndRecycling}",
    )
  }
}

data class ActiveEvConfig(
  val vehicle: EvVehicle,
  val trim: EvTrim,
  val paint: PaintOption,
  val wheel: WheelOption,
  val interior: InteriorOption,
) {
  val slotKey: String
    get() = "${vehicle.id}|${trim.id}|${paint.name}|${wheel.sizeInches}|${interior.name}"

  val totalPriceUsd: Int
    get() = trim.priceUsd + paint.priceDeltaUsd + wheel.priceDeltaUsd + interior.priceDeltaUsd

  fun effectiveRangeKm(cycle: RangeCycle): Int {
    val baseKm = when (cycle) {
      RangeCycle.WLTP -> trim.range.wltpKm
      RangeCycle.EPA -> trim.range.epaKm
      RangeCycle.CLTC -> trim.range.cltcKm
    }
    return (baseKm * wheel.rangeMultiplier).roundToInt()
  }

  fun effectiveHighwayKm(): Int = (trim.range.realHighwayKm * wheel.rangeMultiplier).roundToInt()

  fun powerHp(): Int = (trim.peakPowerKw * 1.34102).roundToInt()

  fun torqueLbFt(): Int = (trim.torqueNm * 0.73756).roundToInt()
}

object OfficialSiteRegistry {
  private val brandMap = mapOf(
    "tata" to "https://ev.tatamotors.com",
    "mahindra" to "https://www.mahindraelectricautomobile.com",
    "maruti" to "https://www.nexaexperience.com/e-vitara",
    "mg" to "https://www.mgmotor.co.in",
    "ather" to "https://www.atherenergy.com",
    "ola" to "https://www.olaelectric.com",
    "ultraviolette" to "https://www.ultraviolette.com",
    "tvs" to "https://www.tvsmotor.com/electric-vehicles",
    "bajaj" to "https://www.chetak.com",
    "chetak" to "https://www.chetak.com",
    "royal enfield" to "https://www.royalenfield.com",
    "flying flea" to "https://www.flyingflea.royalenfield.com",
    "simple" to "https://www.simpleenergy.in",
    "revolt" to "https://www.revoltmotors.com",
    "olectra" to "https://olectra.com",
    "switch" to "https://www.switchmobility.tech",
    "ashok" to "https://www.switchmobility.tech",
    "eicher" to "https://www.eichertrucksandbuses.com",
    "lucid" to "https://lucidmotors.com",
    "tesla" to "https://www.tesla.com",
    "rivian" to "https://rivian.com",
    "ford" to "https://www.ford.com/electric",
    "chevrolet" to "https://www.chevrolet.com/electric",
    "chevy" to "https://www.chevrolet.com/electric",
    "gmc" to "https://www.gmc.com/electric-vehicles",
    "honda" to "https://automobiles.honda.com",
    "afeela" to "https://www.shm-afeela.com",
    "sony honda" to "https://www.shm-afeela.com",
    "porsche" to "https://www.porsche.com",
    "ferrari" to "https://www.ferrari.com",
    "bmw" to "https://www.bmw.com",
    "mercedes" to "https://www.mercedes-benz.com",
    "audi" to "https://www.audi.com",
    "volkswagen" to "https://www.volkswagen.com",
    "vw" to "https://www.volkswagen.com",
    "volvo" to "https://www.volvocars.com",
    "polestar" to "https://www.polestar.com",
    "rimac" to "https://www.rimac-automobili.com",
    "lotus" to "https://www.lotuscars.com",
    "renault" to "https://www.renault.co.uk/electric-vehicles.html",
    "citroen" to "https://www.citroen.com",
    "dacia" to "https://www.dacia.co.uk",
    "skoda" to "https://www.skoda-auto.com",
    "cupra" to "https://www.cupraofficial.com",
    "rolls" to "https://www.rolls-roycemotorcars.com",
    "xiaomi" to "https://www.xiaomiev.com",
    "byd" to "https://www.byd.com",
    "yangwang" to "https://www.byd.com",
    "nio" to "https://www.nio.com",
    "xpeng" to "https://www.xpeng.com",
    "zeekr" to "https://www.zeekrglobal.com",
    "li auto" to "https://www.lixiang.com",
    "wuling" to "https://www.sgmw.com.cn",
    "yutong" to "https://en.yutong.com",
    "hyundai" to "https://www.hyundai.com",
    "kia" to "https://www.kia.com",
    "nissan" to "https://www.nissan-global.com",
    "toyota" to "https://www.toyota.com",
    "vinfast" to "https://vinfastauto.us",
    "zero" to "https://zeromotorcycles.com",
    "energica" to "https://www.energicamotor.com",
    "kawasaki" to "https://www.kawasaki.com",
    "gogoro" to "https://www.gogoro.com",
    "stark" to "https://starkfuture.com",
    "livewire" to "https://www.livewire.com",
    "scania" to "https://www.scania.com",
    "solaris" to "https://www.solarisbus.com",
    "man" to "https://www.man.eu",
    "cadillac" to "https://www.cadillac.com/electric",
    "dodge" to "https://www.dodge.com",
    "jeep" to "https://www.jeep.com",
    "ram" to "https://www.ramtrucks.com",
    "acura" to "https://www.acura.com",
    "slate" to "https://www.slate.auto",
    "hero" to "https://www.vidaworld.com",
    "vida" to "https://www.vidaworld.com",
    "river" to "https://www.rideriver.com",
    "suzuki" to "https://www.suzukimotorcycle.co.in",
    "matter" to "https://www.matter.in",
    "jbm" to "https://www.jbmgroup.com",
    "peugeot" to "https://www.peugeot.com",
    "fiat" to "https://www.fiat.com",
    "alfa" to "https://www.alfaromeo.com",
    "mini" to "https://www.mini.com",
    "alpine" to "https://www.alpinecars.com",
    "smart" to "https://www.smart.com",
    "daf" to "https://www.daf.com",
    "wrightbus" to "https://wrightbus.com",
    "can-am" to "https://can-am.brp.com/on-road",
    "verge" to "https://www.vergemotorcycles.com",
    "denza" to "https://www.byd.com",
    "avatr" to "https://www.avatr.com",
    "onvo" to "https://www.onvo.cn",
    "togg" to "https://www.togg.com.tr",
    "proton" to "https://emas.proton.com",
    "genesis" to "https://www.genesis.com",
    "lexus" to "https://www.lexus.com",
    "subaru" to "https://www.subaru.com",
  )

  fun urlForBrand(brand: String): String {
    val lower = brand.lowercase()
    brandMap.entries.firstOrNull { lower.contains(it.key) }?.let { return it.value }
    val slug = lower.replace(Regex("[^a-z0-9]"), "")
    return if (slug.isNotBlank()) "https://www.google.com/search?q=$slug+electric+vehicle+official+site" else "https://www.iea.org/topics/electric-vehicles"
  }
}

object UnitFormatter {
  fun formatDistance(km: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$km km" else "${(km * 0.621371).roundToInt()} mi"

  fun formatPower(kw: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$kw kW" else "${(kw * 1.34102).roundToInt()} hp"

  fun formatTorque(nm: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$nm Nm" else "${(nm * 0.73756).roundToInt()} lb-ft"

  fun formatSpeed(kmh: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$kmh km/h" else "${(kmh * 0.621371).roundToInt()} mph"

  fun formatLength(mm: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$mm mm" else String.format("%.1f in", mm / 25.4)

  fun formatWeight(kg: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$kg kg" else "${(kg * 2.20462).roundToInt()} lb"

  fun formatVolume(liters: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$liters L" else String.format("%.1f cu ft", liters * 0.0353147)

  fun formatEfficiency(whPerKm: Int, unit: UnitSystem): String =
    if (unit == UnitSystem.METRIC) "$whPerKm Wh/km"
    else String.format("%.1f mi/kWh", 1000.0 / (whPerKm * 1.60934))

  const val USD_TO_INR_RATE = 86.5

  fun usdToInr(usd: Int): Long = (usd.toLong() * USD_TO_INR_RATE).roundToLong()

  fun formatInr(inrAmount: Long): String {
    val absVal = kotlin.math.abs(inrAmount)
    val sign = if (inrAmount < 0) "-" else ""
    return when {
      absVal >= 10_000_000L -> "${sign}₹${String.format(Locale.US, "%.2f", absVal / 10_000_000.0)} Cr"
      absVal >= 100_000L -> "${sign}₹${String.format(Locale.US, "%.2f", absVal / 100_000.0)} L"
      else -> "${sign}₹${String.format(Locale.US, "%,d", absVal)}"
    }
  }

  fun formatPrice(usd: Int, currency: PriceCurrency = PriceCurrency.USD): String = when (currency) {
    PriceCurrency.USD -> "$${String.format(Locale.US, "%,d", usd)}"
    PriceCurrency.INR -> formatInr(usdToInr(usd))
  }

  fun formatBothPrices(usd: Int): String =
    "${formatPrice(usd, PriceCurrency.USD)} • ${formatPrice(usd, PriceCurrency.INR)}"
}

object CountryRegistry {
  fun flagFor(country: String): String = when {
    country.contains("USA", ignoreCase = true) || country.contains("United States", ignoreCase = true) -> "🇺🇸"
    country.contains("China", ignoreCase = true) -> "🇨🇳"
    country.contains("Germany", ignoreCase = true) -> "🇩🇪"
    country.contains("India", ignoreCase = true) -> "🇮🇳"
    country.contains("Korea", ignoreCase = true) -> "🇰🇷"
    country.contains("Japan", ignoreCase = true) -> "🇯🇵"
    country.contains("UK", ignoreCase = true) || country.contains("United Kingdom", ignoreCase = true) -> "🇬🇧"
    country.contains("France", ignoreCase = true) -> "🇫🇷"
    country.contains("Sweden", ignoreCase = true) -> "🇸🇪"
    country.contains("Italy", ignoreCase = true) -> "🇮🇹"
    country.contains("Croatia", ignoreCase = true) -> "🇭🇷"
    country.contains("Vietnam", ignoreCase = true) -> "🇻🇳"
    country.contains("Netherlands", ignoreCase = true) -> "🇳🇱"
    country.contains("Poland", ignoreCase = true) -> "🇵🇱"
    country.contains("Taiwan", ignoreCase = true) -> "🇹🇼"
    country.contains("Austria", ignoreCase = true) -> "🇦🇹"
    country.contains("Spain", ignoreCase = true) -> "🇪🇸"
    country.contains("Czech", ignoreCase = true) -> "🇨🇿"
    country.contains("Romania", ignoreCase = true) -> "🇷🇴"
    country.contains("Turkey", ignoreCase = true) -> "🇹🇷"
    country.contains("Malaysia", ignoreCase = true) -> "🇲🇾"
    country.contains("Canada", ignoreCase = true) -> "🇨🇦"
    country.contains("Finland", ignoreCase = true) -> "🇫🇮"
    country.contains("Estonia", ignoreCase = true) -> "🇪🇪"
    country.contains("Mexico", ignoreCase = true) -> "🇲🇽"
    else -> "🌐"
  }

  fun primaryCountry(country: String): String {
    val raw = country.split("/").first().trim()
    return when {
      raw.equals("USA", ignoreCase = true) -> "United States"
      raw.equals("UK", ignoreCase = true) -> "United Kingdom"
      else -> raw
    }
  }
}
