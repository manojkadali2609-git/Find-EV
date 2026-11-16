package com.example.domain.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class SavedEvConfig(
  @DocumentId val id: String = "",
  val userId: String = "",
  val evId: String = "",
  val brand: String = "",
  val model: String = "",
  val trimId: String = "",
  val trimName: String = "",
  val paintName: String = "",
  val paintHex: String = "#00E5FF",
  val wheelSizeInches: Int = 20,
  val interiorName: String = "",
  val estimatedRangeWltpKm: Int = 500,
  val batteryChemistry: String = "",
  val batteryKwh: Double = 80.0,
  val peakDcKw: Int = 250,
  val priceUsd: Int = 50000,
  val notes: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class SavedComparison(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val slotKeys: List<String> = emptyList(),
  val slotLabels: List<String> = emptyList(),
  val rangeCycle: String = "WLTP",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)
