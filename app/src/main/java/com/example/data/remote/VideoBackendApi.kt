package com.example.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Base64
import com.example.domain.model.CameraMovement
import com.example.domain.model.ProviderCapabilities
import com.example.domain.model.VideoAspectRatio
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import com.example.domain.model.VideoStyle
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Url
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

interface VideoBackendApi {
    @GET("health")
    suspend fun checkHealth(): Response<BackendHealthResponse>

    @GET("v1/providers/{provider}/capabilities")
    suspend fun getCapabilities(@Path("provider") provider: String): Response<BackendCapabilitiesResponse>

    @POST("v1/video/jobs")
    suspend fun createJob(@Body request: CreateVideoJobRequest): Response<CreateVideoJobResponse>

    @GET("v1/video/jobs/{jobId}")
    suspend fun getJobStatus(@Path("jobId") jobId: String): Response<VideoJobStatusResponse>

    @DELETE("v1/video/jobs/{jobId}")
    suspend fun cancelJob(@Path("jobId") jobId: String): Response<Unit>

    @Streaming
    @GET
    suspend fun downloadVideo(@Url fileUrl: String): Response<ResponseBody>
}

data class VideoGenerationJobInput(
    val providerType: VideoProviderType,
    val backendBaseUrl: String,
    val imageFile: File,
    val prompt: String,
    val negativePrompt: String,
    val durationSeconds: Int,
    val aspectRatio: VideoAspectRatio,
    val quality: VideoQuality,
    val style: VideoStyle,
    val cameraMovement: CameraMovement,
    val sceneIndex: Int,
    val totalScenes: Int,
    val continuityNotes: String
)

/**
 * Unified provider abstraction allowing AI video backends to be swapped without rebuilding the app.
 */
interface ImageToVideoProvider {
    suspend fun fetchCapabilities(
        providerType: VideoProviderType,
        backendBaseUrl: String
    ): Result<ProviderCapabilities>

    suspend fun testConnection(backendBaseUrl: String): Result<String>

    suspend fun generateClip(
        input: VideoGenerationJobInput,
        outputFile: File,
        onJobCreated: suspend (String) -> Unit,
        onProgress: suspend (progressPercent: Int, stageDetail: String) -> Unit
    ): Result<File>

    suspend fun cancelRemoteJob(backendBaseUrl: String, jobId: String)
}

class BackendNotConfiguredException : IOException("Backend proxy URL is not configured")
class NoInternetException : IOException("No internet connection available")

class BackendGatewayVideoProvider(
    private val context: Context
) : ImageToVideoProvider {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) throw BackendNotConfiguredException()
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            throw IllegalArgumentException("Secure HTTPS backend URL required (https://...)")
        }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    private fun buildApi(baseUrl: String): VideoBackendApi {
        val normalized = normalizeBaseUrl(baseUrl)
        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(VideoBackendApi::class.java)
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override suspend fun testConnection(backendBaseUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!isNetworkAvailable()) throw NoInternetException()
            val api = buildApi(backendBaseUrl)
            val response = api.checkHealth()
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code()}: ${response.message()}")
            }
            val body = response.body() ?: throw IOException("Empty health response")
            body.version?.let { "${body.status} (v$it)" } ?: body.status
        }
    }

    override suspend fun fetchCapabilities(
        providerType: VideoProviderType,
        backendBaseUrl: String
    ): Result<ProviderCapabilities> = withContext(Dispatchers.IO) {
        if (backendBaseUrl.isBlank()) {
            return@withContext Result.success(providerType.defaultCapabilities)
        }
        runCatching {
            if (!isNetworkAvailable()) return@runCatching providerType.defaultCapabilities
            val api = buildApi(backendBaseUrl)
            val response = api.getCapabilities(providerType.id)
            if (!response.isSuccessful) {
                providerType.defaultCapabilities
            } else {
                val dto = response.body() ?: return@runCatching providerType.defaultCapabilities
                ProviderCapabilities(
                    providerId = dto.provider,
                    maxSingleClipSeconds = dto.maxSingleClipSeconds.coerceAtLeast(5),
                    maxTotalSecondsWithStitching = 90,
                    supportsMultiSceneStitching = providerType.defaultCapabilities.supportsMultiSceneStitching,
                    supportedQualities = dto.supportedQualities.map { VideoQuality.fromLabel(it) }.toSet()
                        .ifEmpty { providerType.defaultCapabilities.supportedQualities },
                    supportedAspectRatios = dto.supportedAspectRatios.map { VideoAspectRatio.fromLabel(it) }.toSet()
                        .ifEmpty { providerType.defaultCapabilities.supportedAspectRatios }
                )
            }
        }
    }

    override suspend fun generateClip(
        input: VideoGenerationJobInput,
        outputFile: File,
        onJobCreated: suspend (String) -> Unit,
        onProgress: suspend (progressPercent: Int, stageDetail: String) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            if (!isNetworkAvailable()) throw NoInternetException()
            val api = buildApi(input.backendBaseUrl)
            if (!input.imageFile.exists()) {
                throw IOException("Source image file is missing")
            }

            val encodedImage = Base64.encodeToString(input.imageFile.readBytes(), Base64.NO_WRAP)
            val createResponse = api.createJob(
                CreateVideoJobRequest(
                    provider = input.providerType.id,
                    imageBase64 = encodedImage,
                    prompt = input.prompt,
                    negativePrompt = input.negativePrompt,
                    durationSeconds = input.durationSeconds,
                    aspectRatio = input.aspectRatio.label,
                    quality = input.quality.label,
                    style = input.style.id,
                    cameraMovement = input.cameraMovement.id,
                    sceneIndex = input.sceneIndex,
                    totalScenes = input.totalScenes,
                    continuityNotes = input.continuityNotes
                )
            )
            if (!createResponse.isSuccessful) {
                val errorText = createResponse.errorBody()?.string().orEmpty()
                throw IOException("Job submission failed (HTTP ${createResponse.code()}): $errorText")
            }
            val created = createResponse.body() ?: throw IOException("Server returned empty job payload")
            val jobId = created.jobId
            onJobCreated(jobId)

            val maxPollAttempts = 120 // Up to ~10 minutes at 5s interval
            var videoUrl: String? = null
            for (attempt in 1..maxPollAttempts) {
                coroutineContext.ensureActive()
                if (!isNetworkAvailable()) throw NoInternetException()

                val statusResponse = api.getJobStatus(jobId)
                if (!statusResponse.isSuccessful) {
                    throw IOException("Status check failed (HTTP ${statusResponse.code()})")
                }
                val statusBody = statusResponse.body() ?: throw IOException("Empty status response")
                val normalizedStatus = statusBody.status.lowercase()

                when (normalizedStatus) {
                    "completed", "succeeded" -> {
                        videoUrl = statusBody.videoUrl
                            ?: throw IOException("Server reported completion without a video_url")
                        onProgress(100, statusBody.status)
                        break
                    }
                    "failed", "error" -> {
                        throw IOException(statusBody.errorMessage ?: "Video generation failed on backend")
                    }
                    "cancelled", "canceled" -> {
                        throw IOException("Generation cancelled on server")
                    }
                    else -> {
                        val realProgress = (statusBody.progress ?: 0).coerceIn(0, 99)
                        onProgress(realProgress, statusBody.status)
                    }
                }
                delay(5_000L)
            }

            val downloadTarget = videoUrl ?: throw IOException("Video generation timed out waiting for server")
            val downloadResponse = api.downloadVideo(downloadTarget)
            if (!downloadResponse.isSuccessful) {
                throw IOException("Failed to download generated video (HTTP ${downloadResponse.code()})")
            }
            val body = downloadResponse.body() ?: throw IOException("Downloaded video body is empty")
            outputFile.parentFile?.mkdirs()
            body.byteStream().use { inputStream ->
                FileOutputStream(outputFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            if (!outputFile.exists() || outputFile.length() == 0L) {
                throw IOException("Saved video file is empty")
            }
            outputFile
        }
    }

    override suspend fun cancelRemoteJob(backendBaseUrl: String, jobId: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                val api = buildApi(backendBaseUrl)
                api.cancelJob(jobId)
            }
        }
    }
}
