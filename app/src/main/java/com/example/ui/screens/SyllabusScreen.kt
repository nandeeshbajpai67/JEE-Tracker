package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChapterUiModel
import com.example.data.model.ChemistryBranch
import com.example.data.model.RevisionStatus
import com.example.data.model.Subject
import com.example.data.model.SyllabusFilter
import com.example.data.model.formatHours
import com.example.ui.components.GlassDivider
import com.example.ui.components.LightweightGlassCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.SubtleEmptyState
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ChemistryMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderStrong
import com.example.ui.theme.GlassFillRow
import com.example.ui.theme.OrbitPrimary
import com.example.ui.theme.OverdueCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OrbitUiState

@Composable
fun SyllabusScreen(
    uiState: OrbitUiState,
    onSelectSubject: (Subject) -> Unit,
    onSelectFilter: (SyllabusFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onRequestComplete: (ChapterUiModel) -> Unit,
    onUncomplete: (ChapterUiModel) -> Unit,
    onRequestAddHours: (ChapterUiModel) -> Unit,
    onRequestAddCustom: () -> Unit,
    onDeleteCustom: (ChapterUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
    val selectedSubject = uiState.selectedSubject
    val accent = subjectAccentColor(selectedSubject)

    val filtered = remember(
        uiState.chapters,
        selectedSubject,
        uiState.selectedFilter,
        uiState.searchQuery
    ) {
        val query = uiState.searchQuery.trim().lowercase()
        uiState.chapters.filter { ch ->
            if (ch.subject != selectedSubject) return@filter false
            val matchesFilter = when (uiState.selectedFilter) {
                SyllabusFilter.ALL -> true
                SyllabusFilter.PENDING -> !ch.isCompleted
                SyllabusFilter.COMPLETED -> ch.isCompleted
                SyllabusFilter.DUE -> ch.revisionStatus == RevisionStatus.OVERDUE
            }
            if (!matchesFilter) return@filter false
            if (query.isEmpty()) true
            else ch.title.lowercase().contains(query) ||
                ch.subtopics.any { it.lowercase().contains(query) }
        }
    }

    val subjectSummary = uiState.subjectSummaries.firstOrNull { it.subject == selectedSubject }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item(key = "syllabus_header", contentType = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Syllabus",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (subjectSummary != null) {
                                "${subjectSummary.completedUnits}/${subjectSummary.totalUnits} done · ${formatHours(subjectSummary.hoursStudied)} hrs logged"
                            } else {
                                "JEE Main Paper 1"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    // + Custom Chapter button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("add_custom_chapter_button")
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.14f))
                            .border(BorderStroke(1.dp, accent.copy(alpha = 0.34f)), CircleShape)
                            .clickable(onClick = onRequestAddCustom)
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add_chapter),
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Custom",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                color = accent
                            )
                        }
                    }
                }
            }

            // Segmented Subject Switcher
            item(key = "subject_switcher") {
                SubjectSegmentedBar(
                    selected = selectedSubject,
                    onSelect = onSelectSubject
                )
            }

            // Search Bar
            item(key = "search_bar") {
                SearchGlassBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchChange,
                    accent = accent
                )
            }

            // Quick Filter Chips
            item(key = "filter_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SyllabusFilter.entries.forEach { filter ->
                        val active = uiState.selectedFilter == filter
                        val chipAccent = if (filter == SyllabusFilter.DUE) AlertAmber else accent
                        FilterGlassChip(
                            label = filter.label,
                            selected = active,
                            accent = chipAccent,
                            testTag = "filter_${filter.name.lowercase()}",
                            onClick = { onSelectFilter(filter) }
                        )
                    }
                }
            }

            // Empty State
            if (filtered.isEmpty()) {
                item(key = "empty_syllabus", contentType = "empty") {
                    SubtleEmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "No matching units",
                        subtitle = "Try clearing the search or switching filters to view all chapters.",
                        accent = accent
                    )
                }
            } else if (selectedSubject == Subject.CHEMISTRY) {
                // Group cleanly into Physical, Inorganic, Organic (and defensively Other if ever NONE)
                val branchOrder = listOf(
                    ChemistryBranch.PHYSICAL,
                    ChemistryBranch.INORGANIC,
                    ChemistryBranch.ORGANIC,
                    ChemistryBranch.NONE
                )
                branchOrder.forEach { branch ->
                    val branchChapters = filtered.filter { it.branch == branch }
                    if (branchChapters.isNotEmpty()) {
                        item(key = "branch_${branch.name}", contentType = "branch_header") {
                            BranchHeader(
                                title = branch.label.ifBlank { "Other Chemistry" },
                                completed = branchChapters.count { it.isCompleted },
                                total = branchChapters.size,
                                accent = ChemistryMint
                            )
                        }
                        items(
                            items = branchChapters,
                            key = { it.id },
                            contentType = { "chapter" }
                        ) { chapter ->
                            ChapterGlassRow(
                                chapter = chapter,
                                accent = accent,
                                expanded = expandedMap[chapter.id] == true,
                                onToggleExpand = {
                                    expandedMap[chapter.id] = !(expandedMap[chapter.id] ?: false)
                                },
                                onCheckboxClick = {
                                    if (chapter.isCompleted) onUncomplete(chapter)
                                    else onRequestComplete(chapter)
                                },
                                onAddHoursClick = { onRequestAddHours(chapter) },
                                onDeleteCustomClick = { onDeleteCustom(chapter) }
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "chapter" }
                ) { chapter ->
                    ChapterGlassRow(
                        chapter = chapter,
                        accent = accent,
                        expanded = expandedMap[chapter.id] == true,
                        onToggleExpand = {
                            expandedMap[chapter.id] = !(expandedMap[chapter.id] ?: false)
                        },
                        onCheckboxClick = {
                            if (chapter.isCompleted) onUncomplete(chapter)
                            else onRequestComplete(chapter)
                        },
                        onAddHoursClick = { onRequestAddHours(chapter) },
                        onDeleteCustomClick = { onDeleteCustom(chapter) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectSegmentedBar(
    selected: Subject,
    onSelect: (Subject) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(GlassFillRow)
            .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(18.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Subject.entries.forEach { subject ->
            val isActive = subject == selected
            val accent = subjectAccentColor(subject)
            val bg by animateColorAsState(
                targetValue = if (isActive) accent.copy(alpha = 0.18f) else Color.Transparent,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "seg_bg"
            )
            val tint by animateColorAsState(
                targetValue = if (isActive) accent else TextSecondary,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "seg_tint"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .then(
                        if (isActive) {
                            Modifier.border(
                                BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
                                RoundedCornerShape(14.dp)
                            )
                        } else Modifier
                    )
                    .testTag("subject_tab_${subject.name.lowercase()}")
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = accent.copy(alpha = 0.2f)),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(subject)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = subject.shortLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = tint,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SearchGlassBar(
    query: String,
    onQueryChange: (String) -> Unit,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(GlassFillRow)
            .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = stringResource(R.string.cd_search),
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search chapters or subtopics…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                cursorBrush = SolidColor(accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("syllabus_search_input")
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_clear_search),
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterGlassChip(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.16f) else GlassFillRow)
            .border(
                BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.40f) else GlassBorder),
                CircleShape
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
            color = if (selected) accent else TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun BranchHeader(
    title: String,
    completed: Int,
    total: Int,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 4.dp, end = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            letterSpacing = 1.sp
        )
        Text(
            text = "$completed / $total",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChapterGlassRow(
    chapter: ChapterUiModel,
    accent: Color,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onCheckboxClick: () -> Unit,
    onAddHoursClick: () -> Unit,
    onDeleteCustomClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium),
        label = "chevron_rotation"
    )
    val borderColor = when {
        chapter.revisionStatus == RevisionStatus.OVERDUE -> OverdueCoral.copy(alpha = 0.42f)
        chapter.isCompleted -> accent.copy(alpha = 0.28f)
        else -> GlassBorder
    }

    LightweightGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_card_${chapter.id}"),
        fillColor = if (chapter.isCompleted) accent.copy(alpha = 0.06f) else GlassFillRow,
        borderColor = borderColor,
        onClick = onToggleExpand
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Top
            ) {
                // 48dp touch target Checkbox
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("checkbox_${chapter.id}")
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCheckboxClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (chapter.isCompleted) accent else Color.Transparent
                            )
                            .border(
                                BorderStroke(
                                    width = if (chapter.isCompleted) 0.dp else 1.5.dp,
                                    color = if (chapter.isCompleted) accent else GlassBorderStrong
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (chapter.isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.cd_toggle_complete),
                                tint = Color(0xFF07090F),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Title & Badges
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (chapter.isCompleted) TextPrimary.copy(alpha = 0.90f) else TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (chapter.hoursStudied > 0.0) {
                            StatusBadgePill(
                                text = "${formatHours(chapter.hoursStudied)}h",
                                tint = OrbitPrimary
                            )
                        }
                        if (chapter.revisionCount > 0) {
                            StatusBadgePill(
                                text = "Rev ×${chapter.revisionCount}",
                                tint = accent
                            )
                        }
                        when (chapter.revisionStatus) {
                            RevisionStatus.OVERDUE -> StatusBadgePill(
                                text = "Revise Now!",
                                tint = OverdueCoral
                            )
                            RevisionStatus.COMING_SOON -> StatusBadgePill(
                                text = "Revise in ${chapter.daysUntilDue}d",
                                tint = AlertAmber
                            )
                            RevisionStatus.FRESH -> StatusBadgePill(
                                text = "Revise in ${chapter.daysUntilDue}d",
                                tint = ChemistryMint
                            )
                            RevisionStatus.NOT_STARTED -> {
                                if (chapter.isCustom) {
                                    StatusBadgePill(
                                        text = "Custom",
                                        tint = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // GPU-rotated Expand Chevron
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .padding(top = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = stringResource(R.string.cd_expand_chapter),
                        tint = TextMuted,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            // Expandable Subtopics Checklist + Actions
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassDivider()

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chapter.subtopics.forEach { topic ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.04f))
                                    .border(
                                        BorderStroke(0.8.dp, GlassBorder),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = topic,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp
                                    ),
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("add_hours_${chapter.id}")
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f))
                                .border(BorderStroke(1.dp, accent.copy(alpha = 0.30f)), CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddHoursClick()
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "+ Add Hours",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = accent
                                )
                            }
                        }

                        if (chapter.isCustom) {
                            IconButton(
                                onClick = onDeleteCustomClick,
                                modifier = Modifier.testTag("delete_custom_${chapter.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_custom),
                                    tint = OverdueCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(4.dp))
                        }
                    }
                }
            }
        }
    }
}
