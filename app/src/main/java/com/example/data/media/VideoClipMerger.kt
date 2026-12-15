package com.example.data.media

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume

/**
 * Abstraction for merging multi-scene generated clips into a single seamless video.
 * Backed by Jetpack Media3 Transformer (and cleanly swappable with an FFmpeg runner).
 */
interface VideoClipMerger {
    suspend fun mergeClips(
        clipFiles: List<File>,
        outputFile: File,
        onProgress: (Int) -> Unit
    ): Result<File>
}

class Media3VideoClipMerger(private val context: Context) : VideoClipMerger {

    @OptIn(UnstableApi::class)
    override suspend fun mergeClips(
        clipFiles: List<File>,
        outputFile: File,
        onProgress: (Int) -> Unit
    ): Result<File> {
        if (clipFiles.isEmpty()) {
            return Result.failure(IllegalArgumentException("No clips provided to merge"))
        }
        if (clipFiles.size == 1) {
            return runCatching {
                outputFile.parentFile?.mkdirs()
                clipFiles.first().copyTo(outputFile, overwrite = true)
                onProgress(100)
                outputFile
            }
        }

        outputFile.parentFile?.mkdirs()
        if (outputFile.exists()) outputFile.delete()

        return suspendCancellableCoroutine { continuation ->
            val mainHandler = Handler(Looper.getMainLooper())
            mainHandler.post {
                val editedItems = clipFiles.map { file ->
                    EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(file))).build()
                }
                val sequence = EditedMediaItemSequence(editedItems)
                val composition = Composition.Builder(listOf(sequence)).build()

                val progressHolder = ProgressHolder()
                var transformerRef: Transformer? = null
                val pollRunnable = object : Runnable {
                    override fun run() {
                        val t = transformerRef ?: return
                        val state = t.getProgress(progressHolder)
                        if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                            onProgress(progressHolder.progress.coerceIn(0, 99))
                        }
                        if (continuation.isActive) {
                            mainHandler.postDelayed(this, 350L)
                        }
                    }
                }

                val transformer = Transformer.Builder(context)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                            mainHandler.removeCallbacks(pollRunnable)
                            onProgress(100)
                            if (continuation.isActive) {
                                continuation.resume(Result.success(outputFile))
                            }
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            mainHandler.removeCallbacks(pollRunnable)
                            if (continuation.isActive) {
                                continuation.resume(Result.failure(exportException))
                            }
                        }
                    })
                    .build()

                transformerRef = transformer
                continuation.invokeOnCancellation {
                    mainHandler.post {
                        mainHandler.removeCallbacks(pollRunnable)
                        transformer.cancel()
                    }
                }

                try {
                    transformer.start(composition, outputFile.absolutePath)
                    mainHandler.post(pollRunnable)
                } catch (e: Exception) {
                    mainHandler.removeCallbacks(pollRunnable)
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(e))
                    }
                }
            }
        }
    }
}
