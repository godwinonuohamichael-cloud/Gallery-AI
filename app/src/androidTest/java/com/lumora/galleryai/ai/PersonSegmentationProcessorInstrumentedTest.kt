package com.lumora.galleryai.ai

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import com.lumora.galleryai.data.ProcessingMemoryBudget
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class PersonSegmentationProcessorInstrumentedTest {
    @Test
    fun segmentationWorksForPortraitLandscapeSmallAndOversizedImages() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fixtureDirectory = context.getExternalFilesDir("segmentation-fixtures")
            ?: error("App-specific external files directory is unavailable")

        val fixtures = listOf(
            Fixture("synthetic-person-portrait.png", 384, 768, false),
            Fixture("synthetic-person-landscape.png", 768, 384, false),
            Fixture("synthetic-person-small-square.png", 256, 256, false),
            Fixture("synthetic-person-large.png", null, null, true)
        )

        fixtures.forEach { fixture ->
            val file = File(fixtureDirectory, fixture.fileName)
            require(file.isFile) {
                "Missing fixture ${file.absolutePath}; push the synthetic fixture before running connected tests"
            }

            val result = PersonSegmentationProcessor.isolatePerson(
                context,
                Uri.fromFile(file)
            )

            try {
                assertTrue("Bitmap must not be recycled for ${fixture.fileName}", !result.bitmap.isRecycled)
                assertEquals(result.width, result.bitmap.width)
                assertEquals(result.height, result.bitmap.height)

                if (fixture.expectedWidth != null) {
                    assertEquals(fixture.expectedWidth, result.width)
                }
                if (fixture.expectedHeight != null) {
                    assertEquals(fixture.expectedHeight, result.height)
                }
                if (fixture.mustBeBounded) {
                    assertTrue(
                        "Decoded result must stay under the 900,000-pixel limit, got ${result.width}×${result.height}",
                        result.width.toLong() * result.height.toLong() <= 900_000L
                    )
                    assertTrue("Large source should have been downscaled", result.width < 1600 || result.height < 1200)
                }

                val pixels = IntArray(result.width * result.height)
                result.bitmap.getPixels(pixels, 0, result.width, 0, 0, result.width, result.height)
                val transparent = pixels.count { (it ushr 24) == 0 }
                val partiallyTransparent = pixels.count { ((it ushr 24) and 0xFF) in 1..254 }
                val opaque = pixels.count { ((it ushr 24) and 0xFF) == 255 }

                assertTrue("Expected transparent background pixels for ${fixture.fileName}", transparent > 0)
                assertTrue("Expected opaque person pixels for ${fixture.fileName}", opaque > 0)
                assertTrue("Expected softened edge pixels for ${fixture.fileName}", partiallyTransparent > 0)
                assertTrue(
                    "Expected non-empty foreground coverage for ${fixture.fileName}",
                    result.subjectCoveragePercent in 1..99
                )

                android.util.Log.i(
                    "LUMORA_SEGMENTATION_TEST",
                    "${fixture.fileName}: ${result.width}×${result.height}, " +
                        "${result.elapsedMillis} ms, ${result.subjectCoveragePercent}% subject, " +
                        "alpha transparent/partial/opaque=$transparent/$partiallyTransparent/$opaque"
                )
            } finally {
                result.bitmap.recycle()
            }
        }
    }

    @Test
    fun lowMemoryModeReducesLargeSyntheticDecodeComparedWithStandardMode() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val fixture = File(context.cacheDir, "lumora-low-memory-synthetic.png")
            val source = Bitmap.createBitmap(1600, 1200, Bitmap.Config.ARGB_8888)
            try {
                Canvas(source).apply {
                    drawColor(Color.rgb(80, 150, 210))
                    val subjectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(35, 38, 46)
                    }
                    drawOval(RectF(680f, 180f, 920f, 420f), subjectPaint)
                    drawRoundRect(RectF(560f, 390f, 1040f, 850f), 70f, 70f, subjectPaint)
                    drawRoundRect(RectF(600f, 780f, 735f, 1130f), 48f, 48f, subjectPaint)
                    drawRoundRect(RectF(865f, 780f, 1000f, 1130f), 48f, 48f, subjectPaint)
                }
                fixture.outputStream().use { output ->
                    check(source.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                        "Could not write synthetic low-memory fixture"
                    }
                }

                val sourceUri = Uri.fromFile(fixture)
                val standard = PersonSegmentationProcessor.isolatePerson(
                    context,
                    sourceUri,
                    ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS
                )
                val standardWidth = standard.width
                val standardHeight = standard.height
                val standardPixels = standardWidth.toLong() * standardHeight.toLong()
                val standardElapsed = standard.elapsedMillis
                standard.bitmap.recycle()

                val lowMemory = PersonSegmentationProcessor.isolatePerson(
                    context,
                    sourceUri,
                    ProcessingMemoryBudget.LOW_MEMORY_MAX_INPUT_PIXELS
                )
                try {
                    val lowPixels = lowMemory.width.toLong() * lowMemory.height.toLong()
                    assertTrue("Standard decode must respect its 900,000-pixel limit",
                        standardPixels <= ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS)
                    assertTrue("Low-memory decode must stay at or below 450,000 pixels",
                        lowPixels <= ProcessingMemoryBudget.LOW_MEMORY_MAX_INPUT_PIXELS)
                    assertTrue("Low-memory profile must decode fewer pixels than Standard",
                        lowPixels < standardPixels)
                    assertTrue("Synthetic large source should be downscaled", lowMemory.width < 1600)
                    android.util.Log.i(
                        "LUMORA_LOW_MEMORY_TEST",
                        "1600x1200: Standard " + standardWidth + "x" + standardHeight +
                            " (" + standardPixels + " px, " + standardElapsed + " ms); Low-memory " +
                            lowMemory.width + "x" + lowMemory.height + " (" + lowPixels +
                            " px, " + lowMemory.elapsedMillis + " ms)"
                    )
                } finally {
                    lowMemory.bitmap.recycle()
                }
            } finally {
                source.recycle()
                fixture.delete()
            }
        }
    }

    private data class Fixture(
        val fileName: String,
        val expectedWidth: Int?,
        val expectedHeight: Int?,
        val mustBeBounded: Boolean
    )
}