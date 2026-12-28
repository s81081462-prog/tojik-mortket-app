package com.tajikmarket.tojikmorket.core.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

@RunWith(RobolectricTestRunner::class)
class AndroidImageCompressorTest {
    @Test
    fun compressesLargeImageWithinBoundsAndCleansUpTempFile() =
        runTest {
            val context = RuntimeEnvironment.getApplication()
            val dispatcher = StandardTestDispatcher(testScheduler)
            val compressor = AndroidImageCompressor(context = context, defaultDispatcher = dispatcher)

            val sourceFile = File(context.cacheDir, "large_source.png")
            val largeBitmap = Bitmap.createBitmap(2400, 1800, Bitmap.Config.ARGB_8888)
            largeBitmap.eraseColor(Color.DKGRAY)
            sourceFile.outputStream().use { out ->
                largeBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            largeBitmap.recycle()

            val result = compressor.compressToTempJpeg(Uri.fromFile(sourceFile).toString())
            assertTrue(result.isSuccess)
            val outputFile = result.getOrThrow()
            try {
                assertTrue(outputFile.exists())
                assertTrue(outputFile.length() < 5_000_000L)
                val header = outputFile.readBytes().take(2)
                assertEquals(0xFF.toByte(), header[0])
                assertEquals(0xD8.toByte(), header[1])

                val decoded = BitmapFactory.decodeFile(outputFile.absolutePath)
                assertTrue(decoded.width <= 1080)
                decoded.recycle()
            } finally {
                compressor.cleanupTempFile(outputFile)
                assertFalse(outputFile.exists())
                sourceFile.delete()
            }
        }
}
