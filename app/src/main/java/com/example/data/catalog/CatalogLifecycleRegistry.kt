package com.example.data.catalog

import com.example.domain.model.EvCategory
import com.example.domain.model.LifecycleMilestone
import com.example.domain.model.VehicleLifecycle

object CatalogLifecycleRegistry {

  fun categoryFor(id: String): EvCategory = when (id) {
    "rivian_r1t", "tesla_cybertruck" -> EvCategory.PICKUP_TRUCK
    else -> EvCategory.CAR
  }

  fun lifecycleFor(id: String): VehicleLifecycle? = map[id]

  private val map: Map<String, VehicleLifecycle> = mapOf(
    "lucid_air" to VehicleLifecycle(
      inventedLocation = "Newark, California, USA (Atieva / Lucid R&D Lab)",
      manufacturedLocation = "Casa Grande, Arizona, USA (AMP-1 Factory) & KAEC, Saudi Arabia (AMP-2 CKD)",
      planningAndConcept = "Conceived in 2014 under Project Atieva ('Edna' 900hp test van) and unveiled as the Lucid Air Alpha prototype in Dec 2016 using Formula E battery expertise.",
      productionStart = "September 2021 at Casa Grande AMP-1 (Dream Edition); Sapphire tri-motor production began late 2023.",
      evolutionAndUpdates = "2024–2026 updates introduced heat-pump Wunderbox thermal efficiency, 900V Sapphire torque vectoring, NACS port compatibility, and 5 miles/kWh Pure efficiency.",
      endOfLifeAndRecycling = "Active production. End-of-life 21700 modules target stationary solar BESS second-life with Redwood Materials closed-loop >95% nickel/cobalt/lithium recovery.",
      timeline = listOf(
        LifecycleMilestone("2014", "Invention & Mule Testing", "Atieva powertrain & Wunderbox inverter invented in Silicon Valley."),
        LifecycleMilestone("2016", "Concept Debut", "Lucid Air prototype unveiled targeting 400+ mile range."),
        LifecycleMilestone("2021", "SOP (Casa Grande)", "First customer deliveries of Dream Edition (520 mi EPA)."),
        LifecycleMilestone("2023", "Sapphire Launch", "1,234 hp tri-motor 900V flagship enters production."),
        LifecycleMilestone("2032+", "Pack Second-Life", "Circular battery disassembly and mineral refining."),
      ),
    ),
    "porsche_taycan" to VehicleLifecycle(
      inventedLocation = "Weissach Development Centre, Baden-Württemberg, Germany",
      manufacturedLocation = "Stuttgart-Zuffenhausen, Germany (CO2-Neutral Dedicated Taycan Plant)",
      planningAndConcept = "Initiated in 2015 as the Porsche Mission E concept at IAA Frankfurt, pioneering 800V production passenger EV architecture.",
      productionStart = "September 2019 in Zuffenhausen with a 2-speed rear transaxle and J1 skateboard chassis.",
      evolutionAndUpdates = "2025/2026 J1 II major overhaul raised peak DC charging to 320 kW, increased pack capacity to 105 kWh gross, added active ride suspension, and launched the 760 kW Turbo GT.",
      endOfLifeAndRecycling = "Active platform. Retired LG pouch modules enter Volkswagen Group Salzgitter pilot recycling for black-mass cathode recovery.",
      timeline = listOf(
        LifecycleMilestone("2015", "Mission E Concept", "800V Porsche concept revealed at Frankfurt Motor Show."),
        LifecycleMilestone("2019", "Zuffenhausen SOP", "First 800V series EV enters full production."),
        LifecycleMilestone("2024", "J1.2 Major Refresh", "New silicon-carbide rear motor, 320 kW DC & Turbo GT."),
        LifecycleMilestone("2034+", "Circular Recovery", "Zuffenhausen closed-loop cell reclamation."),
      ),
    ),
    "tesla_model_s" to VehicleLifecycle(
      inventedLocation = "San Carlos & Palo Alto, California, USA",
      manufacturedLocation = "Fremont, California, USA (Tesla Fremont Factory) & Tilburg, Netherlands (historic EU assembly)",
      planningAndConcept = "Planned in 2007 under codename 'WhiteStar' by Franz von Holzhausen and Tesla engineering as a ground-up aluminum luxury EV after the Roadster.",
      productionStart = "June 22, 2012 at Fremont Factory (formerly NUMMI plant).",
      evolutionAndUpdates = "Evolved from RWD 60/85 kWh (2012) to Dual Motor AWD & Autopilot (2014), Ludicrous P100D (2016), 'Palladium' Plaid carbon-sleeved tri-motor + heat pump + horizontal screen (2021), and Steer-by-Wire/HW4 (2024–2026).",
      endOfLifeAndRecycling = "Early 2012–2016 packs now actively serviced via remanufactured packs or recycled at Gigafactory Nevada & Redwood Materials (recovering >92% battery metals).",
      timeline = listOf(
        LifecycleMilestone("2008", "WhiteStar Planning", "Clean-sheet skateboard chassis conceived in California."),
        LifecycleMilestone("2012", "Production Start", "Fremont deliveries begin; sets EV safety & range benchmarks."),
        LifecycleMilestone("2021", "Palladium Plaid", "Carbon-wrapped rotor tri-motor & 1,020 hp powertrain."),
        LifecycleMilestone("2026+", "End-of-Life Loop", "Early 18650 packs recycled into Nevada Gigafactory feedstock."),
      ),
    ),
    "xiaomi_su7" to VehicleLifecycle(
      inventedLocation = "Beijing & Shanghai Automotive R&D Centers, China",
      manufacturedLocation = "Beijing Economic-Technological Development Area (Yizhuang Hyperfactory), China",
      planningAndConcept = "Announced by Lei Jun in March 2021 ('Xiaomi EV') with a $10B commitment, developing 9100t hyper-casting, HyperEngine V6s/V8s motors, and Modena 800V SiC platform.",
      productionStart = "March 2024 in Beijing Yizhuang automated hyperfactory (one car rolled off every 76 seconds at peak).",
      evolutionAndUpdates = "Expanded from Standard/Max to 1,548 PS SU7 Ultra Nürburgring edition with dual-V8s + V6s tri-motor and Qilin 2.0 5.2C fast-charge cells.",
      endOfLifeAndRecycling = "Active production. CATL Cell-to-Body (CTB) inverted packs designed for modular disassembly via CATL Brunp recycling network.",
      timeline = listOf(
        LifecycleMilestone("2021", "Program Kickoff", "Xiaomi forms automotive engineering division in Beijing."),
        LifecycleMilestone("2023", "Modena Tech Reveal", "800V CTB pack & 21,000 rpm HyperEngine unveiled."),
        LifecycleMilestone("2024", "Yizhuang SOP", "Record-breaking Chinese launch with 100k+ first-year deliveries."),
        LifecycleMilestone("2034+", "CTB Recycling", "CATL Brunp hydrometallurgical cathode recovery."),
      ),
    ),
    "hyundai_ioniq5_n" to VehicleLifecycle(
      inventedLocation = "Namyang R&D Center, Hwaseong, South Korea & Nürburgring N Test Center, Germany",
      manufacturedLocation = "Ulsan EV Dedicated Plant, South Korea & Bryan County Metaplant, Georgia, USA",
      planningAndConcept = "Previewed as Hyundai 45 EV Concept (2019), built on the clean-sheet 800V E-GMP multi-inverter architecture.",
      productionStart = "2021 (Ioniq 5 standard) and Late 2023 / Early 2024 for the track-hardened Ioniq 5 N.",
      evolutionAndUpdates = "2025/2026 upgrade bumped pack from 77.4 to 84 kWh, added N e-Shift simulated 8-speed DCT, N Drift Optimizer, and native NACS port in North America.",
      endOfLifeAndRecycling = "Active production. Hyundai Motor Group partners with SK On & Korean battery circularity hubs for stationary ESS second life.",
      timeline = listOf(
        LifecycleMilestone("2019", "45 EV Concept", "Retro-futuristic parametric pixel design unveiled in Frankfurt."),
        LifecycleMilestone("2021", "E-GMP Launch", "800V 18-minute fast charging democratized in mass market."),
        LifecycleMilestone("2024", "Ioniq 5 N Debut", "478 kW track EV with active thermal cooling & N e-Shift."),
        LifecycleMilestone("2034+", "ESS Second-Life", "Reclaimed 800V packs deployed for solar microgrids."),
      ),
    ),
    "rimac_nevera_r" to VehicleLifecycle(
      inventedLocation = "Sveta Nedelja (Zagreb), Croatia",
      manufacturedLocation = "Rimac Campus, Kerestinec, Croatia",
      planningAndConcept = "Originated as the C_Two project in 2016 following Mate Rimac's e-M3 and Concept_One; engineered from carbon monocoque up for 1.4+ MW discharge.",
      productionStart = "2022 (Nevera homologated worldwide); Nevera R limited 40-unit evolution introduced 2024–2025.",
      evolutionAndUpdates = "Nevera R shifts to next-gen 108 kWh structural pack, 1,571 kW quad-motor R-AWTV torque vectoring, higher downforce aero, and 0–300 km/h in 8.66s.",
      endOfLifeAndRecycling = "Collector-grade low volume with bespoke factory pack refurbishment & structural monocoque lifetime support in Croatia.",
      timeline = listOf(
        LifecycleMilestone("2018", "C_Two Prototype", "Geneva debut of Croatia's 1,914 hp electric hypercar."),
        LifecycleMilestone("2022", "Nevera Deliveries", "Breaks 23 acceleration/braking world records in a single day."),
        LifecycleMilestone("2024", "Nevera R Evolution", "2,107 hp track-focused evolution with 108 kWh pack."),
      ),
    ),
    "rivian_r1t" to VehicleLifecycle(
      inventedLocation = "Plymouth, Michigan & Irvine, California, USA",
      manufacturedLocation = "Normal, Illinois, USA (Former Mitsubishi Plant)",
      planningAndConcept = "Developed from 2015–2018 under RJ Scaringe as the world's first mass-produced electric adventure pickup ('skateboard' R1 platform).",
      productionStart = "September 2021 (First production electric pickup delivered ahead of legacy OEMs).",
      evolutionAndUpdates = "2025/2026 Gen-2 overhaul cut 1.6 miles of wiring via zonal ECU architecture, introduced in-house Enduro/Ascend motors, LFP Standard pack, and 1,025 hp Quad-Max.",
      endOfLifeAndRecycling = "Active production. High-strength steel + aluminum body and modular 4695/2170 packs designed for utility fleet refurbishment and recycling.",
      timeline = listOf(
        LifecycleMilestone("2018", "LA Auto Show Debut", "R1T skateboard & Gear Tunnel unveiled."),
        LifecycleMilestone("2021", "First Electric Pickup", "Normal, IL ships first production electric pickup globally."),
        LifecycleMilestone("2024", "Gen-2 Zonal Redesign", "New compute, Enduro motors, LFP option & Tri/Quad Max."),
      ),
    ),
    "nio_et9" to VehicleLifecycle(
      inventedLocation = "Munich, Germany (Design) & Shanghai / Hefei, China (Powertrain R&D)",
      manufacturedLocation = "NeoPark F2 Smart Factory, Hefei, Anhui, China",
      planningAndConcept = "Conceived in 2021 as NIO's NT 3.0 925V technological tour-de-force featuring SkyRide hydraulic active suspension and steer-by-wire.",
      productionStart = "Q1 2025 at Hefei NeoPark F2.",
      evolutionAndUpdates = "Supports both 600 kW 5C ultra-fast DC charging AND 3-minute automated battery swapping across 2,500+ Power Swap Stations.",
      endOfLifeAndRecycling = "Battery-as-a-Service (BaaS) ecosystem natively manages pack aging, swapping degraded packs out before customer range loss and recycling centrally.",
      timeline = listOf(
        LifecycleMilestone("2021", "NT 3.0 Planning", "900V & dual Shenji 5nm ADAS chip architecture started."),
        LifecycleMilestone("2023", "NIO Day Reveal", "ET9 flagship executive sedan & SkyRide chassis unveiled."),
        LifecycleMilestone("2025", "Hefei SOP", "925V 5C charging + 3-min battery swap enters service."),
      ),
    ),
    "byd_seal" to VehicleLifecycle(
      inventedLocation = "Shenzhen, Guangdong, China (BYD Global HQ & Battery Lab)",
      manufacturedLocation = "Changzhou, Hefei, & Xi'an, China + Rayong, Thailand & Szeged, Hungary (planned)",
      planningAndConcept = "Originated from the Ocean-X Concept (2021) as BYD's first e-Platform 3.0 sedan with structural Cell-to-Body (CTB) LFP Blade integration.",
      productionStart = "Mid-2022 in China; exported globally across Europe, Australia, Latin America, and Asia from 2023.",
      evolutionAndUpdates = "2025/2026 Evo update adds 800V SiC on top trims, LiDAR DiPilot 300 option, and Disus-C adaptive damping.",
      endOfLifeAndRecycling = "Cobalt-free LFP Blade chemistry achieves extreme thermal stability (nail-penetration safe) and 3,000+ cycle longevity before iron-phosphate recycling.",
      timeline = listOf(
        LifecycleMilestone("2020", "Blade Battery Launch", "BYD invents nail-penetration-safe structural LFP Blade cell."),
        LifecycleMilestone("2022", "CTB Production", "Cell-to-Body Seal enters mass production."),
        LifecycleMilestone("2025", "800V Seal Evo", "Global export & 800V high-voltage update."),
      ),
    ),
    "renault_5_etech" to VehicleLifecycle(
      inventedLocation = "Guyancourt Technocentre, Île-de-France, France",
      manufacturedLocation = "Douai ElectriCity Plant, Hauts-de-France, France (Motors built in Cléon)",
      planningAndConcept = "Inspired by the iconic 1972 Renault 5 and announced in 2021 under 'Renaulution', reviving affordable European-built B-segment EVs.",
      productionStart = "Late 2024 at Ampere ElectriCity Douai with 85%+ circular local supply chain within 300 km.",
      evolutionAndUpdates = "Features bidirectional V2G AC charging with Mobilize grid credits, ChatGPT-integrated OpenR Link, and Alpine A290 hot-hatch sibling.",
      endOfLifeAndRecycling = "Built at Europe's first circular-economy EV hub ('The Future Is NEUTRAL') targeting 85% overall vehicle recyclability.",
      timeline = listOf(
        LifecycleMilestone("2021", "Prototype Unveiled", "Retro-modern Renault 5 prototype stuns European market."),
        LifecycleMilestone("2024", "Douai ElectriCity SOP", "French-made AmpR Small EV enters production with V2G."),
        LifecycleMilestone("2034+", "Refactory Flins", "Battery remanufacturing & circular recycling at Flins Refactory."),
      ),
    ),
    "nissan_sakura" to VehicleLifecycle(
      inventedLocation = "Atsugi Technical Center, Kanagawa, Japan (NMKV Joint Venture)",
      manufacturedLocation = "Mizushima Plant, Kurashiki, Okayama, Japan",
      planningAndConcept = "Planned around 2019 (IMk concept) to bring silent electric torque and heat-pump efficiency to Japan's ultra-compact Kei car regulation.",
      productionStart = "June 2022; rapidly became Japan's #1 best-selling EV and won Japan Car of the Year.",
      evolutionAndUpdates = "20 kWh pack tuned specifically for ~30 km average daily Japanese commuting plus emergency V2H home backup during typhoons/earthquakes.",
      endOfLifeAndRecycling = "Retired 20 kWh packs feed directly into 4R Energy (Nissan/Sumitomo) in Namie, Fukushima for solar streetlamps and stationary storage.",
      timeline = listOf(
        LifecycleMilestone("2019", "IMk Concept", "Tokyo Motor Show debut of luxury Kei EV concept."),
        LifecycleMilestone("2022", "Mizushima SOP", "Wins Japan Car of the Year; dominates domestic EV share."),
        LifecycleMilestone("2032+", "4R Energy Reuse", "Pack second life via 4R Energy Namie plant."),
      ),
    ),
    "tesla_cybertruck" to VehicleLifecycle(
      inventedLocation = "Hawthorne Design Studio, California & Austin Engineering, USA",
      manufacturedLocation = "Gigafactory Texas, Austin, Texas, USA",
      planningAndConcept = "Conceived by Franz von Holzhausen & Elon Musk from 2018–Nov 2019 with an ultra-hard 30X cold-rolled stainless steel exoskeleton, 48V low-voltage bus, and 800V structural 4680 pack.",
      productionStart = "November 30, 2023 at Giga Texas after developing bespoke Giga Press & air-bending stainless stamping.",
      evolutionAndUpdates = "2024–2026 firmware unlocked steer-by-wire rear-wheel steering, 325+ kW V4 Supercharging, Powershare 11.5 kW V2H home backup, and FSD Supervised.",
      endOfLifeAndRecycling = "Structural 4680 dry-cathode packs and unpainted stainless panels enable direct steel remelting and zero-solvent battery cathode recycling.",
      timeline = listOf(
        LifecycleMilestone("2019", "Exoskeleton Reveal", "Wedge stainless prototype unveiled in Hawthorne, CA."),
        LifecycleMilestone("2023", "Giga Texas SOP", "First 800V + 48V + steer-by-wire production vehicle."),
        LifecycleMilestone("2025", "V4 & Powershare", "Full bidirectional home backup & global FSD expansion."),
      ),
    ),
    "kia_ev9" to VehicleLifecycle(
      inventedLocation = "Namyang R&D Center, South Korea",
      manufacturedLocation = "AutoLand Gwangmyeong, South Korea & West Point, Georgia, USA",
      planningAndConcept = "Teased as Concept EV9 at LA Auto Show 2021 to bring 800V E-GMP architecture to 3-row family SUVs.",
      productionStart = "May 2023 in South Korea; 2024–2026 added US assembly and high-performance GT trim.",
      evolutionAndUpdates = "Pioneered Kia Connect OTA feature-on-demand, bidirectional V2H/V2L, and native NACS support.",
      endOfLifeAndRecycling = "Recycled fishing-net cabin fabrics paired with Korean SK On / Hyundai circular ESS second-life programs.",
    ),
    "xpeng_g9" to VehicleLifecycle(
      inventedLocation = "Guangzhou, Guangdong, China (XPeng Motors)",
      manufacturedLocation = "Zhaoqing & Guangzhou Smart Factories, China",
      planningAndConcept = "Engineered in 2020–2022 as China's first mass-produced 800V SiC SUV supporting 4C/5C ultra-fast charging.",
      productionStart = "September 2022 in Zhaoqing; 2024/2025/2026 updates upgraded to 5C AI cells and Turing AI ADAS.",
      evolutionAndUpdates = "Slashed 10–80% charging under 12 minutes on XPeng S4/S5 liquid-cooled 800 kW stations.",
      endOfLifeAndRecycling = "CALB/EVE prismatic packs designed for modular module replacement and automated hydrometallurgical recovery.",
    ),
    "mercedes_eqs" to VehicleLifecycle(
      inventedLocation = "Sindelfingen, Baden-Württemberg, Germany",
      manufacturedLocation = "Factory 56, Sindelfingen, Germany (CO2-Neutral)",
      planningAndConcept = "Previewed as Vision EQS (2019), engineered around EVA2 dedicated luxury architecture setting a record 0.20 Cd drag coefficient.",
      productionStart = "May 2021 at Factory 56 in Sindelfingen.",
      evolutionAndUpdates = "2025/2026 update raised usable battery to 118 kWh, restored the upright grille & standing Mercedes star, and expanded Drive Pilot Level 3 to 95 km/h.",
      endOfLifeAndRecycling = "Mercedes-Benz Kuppenheim Recycling Plant recovers >96% of lithium, nickel, and cobalt in Germany.",
    ),
    "tesla_model_3" to VehicleLifecycle(
      inventedLocation = "Palo Alto & Hawthorne, California, USA",
      manufacturedLocation = "Fremont (USA), Gigafactory Shanghai (China), & Export Global Hubs",
      planningAndConcept = "Codename 'BlueStar' since 2006; unveiled March 2016 as Tesla's mass-market EV with panoramic glass and minimalist single-screen interior.",
      productionStart = "July 2017 in Fremont; Shanghai production launched Dec 2019; Project Highland major redesign debuted 2023–2024.",
      evolutionAndUpdates = "Highland overhaul cut drag to 0.219 Cd, added acoustic double glass, rear passenger screen, ventilated seats, and stalkless steering.",
      endOfLifeAndRecycling = "Over 2M+ units globally; Gigafactory Shanghai & Nevada recycle early 2017–2020 2170 packs into new cell cathodes.",
    ),
    "lotus_emeya" to VehicleLifecycle(
      inventedLocation = "Hethel, Norfolk, UK & Coventry (Design) + Wuhan, China (EV Engineering)",
      manufacturedLocation = "Wuhan Intelligent EV Plant, Hubei, China",
      planningAndConcept = "Developed on Geely/Lotus EPA 800V architecture combining British active aerodynamics (active front grille shutters, rear diffuser & twin-layer spoiler).",
      productionStart = "Q1 2024 in Wuhan for China, UK, and European markets.",
      evolutionAndUpdates = "Demonstrated 402 kW peak DC charging in independent European tests (10–80% in 14 minutes).",
      endOfLifeAndRecycling = "High-rate pouch cells engineered with rapid thermal venting and CATL-partnered material recycling.",
    ),
    "bmw_i7" to VehicleLifecycle(
      inventedLocation = "Munich FIZ Innovation Center, Germany",
      manufacturedLocation = "Dingolfing Plant, Bavaria, Germany (100% Green Hydro Power)",
      planningAndConcept = "Conceived under BMW's flexible CLAR 'Power of Choice' strategy alongside 7 Series, featuring a 31.3\" 8K Theatre Screen and rare-earth-free ESM motors.",
      productionStart = "July 2022 at Dingolfing Plant.",
      evolutionAndUpdates = "M70 xDrive dual-motor flagship introduced 485 kW output and Level 3 Personal Pilot highway autonomy in Germany.",
      endOfLifeAndRecycling = "Rare-earth-free rotors avoid neodymium mining; secondary batteries operate as mobile charging hubs at Dingolfing.",
    ),
    "volvo_ex90" to VehicleLifecycle(
      inventedLocation = "Torslanda, Gothenburg, Sweden",
      manufacturedLocation = "Ridgeville (Charleston), South Carolina, USA & Chengdu, China",
      planningAndConcept = "Born from Volvo Concept Recharge (2021) as Volvo's first software-defined SPA2 vehicle with standard roof Luminar LiDAR and Battery Passport.",
      productionStart = "June 2024 in Charleston, South Carolina.",
      evolutionAndUpdates = "First production car globally shipping with a blockchain-backed Battery Passport tracking cobalt/lithium provenance from mine to recycler.",
      endOfLifeAndRecycling = "Built with 15% recycled steel, 25% recycled aluminum, and traceable Battery Passport end-of-life material recovery.",
    ),
  )
}
