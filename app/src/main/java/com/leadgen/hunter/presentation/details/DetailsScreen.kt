package com.leadgen.hunter.presentation.details

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.leadgen.hunter.data.util.PitchGenerator
import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.model.LeadStatus
import com.leadgen.hunter.presentation.components.*
import com.leadgen.hunter.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val lead by viewModel.lead.collectAsState()
    val isEnriching by viewModel.isEnriching.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val apiKey = "YOUR_GOOGLE_PLACES_API_KEY"

    var notesText by remember { mutableStateOf("") }
    var showPitchPreview by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    LaunchedEffect(lead) {
        lead?.notes?.let { notesText = it }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        viewModel.updateFollowUpDate(it)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        Toast.makeText(context, "Follow-up scheduled", Toast.LENGTH_SHORT).show()
                    }
                    showDatePicker = false
                }) { Text("SCHEDULE", color = Gold) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(8.dp).background(DeepCharcoal.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Gold)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        lead?.let {
                            val shareText = "Elite Intel: ${it.name}\nScore: ${it.priorityScore}\nStrategy: ${it.intelligenceReport}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Elite Intel"))
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Gold)
                    }
                    TextButton(onClick = { 
                        viewModel.updateNotes(notesText)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        Toast.makeText(context, "Intel Persisted", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("SAVE INTEL", color = Gold, fontWeight = FontWeight.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = ObsidianBlack
    ) { padding ->
        lead?.let { item ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp)
            ) {
                // Elite Header with Map
                Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    val staticMapUrl = if (item.latitude != null && item.longitude != null) {
                        "https://maps.googleapis.com/maps/api/staticmap?center=${item.latitude},${item.longitude}&zoom=15&size=600x400&markers=color:gold%7C${item.latitude},${item.longitude}&key=$apiKey&style=feature:all|element:all|saturation:-100|invert_lightness:true"
                    } else null

                    if (staticMapUrl != null) {
                        AsyncImage(model = staticMapUrl, contentDescription = "Mini Map", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(DeepCharcoal), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Map, contentDescription = null, tint = Gold.copy(alpha = 0.1f), modifier = Modifier.size(100.dp))
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.7f), ObsidianBlack))))

                    if (item.website != null) {
                        Box(modifier = Modifier.align(Alignment.TopEnd).padding(24.dp)) {
                            IconButton(
                                onClick = { 
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.enrichLead() 
                                },
                                enabled = !isEnriching,
                                modifier = Modifier.background(DeepCharcoal.copy(alpha = 0.8f), CircleShape).border(1.dp, Gold.copy(alpha = 0.3f), CircleShape)
                            ) {
                                if (isEnriching) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Gold, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.AutoMode, contentDescription = "Enrich", tint = Gold)
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.align(Alignment.BottomStart).padding(24.dp).clip(RoundedCornerShape(24.dp))
                            .background(DeepCharcoal.copy(alpha = 0.8f)).border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InstitutionLogo(url = item.iconUrl, name = item.name, size = 64.dp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = item.name, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(status = item.status)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = item.category, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    EliteSuccessMeter(score = item.priorityScore)

                    // Intelligence Report
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = "AI SALES INTELLIGENCE", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Gold.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Gold.copy(alpha = 0.2f))
                        ) {
                            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = item.intelligenceReport,
                                    color = Color.White.copy(alpha = 0.9f),
                                    lineHeight = 24.sp,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    // Lifecycle Timeline (Elite Feature)
                    InfoSectionElite(title = "Lead Lifecycle Timeline") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.05f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (item.history.isEmpty()) {
                                    Text("Initial tracking started today.", color = MutedGray, fontSize = 12.sp)
                                } else {
                                    item.history.asReversed().take(5).forEach { entry ->
                                        Row(verticalAlignment = Alignment.Top) {
                                            Box(modifier = Modifier.size(8.dp).padding(top = 4.dp).clip(CircleShape).background(Gold))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(text = entry, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, lineHeight = 18.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Strategic Pitch Actions
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showPitchPreview = !showPitchPreview 
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepCharcoal),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Gold.copy(alpha = 0.3f))
                        ) {
                            Text(if (showPitchPreview) "HIDE PITCH" else "GENERATE PITCH", color = Gold, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showDatePicker = true 
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Gold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("SCHEDULE", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                        }
                    }

                    AnimatedVisibility(visible = showPitchPreview) {
                        val pitch = PitchGenerator.generatePitch(item)
                        Card(colors = CardDefaults.cardColors(containerColor = ObsidianBlack), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Gold.copy(alpha = 0.1f))) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = pitch, color = MutedGray, fontSize = 12.sp, lineHeight = 18.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { 
                                        copyToClipboard(context, pitch, "Proposal Copied")
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        showPitchPreview = false
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                                ) {
                                    Text("COPY PROPOSAL", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    InfoSectionElite(title = "Data Integrity") {
                        Card(colors = CardDefaults.cardColors(containerColor = DeepCharcoal), shape = RoundedCornerShape(16.dp), border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.05f))) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                DataCheckItem(label = "Official Web Presence", checked = !item.website.isNullOrBlank())
                                DataCheckItem(label = "Verified Email Logic", checked = !item.email.isNullOrBlank())
                                DataCheckItem(label = "Direct Voice Line", checked = !item.phone.isNullOrBlank())
                                DataCheckItem(label = "Social Footprint Extraction", checked = item.socialLinks.isNotEmpty())
                            }
                        }
                    }

                    InfoSectionElite(title = "Campaign Pipeline") {
                        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LeadStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = item.status == status,
                                    onClick = { 
                                        viewModel.updateStatus(status)
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    label = { Text(status.name, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = getStatusColor(status), selectedLabelColor = ObsidianBlack, containerColor = DeepCharcoal, labelColor = MutedGray),
                                    border = FilterChipDefaults.filterChipBorder(borderColor = if (item.status == status) getStatusColor(status) else MutedGray.copy(alpha = 0.2f), enabled = true, selected = item.status == status)
                                )
                            }
                        }
                    }

                    InfoSectionElite(title = "Intelligence Hub") {
                        val c = context
                        ContactRowElite(icon = Icons.Default.Place, label = "Location", value = item.address) { copyToClipboard(c, item.address, "Location Copied") }
                        item.phone?.let { phone -> ContactRowElite(icon = Icons.Default.Phone, label = "Primary Line", value = phone) { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) } }
                        item.email?.let { email -> ContactRowElite(icon = Icons.Default.Email, label = "Strategic Email", value = email) { copyToClipboard(c, email, "Email Copied") } }
                        item.website?.let { website -> ContactRowElite(icon = Icons.Default.Language, label = "Corporate URL", value = website) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(website))) } }
                    }

                    InfoSectionElite(title = "Field Intel Notes") {
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Log insights...", color = MutedGray.copy(alpha = 0.4f)) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Gold, unfocusedBorderColor = MutedGray.copy(alpha = 0.2f), cursorColor = Gold),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DataCheckItem(label: String, checked: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(if (checked) Icons.Default.CheckCircle else Icons.Default.Cancel, contentDescription = null, tint = if (checked) Color(0xFF4CAF50) else OpportunityRed, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, color = if (checked) Color.White else MutedGray, fontSize = 13.sp)
    }
}

@Composable
fun EliteSuccessMeter(score: Int) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DeepCharcoal), shape = RoundedCornerShape(20.dp), border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.05f))) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(color = MutedGray.copy(alpha = 0.1f), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
                    drawArc(color = Gold, startAngle = -90f, sweepAngle = (score / 100f) * 360f, useCenter = false, style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
                }
                Text(text = "$score%", color = Gold, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(24.dp))
            Column {
                Text(text = "CLOSING PROBABILITY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = if (score >= 80) "Extremely High. Practically qualified." else if (score >= 50) "High. Solid opportunity." else "Moderate. Needs enrichment.", color = MutedGray, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
fun InfoSectionElite(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = title.uppercase(), color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
        content()
    }
}

@Composable
fun ContactRowElite(icon: ImageVector, label: String, value: String, onClick: (() -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth().clickable(enabled = onClick != null) { onClick?.invoke() }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(44.dp).background(DeepCharcoal, RoundedCornerShape(12.dp)).border(0.5.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, color = MutedGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(text = value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 2)
        }
    }
}

private fun copyToClipboard(context: Context, text: String, message: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Lead Info", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
