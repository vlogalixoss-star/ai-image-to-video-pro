package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class SavedImageResult(
    val localPath: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

object ImageStorageHelper {

    private const val MAX_DIMENSION_PX = 1600

    suspend fun copyAndOptimizeImage(context: Context, uri: Uri): Result<SavedImageResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver

                // 1. Measure bounds without allocating pixel memory
                val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOptions)
                } ?: throw IllegalStateException("Cannot open selected image")

                val rawW = boundsOptions.outWidth
                val rawH = boundsOptions.outHeight
                if (rawW <= 0 || rawH <= 0) {
                    throw IllegalStateException("Invalid image dimensions")
                }

                // 2. Compute power-of-2 inSampleSize to avoid OOM on large camera photos
                var inSampleSize = 1
                while ((rawW / inSampleSize) > MAX_DIMENSION_PX * 2 || (rawH / inSampleSize) > MAX_DIMENSION_PX * 2) {
                    inSampleSize *= 2
                }

                val decodeOptions = BitmapFactory.Options().apply {
                    this.inSampleSize = inSampleSize
                    this.inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val decoded = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
                } ?: throw IllegalStateException("Failed to decode image")

                // 3. Respect EXIF orientation
                val rotationDegrees = resolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f

                val oriented = if (rotationDegrees != 0f) {
                    val matrix = Matrix().apply { postRotate(rotationDegrees) }
                    val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                    if (rotated != decoded) decoded.recycle()
                    rotated
                } else {
                    decoded
                }

                // 4. Downscale smoothly to <= MAX_DIMENSION_PX
                val maxSide = maxOf(oriented.width, oriented.height)
                val finalBitmap = if (maxSide > MAX_DIMENSION_PX) {
                    val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
                    val targetW = (oriented.width * scale).toInt().coerceAtLeast(1)
                    val targetH = (oriented.height * scale).toInt().coerceAtLeast(1)
                    val scaled = Bitmap.createScaledBitmap(oriented, targetW, targetH, true)
                    if (scaled != oriented) oriented.recycle()
                    scaled
                } else {
                    oriented
                }

                val imagesDir = File(context.filesDir, "images").apply { mkdirs() }
                val targetFile = File(imagesDir, "src_${UUID.randomUUID()}.jpg")
                FileOutputStream(targetFile).use { out ->
                    finalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                val finalW = finalBitmap.width
                val finalH = finalBitmap.height
                finalBitmap.recycle()

                SavedImageResult(
                    localPath = targetFile.absolutePath,
                    width = finalW,
                    height = finalH,
                    sizeBytes = targetFile.length()
                )
            }
        }

    suspend fun loadScaledBitmap(path: String, maxSizePx: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            val file = File(path)
            if (!file.exists()) return@withContext null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            var sample = 1
            while ((opts.outWidth / sample) > maxSizePx || (opts.outHeight / sample) > maxSizePx) {
                sample *= 2
            }
            BitmapFactory.decodeFile(
                path,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
        }
}
