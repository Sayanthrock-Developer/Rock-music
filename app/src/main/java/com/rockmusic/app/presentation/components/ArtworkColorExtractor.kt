package com.rockmusic.app.presentation.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AdaptiveColorPalette(
    val ambientTint: Color,
    val glassHighlight: Color,
    val visualizerAtmosphere: Color
) {
    companion object {
        val Default = AdaptiveColorPalette(
            ambientTint = Color(0xFFFF3347).copy(alpha = 0.15f), // Rock Red tint
            glassHighlight = Color.White.copy(alpha = 0.25f),
            visualizerAtmosphere = Color(0xFFFF3347)
        )
    }
}

object ArtworkColorExtractor {
    /**
     * ⚡ Bolt: Fast pixel palette analysis. Downsamples image to 24x24 to calculate
     * dominant vibrance instantly, remaining 100% garbage-collector friendly.
     */
    suspend fun extract(context: Context, uriString: String?): AdaptiveColorPalette = withContext(Dispatchers.Default) {
        if (uriString.isNullOrBlank()) return@withContext AdaptiveColorPalette.Default

        val bitmap = runCatching {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(uriString)
                .build()
            val result = loader.execute(request)
            if (result is SuccessResult) {
                val orig = result.image.toBitmap()
                // Ensure the bitmap is software-backed (ARGB_8888) so we can safely read its pixels
                orig.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                null
            }
        }.getOrNull() ?: return@withContext fallbackPaletteFromUri(uriString)

        val palette = extractDominantColors(bitmap)
        return@withContext palette
    }

    private fun extractDominantColors(bitmap: Bitmap): AdaptiveColorPalette {
        // Resize down to 24x24 for extreme speed & zero lag
        val resized = Bitmap.createScaledBitmap(bitmap, 24, 24, false)
        val width = resized.width
        val height = resized.height
        val pixels = IntArray(width * height)
        resized.getPixels(pixels, 0, width, 0, 0, width, height)

        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0

        // Analyze pixels to extract dominant average
        for (pixel in pixels) {
            val r = AndroidColor.red(pixel)
            val g = AndroidColor.green(pixel)
            val b = AndroidColor.blue(pixel)

            // Exclude extremely dark/white background pixels to get true music color
            val luma = 0.299f * r + 0.587f * g + 0.114f * b
            if (luma in 15f..240f) {
                rSum += r
                gSum += g
                bSum += b
                count++
            }
        }

        if (count == 0) {
            return AdaptiveColorPalette.Default
        }

        val avgR = (rSum / count).toInt()
        val avgG = (gSum / count).toInt()
        val avgB = (bSum / count).toInt()

        val dominantColor = Color(avgR, avgG, avgB)

        // Generate dynamic lighting, sheen highlight and atmosphere colors
        return AdaptiveColorPalette(
            ambientTint = dominantColor.copy(alpha = 0.16f),
            glassHighlight = dominantColor.copy(alpha = 0.35f),
            visualizerAtmosphere = dominantColor
        )
    }

    private fun fallbackPaletteFromUri(uriString: String?): AdaptiveColorPalette {
        // Deterministic beautiful vibrant seed colors based on artwork URI string
        val code = uriString.orEmpty().hashCode()
        val hue = (kotlin.math.abs(code) % 360).toFloat()
        val dominantColor = Color.hsl(hue, 0.75f, 0.55f)

        return AdaptiveColorPalette(
            ambientTint = dominantColor.copy(alpha = 0.16f),
            glassHighlight = dominantColor.copy(alpha = 0.35f),
            visualizerAtmosphere = dominantColor
        )
    }
}

@Composable
fun rememberAdaptivePalette(artworkUri: String?): AdaptiveColorPalette {
    val context = LocalContext.current
    var palette by remember { mutableStateOf(AdaptiveColorPalette.Default) }

    LaunchedEffect(artworkUri) {
        palette = ArtworkColorExtractor.extract(context, artworkUri)
    }

    return palette
}
