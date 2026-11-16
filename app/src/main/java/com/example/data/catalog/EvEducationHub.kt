package com.example.data.catalog

data class EvEducationModule(
  val id: String,
  val categoryBadge: String,
  val title: String,
  val subtitle: String,
  val keyTakeaways: List<String>,
  val deepDiveText: String,
  val askAiPrompt: String,
)

object EvEducationHub {
  val modules: List<EvEducationModule> = listOf(
    EvEducationModule(
      id = "battery_chemistry",
      categoryBadge = "ELECTROCHEMISTRY",
      title = "Battery Chemistries: LFP vs NMC vs NCA vs Solid-State",
      subtitle = "Why some packs charge to 100% daily while others chase maximum Wh/kg.",
      keyTakeaways = listOf(
        "LFP (LiFePO4) & Blade: Zero cobalt/nickel, 3,000+ cycles, extreme thermal stability (>270°C runaway onset), daily 100% charge friendly.",
        "NMC 811 / NCMA: ~260–300 Wh/kg high energy density for long-range highways and performance EVs; optimal daily charge 80%.",
        "NCA (21700/4680): Peak energy density and cold-weather discharge power used in Lucid Air & Tesla Model S/X.",
        "Sodium-Ion & Semi-Solid: Cold-climate resilience (-30°C) and next-gen 360–500 Wh/kg sulfide/oxide solid electrolytes.",
      ),
      deepDiveText = "Every lithium-ion EV cell balances four pillars: specific energy (Wh/kg), cycle life, fast-charge C-rate, and thermal runaway threshold. Cell-to-Pack (CTP) and Cell-to-Body (CTB) remove intermediate module housings, letting LFP Blade packs reach volumetric energy close to traditional modular NMC.",
      askAiPrompt = "Compare LFP Blade, NMC 811, NCA 4680, and Solid-State batteries in terms of thermal stability, winter range loss, cost per kWh, and real-world lifespan.",
    ),
    EvEducationModule(
      id = "voltage_architecture",
      categoryBadge = "POWER ELECTRONICS",
      title = "Voltage Physics: 48V–72V Bikes vs 400V vs 800V–1000V+",
      subtitle = "How doubling pack voltage quarters I²R copper busbar heat loss.",
      keyTakeaways = listOf(
        "48V–72V Architecture: Safe low-voltage envelope for scooters & urban bikes (Ather, Ola, Bajaj Chetak, Honda Activa e).",
        "400V Class: Mature global supply chain; hits up to 250 kW DC briefly at ~625A before cable/plug thermal limits.",
        "800V–900V Class: Halves current at equal kW (P = V × I) and reduces Joule heat (P_loss = I²R) by 75% for sustained 300–540 kW stops.",
        "1000V+ Flash Architecture: Heavy Class-8 trucks (MCS 1,000 kW) and next-gen 10C hypercars replenishing 400 km in ~5–10 minutes.",
      ),
      deepDiveText = "Charging cables on CCS2 and NACS are capped around 500A–650A liquid-cooled continuous current. Only by stepping pack voltage from 400V up to 800V–950V can chargers deliver 320–520 kW without overheating pins. Dual-bank 800V packs (like Audi Q6 & Porsche Macan) dynamically split into two parallel 400V banks on legacy chargers.",
      askAiPrompt = "Explain in detail how 800V and 900V EV battery architectures cut I2R heat loss by 75%, and how bank-switching works at 400V chargers.",
    ),
    EvEducationModule(
      id = "motors_inverters",
      categoryBadge = "DRIVETRAIN & SILICON CARBIDE",
      title = "EV Motors & SiC Inverters: PMSM, Induction, EESM & Axial-Flux",
      subtitle = "Inside the stator windings, rare-earth magnets, and 98% SiC MOSFET switching.",
      keyTakeaways = listOf(
        "PMSM / IPM-SynRM: Highest efficiency across mixed speeds (95–97%); uses neodymium magnets inside an interior iron rotor.",
        "AC Induction (ASM): Zero magnets and zero drag when unpowered—ideal as an instantly-disconnectable front boost motor in AWD EVs.",
        "EESM (BMW, Renault, Nissan): Replaces rare-earth magnets with brushed/inductive copper rotor coils, slashing supply-chain dependence.",
        "Axial-Flux (Ferrari, Yasa): Pancake geometry delivering 2x–3x torque density per kg. SiC inverters cut switching loss by ~70% vs IGBT.",
      ),
      deepDiveText = "Unlike combustion engines limited to narrow torque bands, electric motors develop maximum torque from 0 RPM—though ultra-high-speed highway cruising benefits from a 2-speed rear gearbox (Porsche Taycan, Mercedes CLA EV, Audi e-tron GT) or a mechanical front-axle disconnect clutch.",
      askAiPrompt = "Compare Permanent Magnet Synchronous Motors (PMSM), Induction Motors, Magnet-Free EESM, and Axial-Flux Motors, plus why Silicon Carbide (SiC) inverters improve EV range.",
    ),
    EvEducationModule(
      id = "charging_c_rate",
      categoryBadge = "INFRASTRUCTURE & V2X",
      title = "Charging Standards, C-Rate Curves & Bidirectional V2L/V2H/V2G",
      subtitle = "Why peak kW is only half the story—how 10–80% plateau retention wins road trips.",
      keyTakeaways = listOf(
        "Connectors Worldwide: CCS2 (Europe, India, APAC), NACS / J3400 (North America), GB/T (China), MCS (Megawatt Lorries/Buses), LECCS (Indian 2-wheelers).",
        "C-Rate Explained: Charging a 100 kWh pack at 300 kW equals 3C; 5C+ cells (Xiaomi SU7 Ultra, Zeekr 7X) charge 10–80% in ~11 minutes.",
        "Pre-conditioning: Heating cells to 30–35°C en route prevents lithium plating and doubles winter DC speed.",
        "V2L / V2H / V2G: Turns your EV pack into a 3.6–19.2 kW mobile AC generator, whole-home backup, or grid-stabilizing asset.",
      ),
      deepDiveText = "An EV charges fastest when empty because lithium ions easily intercalate into open graphite/silicon anode layers. As State of Charge climbs past 60–80%, internal resistance rises and the BMS tapers current to avoid metallic lithium plating. Comparing the area under the 10–80% curve beats comparing peak headline kW.",
      askAiPrompt = "Explain EV DC charging curves, C-rate limits, lithium plating prevention, and global plug standards (CCS2 vs NACS vs MCS vs GB/T vs LECCS).",
    ),
    EvEducationModule(
      id = "range_aerodynamics",
      categoryBadge = "PHYSICS & TEST CYCLES",
      title = "Range Ratings (WLTP vs EPA vs CLTC vs IDC) & Drag Physics",
      subtitle = "How frontal area, Cd, wheel diameter, and speed dictate real highway range.",
      keyTakeaways = listOf(
        "EPA (USA): Strictest multi-cycle + 0.70 derate factor; closest to brisk 110 km/h highway driving.",
        "WLTP (Europe/Global): ~15–20% higher than EPA due to lower average speed (46.5 km/h) and mild temperatures.",
        "CLTC (China) & MIDC/IDC (India): Urban stop-and-go heavy cycles; typically 25–35% above steady-speed highway reality.",
        "Aerodynamic Drag Power Scales with Velocity Cubed (P_aero ~ Cd × A × v³): Doubling speed from 60 to 120 km/h multiplies air resistance power by 8x.",
      ),
      deepDiveText = "At city speeds below 50 km/h, rolling resistance and accessory loads dominate—which is why regenerative braking yields extraordinary city range. Above 100 km/h, aerodynamic drag (Cd × Frontal Area) accounts for over 65% of total battery drain, making flush door handles, active aero shutters, and smaller aero wheels critical.",
      askAiPrompt = "How do WLTP, EPA, CLTC, and Indian MIDC EV range test cycles differ, and how much range do 21-inch wheels or 120 km/h highway speeds cost?",
    ),
    EvEducationModule(
      id = "thermal_recycling",
      categoryBadge = "LIFECYCLE & SAFETY",
      title = "Thermal Runaway Armor, Heat Pumps & Closed-Loop Recycling",
      subtitle = "From mine & gigafactory to second-life grid storage and 95%+ mineral recovery.",
      keyTakeaways = listOf(
        "Thermal Management: 8-way Octovalves scavenge waste heat from inverters and motors to warm winter cabins while cutting range loss by 25–35%.",
        "Pack Safety Armor: Aero-grade mica sheets, ceramic separators, unidirectional pressure relief vents, and millisecond pyro-fuses.",
        "15–20 Year Duty: Modern packs retain >80% SoH past 300,000+ km before transitioning smoothly to stationary solar/wind ESS farms.",
        "95%+ Mineral Recovery: Direct cathode recycling & hydrometallurgy extract battery-grade lithium, nickel, cobalt, copper & graphite repeatedly.",
      ),
      deepDiveText = "Unlike single-use fossil fuels that are burned permanently once per tank, >95% of the critical minerals inside an EV battery remain intact at end-of-vehicle life. European Battery Passport regulations and domestic Indian/US recyclers ensure recycled minerals actually hold purer crystal morphology than virgin mined ore.",
      askAiPrompt = "Explain the full lifecycle of an EV battery from raw mineral extraction and thermal safety engineering to second-life grid storage and 95%+ hydrometallurgical recycling.",
    ),
  )
}
