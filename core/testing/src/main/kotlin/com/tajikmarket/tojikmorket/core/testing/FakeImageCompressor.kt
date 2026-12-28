package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.media.ImageCompressor
import java.io.File

class FakeImageCompressor(
    private val tempFileFactory: () -> File = { File.createTempFile("fake_parcel_", ".jpg") },
) : ImageCompressor {
    var shouldFail: Boolean = false
    val cleanedFiles = mutableListOf<File>()

    override suspend fun compressToTempJpeg(uriString: String): Result<File> =
        if (shouldFail) {
            Result.failure(IllegalStateException("Compression failed"))
        } else {
            Result.success(tempFileFactory())
        }

    override fun createCameraTempFile(): File = tempFileFactory()

    override fun cleanupTempFile(file: File?) {
        if (file != null) {
            cleanedFiles += file
            if (file.exists()) {
                file.delete()
            }
        }
    }
}
