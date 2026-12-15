package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "studio_draft")
data class StudioDraftEntity(
    @PrimaryKey val id: Int = 1,
    val imagePath: String? = null,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
    val imageSizeBytes: Long = 0L,
    val scenarioText: String = "",
    val negativePrompt: String = "",
    val motionCue: String = "",
    val cameraCue: String = "",
    val lightingCue: String = "",
    val backgroundCue: String = "",
    val durationSeconds: Int = 30,
    val aspectRatio: String = "9:16",
    val quality: String = "720p",
    val styleId: String = "cinematic",
    val cameraMovementId: String = "cinematic_movement",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey val id: String,
    val sourceImagePath: String,
    val outputVideoPath: String?,
    val scenarioText: String,
    val negativePrompt: String,
    val durationSeconds: Int,
    val aspectRatio: String,
    val quality: String,
    val styleId: String,
    val cameraMovementId: String,
    val providerId: String,
    val remoteJobId: String?,
    val status: String, // QUEUED, RUNNING, MERGING, COMPLETED, FAILED, CANCELLED
    val progressPercent: Int,
    val statusMessage: String,
    val errorMessage: String?,
    val fileSizeBytes: Long,
    val creditsCharged: Int,
    val scenesCount: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_scripts")
data class SavedScriptEntity(
    @PrimaryKey val id: String,
    val title: String,
    val scenarioText: String,
    val negativePrompt: String,
    val languageCode: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "credit_wallet")
data class CreditWalletEntity(
    @PrimaryKey val id: Int = 1,
    val balance: Int = 100,
    val initializedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "credit_transactions",
    indices = [Index(value = ["referenceKey"], unique = true)]
)
data class CreditTransactionEntity(
    @PrimaryKey val id: String,
    val referenceKey: String,
    val type: String, // WELCOME_BONUS, GENERATION_DEDUCTION
    val amountDelta: Int,
    val balanceAfter: Int,
    val description: String,
    val projectId: String?,
    val createdAt: Long = System.currentTimeMillis()
)
