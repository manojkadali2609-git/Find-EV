package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.domain.model.SavedComparison
import com.example.domain.model.SavedEvConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class GarageRepositoryRuleTest : FirestoreEmulatorTestBase() {

  @Test
  fun saveAndObserveConfig_authenticatedOwner_succeeds() = runBlocking {
    val uid = signInTestUser(ALICE_EMAIL)
    val repo = GarageRepository(firestore)
    val config = SavedEvConfig(
      userId = uid,
      evId = "lucid_air",
      brand = "Lucid",
      model = "Air",
      trimId = "sapphire",
      trimName = "Sapphire",
      paintName = "Sapphire Blue",
      paintHex = "#1E3A8A",
      wheelSizeInches = 20,
      interiorName = "Mojave Alcantara",
      estimatedRangeWltpKm = 694,
      batteryChemistry = "NCA 21700",
      batteryKwh = 118.0,
      peakDcKw = 300,
      priceUsd = 249000,
      notes = "Track setup",
    )

    val docId = withTimeout(DEFAULT_TIMEOUT_MS) { repo.saveConfig(config) }
    assertTrue(docId.isNotBlank())

    val configs = withTimeout(FLOW_TIMEOUT_MS) {
      repo.observeSavedConfigs(uid).first { list -> list.any { it.id == docId } }
    }
    assertTrue(configs.any { it.id == docId && it.brand == "Lucid" })

    withTimeout(DEFAULT_TIMEOUT_MS) { repo.deleteConfig(docId) }
  }

  @Test
  fun saveAndObserveComparison_authenticatedOwner_succeeds() = runBlocking {
    val uid = signInTestUser(ALICE_EMAIL)
    val repo = GarageRepository(firestore)
    val comparison = SavedComparison(
      userId = uid,
      title = "Hyper-Sedan Benchmark",
      slotKeys = listOf("lucid_air|sapphire", "porsche_taycan|turbo_gt"),
      slotLabels = listOf("Lucid Air Sapphire", "Porsche Taycan Turbo GT"),
      rangeCycle = "WLTP",
    )

    val cmpId = withTimeout(DEFAULT_TIMEOUT_MS) { repo.saveComparison(comparison) }
    assertTrue(cmpId.isNotBlank())

    val list = withTimeout(FLOW_TIMEOUT_MS) {
      repo.observeSavedComparisons(uid).first { it.any { item -> item.id == cmpId } }
    }
    assertEquals("WLTP", list.first { it.id == cmpId }.rangeCycle)

    withTimeout(DEFAULT_TIMEOUT_MS) { repo.deleteComparison(cmpId) }
  }

  @Test
  fun getSavedConfig_crossUserAccess_failsWithPermissionDenied() = runBlocking {
    val aliceUid = signInTestUser(ALICE_EMAIL)
    val aliceRepo = GarageRepository(firestore)
    val docId = withTimeout(DEFAULT_TIMEOUT_MS) {
      aliceRepo.saveConfig(
        SavedEvConfig(
          userId = aliceUid,
          evId = "porsche_taycan",
          brand = "Porsche",
          model = "Taycan",
          trimId = "turbo_gt",
          trimName = "Turbo GT",
          paintName = "Purple Sky",
          paintHex = "#5B21B6",
          wheelSizeInches = 21,
          interiorName = "Race-Tex",
          estimatedRangeWltpKm = 555,
          batteryChemistry = "NMC 811 Pouch",
          batteryKwh = 97.0,
          peakDcKw = 320,
          priceUsd = 230000,
        ),
      )
    }

    signInTestUser(BOB_EMAIL)
    val bobRepo = GarageRepository(firestore)
    try {
      withTimeout(DEFAULT_TIMEOUT_MS) { bobRepo.getSavedConfigForOwner(aliceUid, docId) }
      fail("Expected PERMISSION_DENIED for cross-user read")
    } catch (e: Exception) {
      val fsEx = e.unwrapFirestoreException()
      assertNotNull("Expected FirebaseFirestoreException, got $e", fsEx)
      assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx!!.code)
    }
  }

  @Test
  fun observeSavedConfigs_unauthenticated_failsWithPermissionDenied() = runBlocking {
    auth.signOut()
    val repo = GarageRepository(firestore)
    try {
      withTimeout(FLOW_TIMEOUT_MS) { repo.observeSavedConfigs("alice_unauth").first() }
      fail("Expected PERMISSION_DENIED when unauthenticated")
    } catch (e: Exception) {
      val fsEx = e.unwrapFirestoreException()
      assertNotNull("Expected FirebaseFirestoreException, got $e", fsEx)
      assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx!!.code)
    }
  }

  private companion object {
    const val ALICE_EMAIL = "alice_ev@test.com"
    const val BOB_EMAIL = "bob_ev@test.com"
    const val DEFAULT_TIMEOUT_MS = 5000L
    const val FLOW_TIMEOUT_MS = 4000L
  }
}
