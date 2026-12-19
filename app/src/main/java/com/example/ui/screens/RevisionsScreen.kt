package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChapterUiModel
import com.example.data.model.RevisionStatus
import com.example.data.model.formatHours
import com.example.ui.components.GlassCard
import com.example.ui.components.LightweightGlassCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.SubtleEmptyState
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ChemistryMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassFillCard
import com.example.ui.theme.GlassFillRow
import com.example.ui.theme.OrbitPrimary
import com.example.ui.theme.OverdueCoral
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OrbitUiState

@Composable
fun RevisionsScreen(
    uiState: OrbitUiState,
    onRequestMarkRevised: (ChapterUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCompleted = uiState.overallCompleted
    val interval = uiState.revisionIntervalDays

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
            item(key = "rev_header", contentType = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Revisions",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Revise before you forget · $interval-day spaced recall cycle",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Summary Trio
            item(key = "rev_summary") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RevisionStatTile(
                        label = "Overdue",
                        count = uiState.overdueChapters.size,
                        accent = OverdueCoral,
                        modifier = Modifier.weight(1f)
                    )
                    RevisionStatTile(
                        label = "Soon",
                        count = uiState.comingSoonChapters.size,
                        accent = AlertAmber,
                        modifier = Modifier.weight(1f)
                    )
                    RevisionStatTile(
                        label = "Fresh",
                        count = uiState.freshChapters.size,
                        accent = ChemistryMint,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (totalCompleted == 0) {
                item(key = "rev_empty_start") {
                    SubtleEmptyState(
                        icon = Icons.Rounded.History,
                        title = "No chapters completed yet",
                        subtitle = "Tick off your first chapter in Syllabus to activate the $interval-day spaced revision countdown.",
                        accent = OrbitPrimary
                    )
                }
            } else {
                if (uiState.overdueChapters.isEmpty() && uiState.comingSoonChapters.isEmpty()) {
                    item(key = "rev_all_fresh") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            fillColor = ChemistryMint.copy(alpha = 0.08f),
                            borderColor = ChemistryMint.copy(alpha = 0.30f),
                            accentGlow = ChemistryMint
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(ChemistryMint.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = ChemistryMint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Memory banks are fresh",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Zero overdue units. Keep building momentum!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // OVERDUE SECTION
                if (uiState.overdueChapters.isNotEmpty()) {
                    item(key = "section_overdue", contentType = "section_label") {
                        SectionLabel(
                            icon = Icons.Rounded.NotificationsActive,
                            text = "OVERDUE (${uiState.overdueChapters.size})",
                            tint = OverdueCoral
                        )
                    }
                    items(
                        items = uiState.overdueChapters,
                        key = { "ov_${it.id}" },
                        contentType = { "revision_card" }
                    ) { chapter ->
                        RevisionChapterCard(
                            chapter = chapter,
                            onMarkRevised = { onRequestMarkRevised(chapter) }
                        )
                    }
                }

                // COMING UP SOON SECTION
                if (uiState.comingSoonChapters.isNotEmpty()) {
                    item(key = "section_soon", contentType = "section_label") {
                        SectionLabel(
                            icon = Icons.Rounded.Schedule,
                            text = "COMING UP SOON (${uiState.comingSoonChapters.size})",
                            tint = AlertAmber
                        )
                    }
                    items(
                        items = uiState.comingSoonChapters,
                        key = { "cs_${it.id}" },
                        contentType = { "revision_card" }
                    ) { chapter ->
                        RevisionChapterCard(
                            chapter = chapter,
                            onMarkRevised = { onRequestMarkRevised(chapter) }
                        )
                    }
                }

                // FRESH SECTION
                if (uiState.freshChapters.isNotEmpty()) {
                    item(key = "section_fresh", contentType = "section_label") {
                        SectionLabel(
                            icon = Icons.Rounded.CheckCircle,
                            text = "FRESH (${uiState.freshChapters.size})",
                            tint = ChemistryMint
                        )
                    }
                    items(
                        items = uiState.freshChapters,
                        key = { "fr_${it.id}" },
                        contentType = { "revision_card" }
                    ) { chapter ->
                        RevisionChapterCard(
                            chapter = chapter,
                            onMarkRevised = { onRequestMarkRevised(chapter) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RevisionStatTile(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        fillColor = GlassFillCard,
        accentGlow = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SectionLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun RevisionChapterCard(
    chapter: ChapterUiModel,
    onMarkRevised: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val subjectColor = subjectAccentColor(chapter.subject)
    val isOverdue = chapter.revisionStatus == RevisionStatus.OVERDUE
    val isSoon = chapter.revisionStatus == RevisionStatus.COMING_SOON

    val statusTint = when (chapter.revisionStatus) {
        RevisionStatus.OVERDUE -> OverdueCoral
        RevisionStatus.COMING_SOON -> AlertAmber
        else -> ChemistryMint
    }

    val reminderText = when (chapter.revisionStatus) {
        RevisionStatus.OVERDUE ->
            "Completed ${chapter.daysSinceLastStudied} days ago — revise soon or you'll forget it!"
        RevisionStatus.COMING_SOON ->
            "Revise in ${chapter.daysUntilDue} ${if (chapter.daysUntilDue == 1) "day" else "days"} · studied ${chapter.daysSinceLastStudied}d ago"
        else ->
            "Fresh · revise in ${chapter.daysUntilDue} days"
    }

    LightweightGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("revision_card_${chapter.id}"),
        fillColor = if (isOverdue) OverdueCoral.copy(alpha = 0.08f) else GlassFillRow,
        borderColor = if (isOverdue) OverdueCoral.copy(alpha = 0.42f) else GlassBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadgePill(
                        text = chapter.subject.shortLabel,
                        tint = subjectColor
                    )
                    if (chapter.revisionCount > 0) {
                        StatusBadgePill(
                            text = "Rev ×${chapter.revisionCount}",
                            tint = TextSecondary
                        )
                    }
                    if (chapter.hoursStudied > 0.0) {
                        StatusBadgePill(
                            text = "${formatHours(chapter.hoursStudied)}h",
                            tint = OrbitPrimary
                        )
                    }
                }
                Text(
                    text = if (isOverdue) "${chapter.daysSinceLastStudied}d ago" else "${chapter.daysUntilDue}d left",
                    style = MaterialTheme.typography.labelMedium,
                    color = statusTint,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = reminderText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOverdue || isSoon) statusTint.copy(alpha = 0.90f) else TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mark_revised_${chapter.id}")
                        .clip(CircleShape)
                        .background(
                            if (isOverdue) ChemistryMint.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isOverdue) ChemistryMint.copy(alpha = 0.45f) else GlassBorder
                            ),
                            CircleShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onMarkRevised()
                        }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Mark Revised",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        color = if (isOverdue) ChemistryMint else TextPrimary
                    )
                }
            }
        }
    }
}
