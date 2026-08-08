package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkCitrusBackground
import com.example.ui.theme.DarkCitrusCard
import com.example.ui.theme.DarkNotebookLine
import com.example.ui.theme.NotebookLineLight
import com.example.ui.theme.NotebookMarginLine
import com.example.ui.theme.SunnyYellow

@Composable
fun NotebookPaperCard(
    modifier: Modifier = Modifier,
    lineSpacing: Dp = 32.dp,
    marginLeft: Dp = 42.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDark = bgColor == DarkCitrusBackground || surfaceColor == DarkCitrusCard || bgColor.luminance() < 0.4f

    val lineColor = if (isDark) DarkNotebookLine else NotebookLineLight
    val marginColor = if (isDark) NotebookMarginLine.copy(alpha = 0.5f) else NotebookMarginLine

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val lineSpacingPx = lineSpacing.toPx()
            val marginLeftPx = marginLeft.toPx()

            // Draw horizontal ruled lines
            var y = lineSpacingPx * 1.5f
            while (y < height) {
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += lineSpacingPx
            }

            // Draw left red/orange margin line
            drawLine(
                color = marginColor,
                start = Offset(marginLeftPx, 0f),
                end = Offset(marginLeftPx, height),
                strokeWidth = 1.5.dp.toPx()
            )

            // Draw subtle spiral hole dots on the far left
            val holeX = 14.dp.toPx()
            var holeY = 24.dp.toPx()
            val holeRadius = 3.dp.toPx()
            val holeColor = if (isDark) Color(0xFF382E26) else SunnyYellow.copy(alpha = 0.4f)

            while (holeY < height - 10.dp.toPx()) {
                drawCircle(
                    color = holeColor,
                    radius = holeRadius,
                    center = Offset(holeX, holeY)
                )
                holeY += 36.dp.toPx()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = marginLeft + 12.dp, end = contentPadding, top = contentPadding, bottom = contentPadding)
        ) {
            content()
        }
    }
}

