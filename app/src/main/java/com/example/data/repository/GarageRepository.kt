package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.domain.model.SavedComparison
import com.example.domain.model.SavedEvConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GarageRepository(
  private val db: FirebaseFirestore,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id),
    ),
  )

  private val auth get() = Firebase.auth

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Garage.")
  }

  fun observeSavedConfigs(userId: String): Flow<List<SavedEvConfig>> = flow {
    val path = "users/$userId/savedConfigs"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("savedConfigs")
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            SavedEvConfig::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  suspend fun saveConfig(config: SavedEvConfig): String {
    val uid = requireUserId()
    val docRef = if (config.id.isNotBlank()) {
      db.collection("users").document(uid).collection("savedConfigs").document(config.id)
    } else {
      db.collection("users").document(uid).collection("savedConfigs").document()
    }
    val payload = buildMap<String, Any> {
      put("userId", uid)
      put("evId", config.evId)
      put("brand", config.brand)
      put("model", config.model)
      put("trimId", config.trimId)
      put("trimName", config.trimName)
      put("paintName", config.paintName)
      put("paintHex", config.paintHex)
      put("wheelSizeInches", config.wheelSizeInches)
      put("interiorName", config.interiorName)
      put("estimatedRangeWltpKm", config.estimatedRangeWltpKm)
      put("batteryChemistry", config.batteryChemistry)
      put("batteryKwh", config.batteryKwh)
      put("peakDcKw", config.peakDcKw)
      put("priceUsd", config.priceUsd)
      config.notes?.takeIf { it.isNotBlank() }?.let { put("notes", it) }
      put("createdAt", config.createdAt ?: FieldValue.serverTimestamp())
      put("updatedAt", FieldValue.serverTimestamp())
    }
    try {
      docRef.set(payload).await()
      return docRef.id
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (config.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE,
        docRef.path,
      )
      throw e
    }
  }

  suspend fun deleteConfig(configId: String) {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("savedConfigs").document(configId)
    try {
      docRef.delete().await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path)
      throw e
    }
  }

  fun observeSavedComparisons(userId: String): Flow<List<SavedComparison>> = flow {
    val path = "users/$userId/savedComparisons"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("savedComparisons")
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            SavedComparison::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  suspend fun saveComparison(comparison: SavedComparison): String {
    val uid = requireUserId()
    require(comparison.slotKeys.size in 2..3) { "Comparison requires 2 to 3 vehicles." }
    val docRef = if (comparison.id.isNotBlank()) {
      db.collection("users").document(uid).collection("savedComparisons").document(comparison.id)
    } else {
      db.collection("users").document(uid).collection("savedComparisons").document()
    }
    val payload = mapOf(
      "userId" to uid,
      "title" to comparison.title,
      "slotKeys" to comparison.slotKeys,
      "slotLabels" to comparison.slotLabels,
      "rangeCycle" to comparison.rangeCycle,
      "createdAt" to (comparison.createdAt ?: FieldValue.serverTimestamp()),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    try {
      docRef.set(payload).await()
      return docRef.id
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (comparison.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE,
        docRef.path,
      )
      throw e
    }
  }

  suspend fun deleteComparison(comparisonId: String) {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid).collection("savedComparisons").document(comparisonId)
    try {
      docRef.delete().await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path)
      throw e
    }
  }

  suspend fun getSavedConfigForOwner(ownerId: String, configId: String): SavedEvConfig? {
    val docRef = db.collection("users").document(ownerId).collection("savedConfigs").document(configId)
    try {
      return docRef.get().await().toObject(
        SavedEvConfig::class.java,
        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, docRef.path)
      throw e
    }
  }
}
