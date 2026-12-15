package com.example.domain.model

enum class AppLanguage(val code: String, val displayName: String, val isRtl: Boolean) {
    AR("ar", "العربية", true),
    FR("fr", "Français", false),
    EN("en", "English", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

enum class VideoDurationOption(val seconds: Int) {
    S15(15),
    S30(30),
    S45(45),
    S60(60),
    S75(75),
    S90(90);

    companion object {
        val DEFAULT = S30
        fun fromSeconds(seconds: Int): VideoDurationOption =
            entries.firstOrNull { it.seconds == seconds } ?: DEFAULT
    }
}

enum class VideoAspectRatio(val label: String, val widthRatio: Int, val heightRatio: Int) {
    RATIO_9_16("9:16", 9, 16),
    RATIO_16_9("16:9", 16, 9),
    RATIO_1_1("1:1", 1, 1);

    companion object {
        fun fromLabel(label: String?): VideoAspectRatio =
            entries.firstOrNull { it.label == label } ?: RATIO_9_16
    }
}

enum class VideoQuality(val label: String, val heightPx: Int, val extraCredits: Int) {
    P480("480p", 480, 0),
    P720("720p", 720, 0),
    P1080("1080p", 1080, 5);

    companion object {
        fun fromLabel(label: String?): VideoQuality =
            entries.firstOrNull { it.label == label } ?: P720
    }
}

enum class VideoStyle(val id: String) {
    REALISTIC("realistic"),
    CINEMATIC("cinematic"),
    THREE_D("3d"),
    ANIME("anime"),
    CARTOON("cartoon"),
    COMMERCIAL("commercial"),
    FANTASY("fantasy"),
    DOCUMENTARY("documentary");

    companion object {
        fun fromId(id: String?): VideoStyle =
            entries.firstOrNull { it.id == id } ?: CINEMATIC
    }
}

enum class CameraMovement(val id: String) {
    ZOOM_IN("zoom_in"),
    ZOOM_OUT("zoom_out"),
    PAN_LEFT("pan_left"),
    PAN_RIGHT("pan_right"),
    CAMERA_TRACKING("camera_tracking"),
    CINEMATIC_MOVEMENT("cinematic_movement"),
    STATIC("static");

    companion object {
        fun fromId(id: String?): CameraMovement =
            entries.firstOrNull { it.id == id } ?: CINEMATIC_MOVEMENT
    }
}

data class ProviderCapabilities(
    val providerId: String,
    val maxSingleClipSeconds: Int,
    val maxTotalSecondsWithStitching: Int,
    val supportsMultiSceneStitching: Boolean,
    val supportedQualities: Set<VideoQuality>,
    val supportedAspectRatios: Set<VideoAspectRatio>
) {
    fun isDurationExecutable(durationSeconds: Int): Boolean {
        return if (supportsMultiSceneStitching) {
            durationSeconds <= maxTotalSecondsWithStitching
        } else {
            durationSeconds <= maxSingleClipSeconds
        }
    }

    fun sceneCountForDuration(durationSeconds: Int): Int {
        if (!isDurationExecutable(durationSeconds)) return 0
        if (durationSeconds <= maxSingleClipSeconds) return 1
        return (durationSeconds + maxSingleClipSeconds - 1) / maxSingleClipSeconds
    }
}

enum class VideoProviderType(
    val id: String,
    val defaultCapabilities: ProviderCapabilities
) {
    UNIFIED_CINEMA_GATEWAY(
        id = "unified_cinema",
        defaultCapabilities = ProviderCapabilities(
            providerId = "unified_cinema",
            maxSingleClipSeconds = 10,
            maxTotalSecondsWithStitching = 90,
            supportsMultiSceneStitching = true,
            supportedQualities = setOf(VideoQuality.P480, VideoQuality.P720, VideoQuality.P1080),
            supportedAspectRatios = setOf(
                VideoAspectRatio.RATIO_9_16,
                VideoAspectRatio.RATIO_16_9,
                VideoAspectRatio.RATIO_1_1
            )
        )
    ),
    VEO_CLOUD_PROXY(
        id = "veo_proxy",
        defaultCapabilities = ProviderCapabilities(
            providerId = "veo_proxy",
            maxSingleClipSeconds = 15,
            maxTotalSecondsWithStitching = 90,
            supportsMultiSceneStitching = true,
            supportedQualities = setOf(VideoQuality.P720, VideoQuality.P1080),
            supportedAspectRatios = setOf(
                VideoAspectRatio.RATIO_9_16,
                VideoAspectRatio.RATIO_16_9,
                VideoAspectRatio.RATIO_1_1
            )
        )
    ),
    FAST_DRAFT_SINGLE_CLIP(
        id = "fast_draft",
        defaultCapabilities = ProviderCapabilities(
            providerId = "fast_draft",
            maxSingleClipSeconds = 15,
            maxTotalSecondsWithStitching = 15,
            supportsMultiSceneStitching = false,
            supportedQualities = setOf(VideoQuality.P480, VideoQuality.P720),
            supportedAspectRatios = setOf(
                VideoAspectRatio.RATIO_9_16,
                VideoAspectRatio.RATIO_16_9,
                VideoAspectRatio.RATIO_1_1
            )
        )
    );

    companion object {
        fun fromId(id: String?): VideoProviderType =
            entries.firstOrNull { it.id == id } ?: UNIFIED_CINEMA_GATEWAY
    }
}

object CreditPricing {
    fun calculateCredits(durationSeconds: Int, quality: VideoQuality): Int {
        val base = when {
            durationSeconds <= 15 -> 10
            durationSeconds <= 30 -> 20
            durationSeconds <= 45 -> 30
            durationSeconds <= 60 -> 40
            durationSeconds <= 75 -> 50
            else -> 60
        }
        return base + quality.extraCredits
    }
}

data class ScenePromptSegment(
    val sceneIndex: Int,
    val durationSeconds: Int,
    val prompt: String,
    val continuityNotes: String
)
