package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CreateVideoJobRequest(
    @Json(name = "provider") val provider: String,
    @Json(name = "image_base64") val imageBase64: String,
    @Json(name = "prompt") val prompt: String,
    @Json(name = "negative_prompt") val negativePrompt: String,
    @Json(name = "duration_seconds") val durationSeconds: Int,
    @Json(name = "aspect_ratio") val aspectRatio: String,
    @Json(name = "quality") val quality: String,
    @Json(name = "style") val style: String,
    @Json(name = "camera_movement") val cameraMovement: String,
    @Json(name = "scene_index") val sceneIndex: Int = 1,
    @Json(name = "total_scenes") val totalScenes: Int = 1,
    @Json(name = "continuity_notes") val continuityNotes: String = ""
)

@JsonClass(generateAdapter = true)
data class CreateVideoJobResponse(
    @Json(name = "job_id") val jobId: String,
    @Json(name = "status") val status: String,
    @Json(name = "provider") val provider: String? = null
)

@JsonClass(generateAdapter = true)
data class VideoJobStatusResponse(
    @Json(name = "job_id") val jobId: String,
    @Json(name = "status") val status: String, // queued, processing, completed, failed, cancelled
    @Json(name = "progress") val progress: Int? = null,
    @Json(name = "video_url") val videoUrl: String? = null,
    @Json(name = "error_message") val errorMessage: String? = null
)

@JsonClass(generateAdapter = true)
data class BackendHealthResponse(
    @Json(name = "status") val status: String,
    @Json(name = "version") val version: String? = null
)

@JsonClass(generateAdapter = true)
data class BackendCapabilitiesResponse(
    @Json(name = "provider") val provider: String,
    @Json(name = "max_single_clip_seconds") val maxSingleClipSeconds: Int,
    @Json(name = "supported_qualities") val supportedQualities: List<String>,
    @Json(name = "supported_aspect_ratios") val supportedAspectRatios: List<String>
)
