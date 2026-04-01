package com.leadgen.hunter.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.leadgen.hunter.presentation.theme.DeepCharcoal

@Composable
fun ShimmerLeadCard() {
    val shimmerColors = listOf(
        DeepCharcoal.copy(alpha = 0.6f),
        DeepCharcoal.copy(alpha = 0.2f),
        DeepCharcoal.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition(label = "")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = ""
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim.value, y = translateAnim.value)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepCharcoal.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Spacer(modifier = Modifier.size(56.dp).background(brush, RoundedCornerShape(28.dp)))
            Spacer(modifier = Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(modifier = Modifier.fillMaxWidth(0.6f).height(20.dp).background(brush, RoundedCornerShape(4.dp)))
                Spacer(modifier = Modifier.fillMaxWidth(0.4f).height(14.dp).background(brush, RoundedCornerShape(4.dp)))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(3) {
                Spacer(modifier = Modifier.size(32.dp).background(brush, RoundedCornerShape(16.dp)))
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(80.dp).height(24.dp).background(brush, RoundedCornerShape(12.dp)))
        }
    }
}
