package com.leadgen.hunter.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.leadgen.hunter.domain.model.LeadStatus
import com.leadgen.hunter.presentation.theme.*

@Composable
fun StatusBadge(status: LeadStatus) {
    val color = getStatusColor(status)
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun getStatusColor(status: LeadStatus): Color {
    return when (status) {
        LeadStatus.NEW -> StatusNew
        LeadStatus.CONTACTED -> StatusContacted
        LeadStatus.INTERESTED -> StatusInterested
        LeadStatus.NOT_INTERESTED -> StatusNotInterested
        LeadStatus.CLOSED -> StatusClosed
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = DeepCharcoal,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Text(text = label.uppercase(), color = MutedGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InstitutionLogo(url: String?, name: String, size: Dp, glowColor: Color = Gold) {
    Box(
        modifier = Modifier
            .size(size)
            .border(2.dp, glowColor.copy(alpha = 0.5f), CircleShape)
            .padding(3.dp)
            .background(glowColor.copy(alpha = 0.1f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = name.firstOrNull()?.toString() ?: "A",
                color = glowColor,
                fontWeight = FontWeight.Black,
                fontSize = (size.value / 2.5).sp
            )
        }
    }
}
