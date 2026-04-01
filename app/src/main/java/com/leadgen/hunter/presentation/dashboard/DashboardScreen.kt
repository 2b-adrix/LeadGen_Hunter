package com.leadgen.hunter.presentation.dashboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.leadgen.hunter.data.remote.ConnectivityObserver
import com.leadgen.hunter.data.util.CSVGenerator
import com.leadgen.hunter.data.util.ExcelGenerator
import com.leadgen.hunter.data.util.PitchGenerator
import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.model.LeadStatus
import com.leadgen.hunter.presentation.components.*
import com.leadgen.hunter.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onLeadClick: (Lead) -> Unit,
    onSettingsClick: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val leads by viewModel.leads.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val connectivity by viewModel.connectivity.collectAsState()
    val showOnlyFavorites by viewModel.showOnlyFavorites.collectAsState()
    val selectedLeadIds by viewModel.selectedLeadIds.collectAsState()
    val error by viewModel.error.collectAsState()
    val noApiKey by viewModel.noApiKey.collectAsState()
    
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showSortMenu by remember { mutableStateOf(false) }
    var showBulkStatusMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (selectedLeadIds.isNotEmpty()) {
                SelectionTopBar(
                    selectedCount = selectedLeadIds.size,
                    onClearSelection = { viewModel.clearSelection() },
                    onExportSelected = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val selectedLeads = leads.filter { selectedLeadIds.contains(it.id) }
                        val file = ExcelGenerator.generateLeadsExcel(context, selectedLeads)
                        if (file != null) {
                            val uri = CSVGenerator.getUriForFile(context, file)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Export Elite Intel"))
                        }
                    },
                    onStatusClick = { showBulkStatusMenu = true },
                    onDeleteSelected = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.deleteSelectedLeads() 
                    }
                )
                
                if (showBulkStatusMenu) {
                    DropdownMenu(
                        expanded = showBulkStatusMenu,
                        onDismissRequest = { showBulkStatusMenu = false },
                        modifier = Modifier.background(DeepCharcoal)
                    ) {
                        LeadStatus.entries.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.name, color = Color.White) },
                                onClick = {
                                    viewModel.updateBulkStatus(status)
                                    showBulkStatusMenu = false
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            )
                        }
                    }
                }
            } else {
                DashboardTopBar(
                    connectivity = connectivity,
                    onSettingsClick = onSettingsClick,
                    onSortClick = { showSortMenu = true },
                    onExportClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (leads.isEmpty()) {
                            Toast.makeText(context, "No leads available", Toast.LENGTH_SHORT).show()
                        } else {
                            val file = ExcelGenerator.generateLeadsExcel(context, leads)
                            if (file != null) {
                                val uri = CSVGenerator.getUriForFile(context, file)
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Export Elite Leads List"))
                            }
                        }
                    },
                    showSortMenu = showSortMenu,
                    onSortMenuDismiss = { showSortMenu = false },
                    currentSortOrder = sortOrder,
                    onSortOrderChange = { viewModel.onSortOrderChange(it) },
                    showOnlyFavorites = showOnlyFavorites,
                    onToggleFavorites = { viewModel.toggleFavoritesFilter() }
                )
            }
        },
        containerColor = ObsidianBlack
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isSearching,
            onRefresh = { viewModel.search() },
            modifier = Modifier.padding(padding)
        ) {
            Column {
                if (selectedLeadIds.isEmpty()) {
                    // Elite Component: Funnel Analysis
                    PipelineHealthChart(leads = leads)
                    
                    DashboardStats(stats = stats)
                    
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { viewModel.onSearchQueryChange(it) },
                        onSearch = { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.search() 
                        },
                        enabled = connectivity == ConnectivityObserver.Status.Available
                    )

                    FilterSection(
                        selectedCategory = selectedCategory,
                        onCategoryChange = { viewModel.onCategoryChange(it) },
                        selectedStatus = selectedStatus,
                        onStatusChange = { viewModel.onStatusFilterChange(it) }
                    )
                }

                if (isSearching && leads.isEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(5) { ShimmerLeadCard() }
                    }
                } else if (noApiKey) {
                    ApiKeyPrompt(onSettingsClick = onSettingsClick)
                } else if (leads.isEmpty()) {
                    EmptyState(showOnlyFavorites = showOnlyFavorites)
                } else {
                    LeadListElite(
                        leads = leads,
                        selectedLeadIds = selectedLeadIds,
                        onLeadClick = { lead ->
                            if (selectedLeadIds.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleLeadSelection(lead.id)
                            } else onLeadClick(lead)
                        },
                        onLeadLongClick = { lead ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleLeadSelection(lead.id)
                        },
                        onDeleteLead = { viewModel.deleteLead(it) },
                        onFavoriteClick = { viewModel.toggleFavorite(it) },
                        onCallClick = { lead ->
                            lead.phone?.let { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$it"))) }
                        },
                        onEmailClick = { lead ->
                            lead.email?.let { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$it"))) }
                        },
                        onWebClick = { lead ->
                            lead.website?.let { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) }
                        },
                        onQuickPitchClick = { lead ->
                            val pitch = PitchGenerator.generatePitch(lead)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Pitch", pitch)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Elite Pitch Copied", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SelectionTopBar(
    selectedCount: Int, 
    onClearSelection: () -> Unit, 
    onExportSelected: () -> Unit,
    onStatusClick: () -> Unit,
    onDeleteSelected: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(DeepCharcoal).padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClearSelection) {
                Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("$selectedCount SELECTED", color = Color.White, fontWeight = FontWeight.Black)
        }
        Row {
            IconButton(onClick = onStatusClick) { Icon(Icons.Default.Edit, contentDescription = null, tint = Gold) }
            IconButton(onClick = onExportSelected) { Icon(Icons.Default.Share, contentDescription = null, tint = Gold) }
            IconButton(onClick = onDeleteSelected) { Icon(Icons.Default.Delete, contentDescription = null, tint = OpportunityRed) }
        }
    }
}

@Composable
fun LeadListElite(
    leads: List<Lead>,
    selectedLeadIds: Set<String>,
    onLeadClick: (Lead) -> Unit,
    onLeadLongClick: (Lead) -> Unit,
    onDeleteLead: (Lead) -> Unit,
    onFavoriteClick: (Lead) -> Unit,
    onCallClick: (Lead) -> Unit,
    onEmailClick: (Lead) -> Unit,
    onWebClick: (Lead) -> Unit,
    onQuickPitchClick: (Lead) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(leads, key = { it.id }) { lead ->
            val dismissState = rememberSwipeToDismissBoxState(
                confirmValueChange = {
                    if (it == SwipeToDismissBoxValue.EndToStart) {
                        onDeleteLead(lead)
                        true
                    } else false
                }
            )

            SwipeToDismissBox(
                state = dismissState,
                backgroundContent = { DeleteBackground(dismissState) },
                enableDismissFromStartToEnd = false
            ) {
                LeadCard(
                    lead = lead,
                    isSelected = selectedLeadIds.contains(lead.id),
                    onClick = { onLeadClick(lead) },
                    onLongClick = { onLeadLongClick(lead) },
                    onFavoriteClick = { onFavoriteClick(lead) },
                    onCallClick = { onCallClick(lead) },
                    onEmailClick = { onEmailClick(lead) },
                    onWebClick = { onWebClick(lead) },
                    onQuickPitchClick = { onQuickPitchClick(lead) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LeadCard(
    lead: Lead,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onCallClick: () -> Unit,
    onEmailClick: () -> Unit,
    onWebClick: () -> Unit,
    onQuickPitchClick: () -> Unit
) {
    val scale by animateFloatAsState(if (isSelected) 0.96f else 1f, label = "scale")
    val currentAlpha by animateFloatAsState(if (isSelected) 0.9f else 1f, label = "alpha")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = if (isSelected) 2.dp else 0.5.dp,
                color = if (isSelected) Gold else Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(20.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DeepCharcoal.copy(alpha = 0.9f) else DeepCharcoal.copy(alpha = 0.8f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp).alpha(currentAlpha)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val glowColor = when {
                    lead.priorityScore >= 80 -> OpportunityRed
                    lead.priorityScore >= 50 -> Gold
                    else -> MutedGray
                }
                InstitutionLogo(url = lead.iconUrl, name = lead.name, size = 56.dp, glowColor = glowColor)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = lead.name, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (lead.rating != null) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Gold, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "${lead.rating}", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(text = lead.address, style = MaterialTheme.typography.labelSmall, color = MutedGray, maxLines = 1)
                    }
                }
                if (isSelected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
                } else {
                    IconButton(onClick = onFavoriteClick, modifier = Modifier.size(24.dp)) {
                        Icon(if (lead.isFavorite) Icons.Default.Star else Icons.Default.StarOutline, contentDescription = null, tint = if (lead.isFavorite) Gold else MutedGray.copy(alpha = 0.5f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(onClick = onCallClick, modifier = Modifier.size(32.dp).background(DeepCharcoal, CircleShape)) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onEmailClick, modifier = Modifier.size(32.dp).background(DeepCharcoal, CircleShape)) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onWebClick, modifier = Modifier.size(32.dp).background(DeepCharcoal, CircleShape)) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onQuickPitchClick, modifier = Modifier.size(32.dp).background(Gold.copy(alpha = 0.1f), CircleShape)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    }
                }
                StatusBadge(status = lead.status)
            }
        }
    }
}

@Composable
fun PipelineHealthChart(leads: List<Lead>) {
    val statusCounts = leads.groupBy { it.status }.mapValues { it.value.size }
    val total = leads.size.coerceAtLeast(1)
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "PIPELINE DISTRIBUTION", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.05f))) {
                LeadStatus.entries.forEach { status ->
                    val weight = (statusCounts[status] ?: 0).toFloat() / total
                    if (weight > 0) Box(modifier = Modifier.fillMaxHeight().weight(weight).background(getStatusColor(status)))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LeadStatus.entries.take(3).forEach { status ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(getStatusColor(status)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = status.name, color = MutedGray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ApiKeyPrompt(onSettingsClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.VpnKey, contentDescription = null, tint = Gold, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(24.dp))
            Text("ELITE ACCESS REQUIRED", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
            Text("Please configure your Google Places API Key in settings to start the extraction process.", color = MutedGray, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onSettingsClick, colors = ButtonDefaults.buttonColors(containerColor = Gold), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text("OPEN SETTINGS", color = ObsidianBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EmptyState(showOnlyFavorites: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(if (showOnlyFavorites) Icons.Default.StarOutline else Icons.Default.Radar, contentDescription = null, tint = MutedGray.copy(alpha = 0.3f), modifier = Modifier.size(80.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = if (showOnlyFavorites) "NO FAVORITES TRACKED" else "READY FOR DEPLOYMENT", color = MutedGray, fontWeight = FontWeight.Bold)
            Text(text = "Enter a city or institution to begin hunting.", color = MutedGray.copy(alpha = 0.5f), fontSize = 12.sp)
        }
    }
}

@Composable
fun DashboardTopBar(
    connectivity: ConnectivityObserver.Status,
    onSettingsClick: () -> Unit,
    onSortClick: () -> Unit,
    onExportClick: () -> Unit,
    showSortMenu: Boolean,
    onSortMenuDismiss: () -> Unit,
    currentSortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavorites: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(ObsidianBlack)) {
        AnimatedVisibility(visible = connectivity != ConnectivityObserver.Status.Available) {
            Box(modifier = Modifier.fillMaxWidth().background(OpportunityRed).padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                Text("OFFLINE MODE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("LEADGEN HUNTER", style = MaterialTheme.typography.titleLarge, color = Gold, fontWeight = FontWeight.Black)
            Row {
                IconButton(onClick = onToggleFavorites) {
                    Icon(if (showOnlyFavorites) Icons.Default.Star else Icons.Default.StarOutline, contentDescription = null, tint = if (showOnlyFavorites) Gold else MutedGray)
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = Gold)
                }
                Box {
                    IconButton(onClick = onSortClick) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, tint = Gold)
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = onSortMenuDismiss, modifier = Modifier.background(DeepCharcoal)) {
                        SortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = { Text(order.name, color = Color.White) },
                                onClick = { onSortOrderChange(order); onSortMenuDismiss() },
                                leadingIcon = { if (currentSortOrder == order) Icon(Icons.Default.Check, contentDescription = null, tint = Gold) }
                            )
                        }
                    }
                }
                IconButton(onClick = onExportClick) { Icon(Icons.Default.Download, contentDescription = null, tint = Gold) }
            }
        }
    }
}

@Composable
fun DashboardStats(stats: LeadStats) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(label = "Total", value = stats.total.toString(), color = Gold, modifier = Modifier.weight(1f))
        StatCard(label = "Opps", value = stats.opportunities.toString(), color = OpportunityRed, modifier = Modifier.weight(1f))
        StatCard(label = "Hot", value = stats.interested.toString(), color = StatusInterested, modifier = Modifier.weight(1f))
        StatCard(label = "Due", value = stats.dueToday.toString(), color = StatusContacted, modifier = Modifier.weight(1f))
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit, enabled: Boolean) {
    Box(modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp).border(1.dp, Brush.horizontalGradient(listOf(Gold, Color.Transparent)), RoundedCornerShape(12.dp)).background(DeepCharcoal, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
        TextField(
            value = query, onValueChange = onQueryChange, placeholder = { Text("Search Region...", color = MutedGray) },
            modifier = Modifier.fillMaxWidth(), enabled = enabled,
            singleLine = true,
            colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, disabledContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, cursorColor = Gold, focusedTextColor = Color.White),
            trailingIcon = { IconButton(onClick = onSearch, enabled = enabled) { Icon(Icons.Default.Search, contentDescription = null, tint = if (enabled) Gold else MutedGray) } }
        )
    }
}

@Composable
fun FilterSection(selectedCategory: String, onCategoryChange: (String) -> Unit, selectedStatus: LeadStatus?, onStatusChange: (LeadStatus?) -> Unit) {
    Column(modifier = Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val cats = listOf("All", "School", "College", "University")
            items(cats) { cat ->
                FilterChip(selected = selectedCategory == cat, onClick = { onCategoryChange(cat) }, label = { Text(cat, fontSize = 10.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = ObsidianBlack, containerColor = DeepCharcoal, labelColor = MutedGray), border = FilterChipDefaults.filterChipBorder(borderColor = if (selectedCategory == cat) Gold else MutedGray.copy(alpha = 0.3f), enabled = true, selected = selectedCategory == cat, borderWidth = 1.dp))
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LeadStatus.entries) { status ->
                FilterChip(selected = selectedStatus == status, onClick = { onStatusChange(status) }, label = { Text(status.name, fontSize = 10.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = getStatusColor(status), selectedLabelColor = ObsidianBlack, containerColor = DeepCharcoal, labelColor = MutedGray), border = FilterChipDefaults.filterChipBorder(borderColor = if (selectedStatus == status) getStatusColor(status) else MutedGray.copy(alpha = 0.3f), enabled = true, selected = selectedStatus == status, borderWidth = 1.dp))
            }
        }
    }
}

@Composable
fun DeleteBackground(dismissState: SwipeToDismissBoxState) {
    val color by animateColorAsState(if (dismissState.targetValue == SwipeToDismissBoxValue.Settled) Color.Transparent else OpportunityRed.copy(alpha = 0.2f))
    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)).background(color).padding(horizontal = 20.dp), contentAlignment = Alignment.CenterEnd) { Icon(Icons.Default.Delete, contentDescription = null, tint = OpportunityRed) }
}
