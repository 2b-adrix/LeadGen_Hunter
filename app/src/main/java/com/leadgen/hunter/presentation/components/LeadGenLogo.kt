package com.leadgen.hunter.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.leadgen.hunter.presentation.theme.Gold
import com.leadgen.hunter.presentation.theme.ObsidianBlack

@Composable
fun LeadGenLogo(
    size: Dp = 100.dp,
    modifier: Modifier = Modifier
) {
    val goldGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFBF5B7), // Light Gold shine
            Gold,              // Base Gold
            Color(0xFF8A6E2F)  // Dark Gold shadow
        ),
        start = Offset.Zero,
        end = Offset.Infinite
    )

    Box(
        modifier = modifier
            .size(size)
            .padding(size * 0.1f)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.toPx()
            val height = size.toPx()
            val center = Offset(width / 2, height / 2)

            // 1. Draw the Hexagon Shield Outline
            val path = Path().apply {
                val radius = (width / 2) * 0.9f
                for (i in 0..5) {
                    val angle = Math.toRadians(60.0 * i - 30.0)
                    val x = center.x + radius * Math.cos(angle).toFloat()
                    val y = center.y + radius * Math.sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            
            drawPath(
                path = path,
                brush = goldGradient,
                style = Stroke(width = width * 0.05f, cap = StrokeCap.Round)
            )

            // 2. Draw the Stylized "Target/Hunter" Crosshair
            // Horizontal line
            drawLine(
                brush = goldGradient,
                start = Offset(width * 0.3f, height * 0.5f),
                end = Offset(width * 0.7f, height * 0.5f),
                strokeWidth = width * 0.04f,
                cap = StrokeCap.Round
            )
            
            // Vertical line (lightning style)
            val boltPath = Path().apply {
                moveTo(width * 0.5f, height * 0.25f)
                lineTo(width * 0.45f, height * 0.5f)
                lineTo(width * 0.55f, height * 0.5f)
                lineTo(width * 0.5f, height * 0.75f)
            }
            drawPath(
                path = boltPath,
                brush = goldGradient,
                style = Stroke(width = width * 0.04f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 3. Central "Elite" Dot
            drawCircle(
                brush = goldGradient,
                radius = width * 0.06f,
                center = center
            )
        }
    }
}
