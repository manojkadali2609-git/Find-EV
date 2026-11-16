package com.example.data.catalog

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
import com.example.domain.model.PaintOption
import com.example.domain.model.RangeRatings
import com.example.domain.model.SafetySpecs
import com.example.domain.model.VehicleLifecycle
import com.example.domain.model.WheelOption
import kotlin.math.roundToInt

internal fun buildEvSpec(
  id: String,
  brand: String,
  model: String,
  year: Int,
  category: EvCategory,
  region: EvRegion,
  segment: EvSegment,
  country: String,
  tagline: String,
  accentHex: String,
  officialWebsiteUrl: String,
  launchStatus: LaunchStatus = LaunchStatus.RELEASED,
  expectedLaunchWindow: String = "Released in Market",
  trimName: String,
  drivetrain: String,
  motorType: String,
  peakPowerKw: Int,
  torqueNm: Int,
  zeroToHundredSec: Double,
  topSpeedKmh: Int,
  dragCoefficient: Double,
  priceUsd: Int,
  chemistry: String,
  cellSupplier: String,
  grossKwh: Double,
  usableKwh: Double,
  architectureVolts: Int,
  cellFormat: String,
  thermalManagement: String,
  peakDcKw: Int,
  tenToEightyMinutes: Int,
  acOnboardKw: Double,
  connectorStandard: String,
  bidirectionalV2L: String,
  bidirectionalV2H: Boolean,
  wltpKm: Int,
  epaKm: Int,
  cltcKm: Int,
  realHighwayKm: Int,
  crashRatingSummary: String,
  airbagCount: Int,
  adasHardware: String,
  autonomousLevel: String,
  computeTops: Int,
  activeFeatures: List<String>,
  lengthMm: Int,
  widthMm: Int,
  heightMm: Int,
  wheelbaseMm: Int,
  groundClearanceMm: Int,
  curbWeightKg: Int,
  cargoLiters: Int,
  frunkLiters: Int,
  seatingCapacity: Int,
  displaySummary: String,
  audioSystem: String,
  inventedLocation: String,
  manufacturedLocation: String,
  planningOrigin: String,
  productionStart: String,
  evolutionAndUpdates: String,
  endOfLifeAndRecycling: String,
  deepEngineeringStudy: List<String>,
  extraTrims: List<EvTrim> = emptyList(),
  paintOptions: List<PaintOption>? = null,
): EvVehicle {
  val effWh = ((usableKwh * 1000.0) / wltpKm.coerceAtLeast(30)).roundToInt().coerceAtLeast(10)
  val curve = listOf(
    ChargeCurvePoint(5, (peakDcKw * 0.88).roundToInt().coerceAtLeast(1)),
    ChargeCurvePoint(15, peakDcKw),
    ChargeCurvePoint(35, (peakDcKw * 0.90).roundToInt().coerceAtLeast(1)),
    ChargeCurvePoint(55, (peakDcKw * 0.72).roundToInt().coerceAtLeast(1)),
    ChargeCurvePoint(75, (peakDcKw * 0.46).roundToInt().coerceAtLeast(1)),
    ChargeCurvePoint(80, (peakDcKw * 0.36).roundToInt().coerceAtLeast(1)),
    ChargeCurvePoint(90, (peakDcKw * 0.20).roundToInt().coerceAtLeast(1)),
  )

  val primaryTrim = EvTrim(
    id = "${id}_primary",
    name = trimName,
    drivetrain = drivetrain,
    motorType = motorType,
    peakPowerKw = peakPowerKw,
    torqueNm = torqueNm,
    zeroToHundredSec = zeroToHundredSec,
    topSpeedKmh = topSpeedKmh,
    dragCoefficient = dragCoefficient,
    priceUsd = priceUsd,
    battery = BatteryPackSpecs(
      chemistry = chemistry,
      cellSupplier = cellSupplier,
      grossKwh = grossKwh,
      usableKwh = usableKwh,
      architectureVolts = architectureVolts,
      cellFormat = cellFormat,
      moduleLayout = "Integrated Thermal Vault Pack",
      thermalManagement = thermalManagement,
      warrantySummary = if (category == EvCategory.MOTORCYCLE_BIKE) "5–8 yr Pack Coverage" else "8 yr / 160,000+ km (70% SoH)",
    ),
    charging = ChargingSpecs(
      peakDcKw = peakDcKw,
      avgDcKw10To80 = (peakDcKw * 0.74).roundToInt().coerceAtLeast(1),
      tenToEightyMinutes = tenToEightyMinutes,
      acOnboardKw = acOnboardKw,
      connectorStandard = connectorStandard,
      bidirectionalV2L = bidirectionalV2L,
      bidirectionalV2H = bidirectionalV2H,
      preconditioningNav = peakDcKw >= 50,
      curvePoints = curve,
    ),
    range = RangeRatings(
      wltpKm = wltpKm,
      epaKm = epaKm,
      cltcKm = cltcKm,
      realHighwayKm = realHighwayKm,
      efficiencyWhPerKm = effWh,
    ),
  )

  val wheelSize = when (category) {
    EvCategory.MOTORCYCLE_BIKE -> 17
    EvCategory.HEAVY_LORRY, EvCategory.BUS -> 22
    EvCategory.PICKUP_TRUCK -> 20
    EvCategory.VAN_MICRO -> 14
    else -> 19
  }

  return EvVehicle(
    id = id,
    brand = brand,
    model = model,
    year = year,
    category = category,
    region = region,
    segment = segment,
    country = country,
    tagline = tagline,
    accentHex = accentHex,
    trims = listOf(primaryTrim) + extraTrims,
    paints = paintOptions ?: listOf(
      PaintOption("Electric Signature", accentHex),
      PaintOption("Obsidian Metallic", "#111827"),
      PaintOption("Lunar Silver", "#94A3B8"),
    ),
    wheels = listOf(
      WheelOption(wheelSize, "${wheelSize}\" Aero Standard", 1.00, 0),
      WheelOption(wheelSize + 1, "${wheelSize + 1}\" Performance Alloy", 0.94, if (category == EvCategory.MOTORCYCLE_BIKE) 450 else 1800),
    ),
    interiors = listOf(
      InteriorOption("Factory Tech Cabin", "Sustainable Vegan Composite", seatingCapacity, displaySummary, audioSystem, 0),
    ),
    safety = SafetySpecs(
      crashRatingSummary = crashRatingSummary,
      airbagCount = airbagCount,
      adasHardware = adasHardware,
      autonomousLevel = autonomousLevel,
      computeTops = computeTops,
      activeFeatures = activeFeatures,
      batteryProtection = "Reinforced high-strength IP67/IP68 underbody armor & thermal runaway venting",
    ),
    dimensions = DimensionsSpecs(
      lengthMm = lengthMm,
      widthMm = widthMm,
      heightMm = heightMm,
      wheelbaseMm = wheelbaseMm,
      groundClearanceMm = groundClearanceMm,
      curbWeightKg = curbWeightKg,
      cargoLiters = cargoLiters,
      frunkLiters = frunkLiters,
      turningCircleM = if (category == EvCategory.MOTORCYCLE_BIKE) 4.4 else if (category == EvCategory.BUS || category == EvCategory.HEAVY_LORRY) 21.0 else 11.2,
      towingKg = if (category == EvCategory.PICKUP_TRUCK || category == EvCategory.HEAVY_LORRY) 5000 else 1200,
    ),
    lifecycle = VehicleLifecycle(
      inventedLocation = inventedLocation,
      manufacturedLocation = manufacturedLocation,
      planningAndConcept = planningOrigin,
      productionStart = productionStart,
      evolutionAndUpdates = evolutionAndUpdates,
      endOfLifeAndRecycling = endOfLifeAndRecycling,
      timeline = listOf(
        LifecycleMilestone("${year - 3}", "Planning & Architecture", planningOrigin),
        LifecycleMilestone("${year - 1}", if (launchStatus == LaunchStatus.COMING_SOON) "Pre-Production Validation" else "Series Production", productionStart),
        LifecycleMilestone("$year", if (launchStatus == LaunchStatus.COMING_SOON) "Projected Debut" else "Market Deployment", evolutionAndUpdates),
        LifecycleMilestone("${year + 10}+", "Second-Life & Recycling", endOfLifeAndRecycling),
      ),
    ),
    launchStatus = launchStatus,
    expectedLaunchWindow = expectedLaunchWindow,
    officialWebsiteUrl = officialWebsiteUrl,
    deepEngineeringStudy = deepEngineeringStudy,
  )
}
