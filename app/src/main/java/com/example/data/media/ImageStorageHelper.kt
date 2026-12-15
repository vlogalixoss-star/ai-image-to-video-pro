
package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

data class SavedImageResult(
    val localPath: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

object ImageStorageHelper {

    private const val TAG = "ImageStorageHelper"
    private const val MAX_DIMENSION_PX = 1600

    private fun openImageStream(
        context: Context,
        uri: Uri
    ): InputStream? {
        val resolver = context.contentResolver

        val direct = runCatching {
            resolver.openInputStream(uri)
        }.getOrNull()

        if (direct != null) return direct

        return runCatching {
            resolver.openAssetFileDescriptor(uri, "r")
                ?.createInputStream()
        }.getOrNull()
    }

    suspend fun copyAndOptimizeImage(
        context: Context,
        uri: Uri
    ): Result<SavedImageResult> = withContext(Dispatchers.IO) {

        runCatching {
            val mimeType = context.contentResolver.getType(uri)

            if (mimeType != null && !mimeType.startsWith("image/")) {
                throw IllegalArgumentException("Selected file is not an image")
            }

            // Read image dimensions first.
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            openImageStream(context, uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            } ?: throw IllegalStateException(
                "Cannot access this image. Please choose another image."
            )

            val rawW = boundsOptions.outWidth
            val rawH = boundsOptions.outHeight

            if (rawW <= 0 || rawH <= 0) {
                throw IllegalStateException(
                    "Unsupported or invalid image format"
                )
            }

            // Reduce memory usage for large images.
            var sample = 1

            while (
                rawW / sample > MAX_DIMENSION_PX * 2 ||
                rawH / sample > MAX_DIMENSION_PX * 2
            ) {
                sample *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val decoded = openImageStream(context, uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: throw IllegalStateException("Failed to decode image")

            var workingBitmap: Bitmap? = decoded

            try {
                // Read EXIF orientation safely.
                val rotation = runCatching {
                    openImageStream(context, uri)?.use { stream ->
                        val exif = ExifInterface(stream)

                        when (
                            exif.getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL
                            )
                        ) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                            else -> 0f
                        }
                    } ?: 0f
                }.getOrDefault(0f)

                // Apply image rotation.
                if (rotation != 0f) {
                    val matrix = Matrix().apply {
                        postRotate(rotation)
                    }

                    val rotated = Bitmap.createBitmap(
                        workingBitmap!!,
                        0,
                        0,
                        workingBitmap!!.width,
                        workingBitmap!!.height,
                        matrix,
                        true
                    )

                    if (rotated !== workingBitmap) {
                        workingBitmap!!.recycle()
                    }

                    workingBitmap = rotated
                }

                // Resize to maximum 1600 pixels.
                val current = workingBitmap!!
                val maxSide = maxOf(current.width, current.height)

                if (maxSide > MAX_DIMENSION_PX) {
                    val scale = MAX_DIMENSION_PX.toFloat() / maxSide

                    val targetW = (current.width * scale)
                        .toInt().coerceAtLeast(1)

                    val targetH = (current.height * scale)
                        .toInt().coerceAtLeast(1)

                    val scaled = Bitmap.createScaledBitmap(
                        current,
                        targetW,
                        targetH,
                        true
                    )

                    if (scaled !== current) {
                        current.recycle()
                    }

                    workingBitmap = scaled
                }

                val finalBitmap = workingBitmap!!

                val imagesDir = File(
                    context.filesDir,
                    "images"
                ).apply {
                    if (!exists() && !mkdirs()) {
                        throw IllegalStateException(
                            "Cannot create image storage directory"
                        )
                    }
                }

                val targetFile = File(
                    imagesDir,
                    "src_${UUID.randomUUID()}.jpg"
                )

                FileOutputStream(targetFile).use { output ->
                    val saved = finalBitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        90,
                        output
                    )

                    if (!saved) {
                        throw IllegalStateException(
                            "Failed to save optimized image"
                        )
                    }
                }

                SavedImageResult(
                    localPath = targetFile.absolutePath,
                    width = finalBitmap.width,
                    height = finalBitmap.height,
                    sizeBytes = targetFile.length()
                )

            } finally {
                workingBitmap?.takeIf { !it.isRecycled }?.recycle()
            }
        }.onFailure {
            Log.e(TAG, "Image processing failed: $uri", it)
        }
    }

    suspend fun loadScaledBitmap(
        path: String,
        maxSizePx: Int = 1024
    ): Bitmap? = withContext(Dispatchers.IO) {

        val file = File(path)

        if (!file.exists()) return@withContext null

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(path, options)

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return@withContext null
        }

        var sample = 1

        while (
            options.outWidth / sample > maxSizePx ||
            options.outHeight / sample > maxSizePx
        ) {
            sample *= 2
        }

        BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        )
    }
}
