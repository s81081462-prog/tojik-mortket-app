package com.tajikmarket.tojikmorket.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import com.tajikmarket.tojikmorket.core.common.network.Dispatcher
import com.tajikmarket.tojikmorket.core.common.network.TojikDispatchers
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val MAX_IMAGE_WIDTH_PX = 1080
private const val INITIAL_JPEG_QUALITY = 75
private const val MIN_JPEG_QUALITY = 35
private const val QUALITY_STEP = 10
private const val TARGET_MAX_BYTES = 1_000_000
private const val STRICT_MAX_BYTES = 5_000_000
private const val ROTATE_90_DEGREES = 90f
private const val ROTATE_180_DEGREES = 180f
private const val ROTATE_270_DEGREES = 270f
private const val CAMERA_DIR = "camera"
private const val UPLOADS_DIR = "uploads"

@Singleton
internal class AndroidImageCompressor
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        @Dispatcher(TojikDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
    ) : ImageCompressor {
        override suspend fun compressToTempJpeg(uriString: String): Result<File> =
            withContext(defaultDispatcher) {
                runCatching {
                    val uri = uriString.toUri()
                    val orientedBitmap = decodeAndOrientBitmap(uri)
                    val scaledBitmap = scaleDownIfNeeded(orientedBitmap)
                    if (scaledBitmap !== orientedBitmap) {
                        orientedBitmap.recycle()
                    }
                    val jpegBytes = compressToJpegBytes(scaledBitmap)
                    scaledBitmap.recycle()
                    check(jpegBytes.size <= STRICT_MAX_BYTES) {
                        "Compressed image exceeds 5 MB limit (${jpegBytes.size} bytes)."
                    }
                    val uploadsDir = File(context.cacheDir, UPLOADS_DIR).apply { mkdirs() }
                    val outputFile = File(uploadsDir, "parcel_${UUID.randomUUID()}.jpg")
                    outputFile.writeBytes(jpegBytes)
                    outputFile
                }
            }

        override fun createCameraTempFile(): File {
            val cameraDir = File(context.cacheDir, CAMERA_DIR).apply { mkdirs() }
            return File(cameraDir, "capture_${UUID.randomUUID()}.jpg")
        }

        override fun cleanupTempFile(file: File?) {
            if (file != null && file.exists()) {
                file.delete()
            }
        }

        private fun decodeAndOrientBitmap(uri: android.net.Uri): Bitmap {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight)
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap =
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
                } ?: error("Unable to decode image from URI.")

            val rotationMatrix = readExifMatrix(uri)
            val result =
                if (rotationMatrix.isIdentity) {
                    rawBitmap
                } else {
                    val rotated =
                        Bitmap.createBitmap(
                            rawBitmap,
                            0,
                            0,
                            rawBitmap.width,
                            rawBitmap.height,
                            rotationMatrix,
                            true,
                        )
                    if (rotated !== rawBitmap) {
                        rawBitmap.recycle()
                    }
                    rotated
                }
            return result
        }

        private fun readExifMatrix(uri: android.net.Uri): Matrix {
            val orientation =
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        ExifInterface(stream).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL,
                        )
                    }
                }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

            return Matrix().apply {
                when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> {
                        postRotate(ROTATE_90_DEGREES)
                    }

                    ExifInterface.ORIENTATION_ROTATE_180 -> {
                        postRotate(ROTATE_180_DEGREES)
                    }

                    ExifInterface.ORIENTATION_ROTATE_270 -> {
                        postRotate(ROTATE_270_DEGREES)
                    }

                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
                        postScale(-1f, 1f)
                    }

                    ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                        postScale(1f, -1f)
                    }

                    ExifInterface.ORIENTATION_TRANSPOSE -> {
                        postRotate(ROTATE_90_DEGREES)
                        postScale(-1f, 1f)
                    }

                    ExifInterface.ORIENTATION_TRANSVERSE -> {
                        postRotate(ROTATE_270_DEGREES)
                        postScale(-1f, 1f)
                    }

                    else -> {
                        Unit
                    }
                }
            }
        }

        private fun calculateInSampleSize(
            width: Int,
            height: Int,
        ): Int {
            var sampleSize = 1
            if (width > MAX_IMAGE_WIDTH_PX || height > MAX_IMAGE_WIDTH_PX) {
                val halfWidth = width / 2
                val halfHeight = height / 2
                while (halfWidth / sampleSize >= MAX_IMAGE_WIDTH_PX && halfHeight / sampleSize >= MAX_IMAGE_WIDTH_PX) {
                    sampleSize *= 2
                }
                if (width / sampleSize > MAX_IMAGE_WIDTH_PX * 2) {
                    sampleSize *= 2
                }
            }
            return sampleSize.coerceAtLeast(1)
        }

        private fun scaleDownIfNeeded(bitmap: Bitmap): Bitmap {
            if (bitmap.width <= MAX_IMAGE_WIDTH_PX) {
                return bitmap
            }
            val scale = MAX_IMAGE_WIDTH_PX.toFloat() / bitmap.width.toFloat()
            val targetHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
            return Bitmap.createScaledBitmap(bitmap, MAX_IMAGE_WIDTH_PX, targetHeight, true)
        }

        private fun compressToJpegBytes(bitmap: Bitmap): ByteArray {
            var quality = INITIAL_JPEG_QUALITY
            val stream = ByteArrayOutputStream()
            do {
                stream.reset()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                quality -= QUALITY_STEP
            } while (stream.size() > TARGET_MAX_BYTES && quality >= MIN_JPEG_QUALITY)
            return stream.toByteArray()
        }
    }
