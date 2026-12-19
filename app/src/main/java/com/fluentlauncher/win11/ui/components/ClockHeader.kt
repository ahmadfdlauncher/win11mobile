package com.fluentlauncher.win11.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ClockHeader(
    dateHeaderText: String,
    isDarkGlass: Boolean,
    modifier: Modifier = Modifier
) {
    val textColor = if (isDarkGlass) Color.White else Color(0xFF101828)
    val timeText = dateHeaderText.substringBefore(" • ").ifEmpty { dateHeaderText }

    val softShadow = Shadow(
        color = Color.Black.copy(alpha = if (isDarkGlass) 0.45f else 0.14f),
        offset = Offset(0f, 2f),
        blurRadius = 10f
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 54.sp,
                fontWeight = FontWeight.ExtraLight,
                letterSpacing = (-1.5).sp,
                shadow = softShadow
            ),
            color = textColor
        )
        Text(
            text = dateHeaderText,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                shadow = softShadow
            ),
            color = textColor.copy(alpha = if (isDarkGlass) 0.88f else 0.80f),
            maxLines = 1
        )
    }
}
