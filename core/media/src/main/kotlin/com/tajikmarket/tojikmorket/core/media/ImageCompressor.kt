package com.tajikmarket.tojikmorket.core.media

import java.io.File

interface ImageCompressor {
    suspend fun compressToTempJpeg(uriString: String): Result<File>

    fun createCameraTempFile(): File

    fun cleanupTempFile(file: File?)
}
