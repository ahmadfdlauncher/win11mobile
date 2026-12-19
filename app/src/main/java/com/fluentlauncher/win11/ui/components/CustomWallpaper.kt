package com.fluentlauncher.win11.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale

@Composable
fun CustomWallpaper(
    sharpBitmap: Bitmap?,
    isDarkGlass: Boolean,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(sharpBitmap) { sharpBitmap?.asImageBitmap() }

    Box(modifier = modifier.fillMaxSize()) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            if (isDarkGlass) {
                                listOf(Color(0xFF020818), Color(0xFF09306B), Color(0xFF030B1D))
                            } else {
                                listOf(Color(0xFFCDE4FF), Color(0xFF8CC5FF), Color(0xFFDCEBFF))
                            }
                        )
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (isDarkGlass) {
                            listOf(
                                Color.Black.copy(alpha = 0.22f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.30f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.22f)
                            )
                        }
                    )
                )
        )
    }
}
