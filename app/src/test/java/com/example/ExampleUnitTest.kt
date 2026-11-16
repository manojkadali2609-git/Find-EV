package com.example

import com.example.data.catalog.EvEducationHub
import com.example.data.catalog.EvPhotoRegistry
import com.example.data.catalog.GlobalEvCatalog
import com.example.domain.model.BatteryTier
import com.example.domain.model.CountryRegistry
import com.example.domain.model.EvCategory
import com.example.domain.model.LaunchStatus
import com.example.domain.model.PriceCurrency
import com.example.domain.model.UnitFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun dualCurrencyFormatting_supportsUsdAndInr() {
    assertEquals("$49,900", UnitFormatter.formatPrice(49_900, PriceCurrency.USD))
    assertEquals("₹86,500", UnitFormatter.formatPrice(1_000, PriceCurrency.INR))
    assertEquals("₹16.87 L", UnitFormatter.formatPrice(19_500, PriceCurrency.INR))
    assertEquals("₹1.30 Cr", UnitFormatter.formatPrice(150_000, PriceCurrency.INR))
    val both = UnitFormatter.formatBothPrices(19_500)
    assertTrue(both.contains("$19,500"))
    assertTrue(both.contains("₹16.87 L"))
  }

  @Test
  fun catalog_coversAllEvCategories_andUniqueIds() {
    val catalog = GlobalEvCatalog.defaultCatalog()
    assertTrue("Catalog should contain 115+ EVs worldwide, found ${catalog.size}", catalog.size >= 115)
    assertEquals("All vehicle IDs must be unique", catalog.size, catalog.map { it.id }.toSet().size)

    val presentCategories = catalog.map { it.category }.toSet()
    val requiredCategories = setOf(
      EvCategory.CAR,
      EvCategory.MOTORCYCLE_BIKE,
      EvCategory.PICKUP_TRUCK,
      EvCategory.HEAVY_LORRY,
      EvCategory.BUS,
      EvCategory.VAN_MICRO,
    )
    assertTrue("Catalog missing required EV categories: $requiredCategories vs $presentCategories", presentCategories.containsAll(requiredCategories))
  }

  @Test
  fun catalog_hasAllBatteryTiers_realPhotosRegistry_andGlobalCoverage() {
    val catalog = GlobalEvCatalog.defaultCatalog()
    val countries = catalog.map { CountryRegistry.primaryCountry(it.country) }.toSet()
    assertTrue("Should span 18+ countries worldwide, found $countries", countries.size >= 18)

    val indiaVehicles = catalog.filter { CountryRegistry.primaryCountry(it.country) == "India" }
    assertTrue("Should include 20+ Indian EVs, found ${indiaVehicles.size}", indiaVehicles.size >= 20)

    val releasedCount = catalog.count { it.launchStatus == LaunchStatus.RELEASED }
    val comingSoonCount = catalog.count { it.launchStatus == LaunchStatus.COMING_SOON }
    assertTrue("Should contain 105+ released EVs, found $releasedCount", releasedCount >= 105)
    assertTrue("Should contain upcoming COMING_SOON EVs", comingSoonCount >= 5)

    assertTrue("Super EV Hub should have 6 educational modules", EvEducationHub.modules.size >= 6)

    val requiredTiers = setOf(BatteryTier.LOW_END, BatteryTier.MID_RANGE, BatteryTier.HIGH_END)
    catalog.forEach { ev ->
      val lc = ev.resolvedLifecycle()
      assertTrue("${ev.id} missing inventedLocation", lc.inventedLocation.isNotBlank())
      assertTrue("${ev.id} missing manufacturedLocation", lc.manufacturedLocation.isNotBlank())
      assertTrue("${ev.id} missing planningAndConcept", lc.planningAndConcept.isNotBlank())
      assertTrue("${ev.id} missing productionStart", lc.productionStart.isNotBlank())
      assertTrue("${ev.id} missing endOfLifeAndRecycling", lc.endOfLifeAndRecycling.isNotBlank())
      assertTrue("${ev.id} missing trims", ev.trims.isNotEmpty())
      assertTrue(
        "${ev.id} must offer Low-End, Mid-Range, and High-End battery tiers, found ${ev.trims.map { it.batteryTier }}",
        ev.trims.map { it.batteryTier }.toSet().containsAll(requiredTiers),
      )
      assertNotNull("${ev.id} must map to visual type", ev.visualType())
      assertTrue("${ev.id} missing charging curve", ev.flagshipTrim().charging.curvePoints.size >= 2)
      assertTrue("${ev.id} missing valid official URL", ev.resolvedOfficialUrl().startsWith("https://"))
      assertTrue("${ev.id} missing deep engineering study", ev.resolvedDeepStudy().size >= 4)
      assertTrue("${ev.id} missing complete dossier", ev.resolvedCompleteDossier().size >= 9)

      val photoSpec = EvPhotoRegistry.entries[ev.id]
      assertNotNull("${ev.id} must be registered in EvPhotoRegistry for real internet photo", photoSpec)
      assertTrue("${ev.id} wikiTitle blank", photoSpec!!.wikiTitle.isNotBlank())
      assertTrue("${ev.id} commonsQuery blank", photoSpec.commonsQuery.isNotBlank())
      val direct = EvPhotoRegistry.directPhotoUrl(ev.id)
      if (direct != null) {
        assertTrue("${ev.id} direct photo must use HTTPS Wikimedia Commons", direct.startsWith("https://commons.wikimedia.org/"))
      }
    }
  }
}
