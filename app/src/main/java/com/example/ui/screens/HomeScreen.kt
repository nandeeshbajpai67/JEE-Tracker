package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.OrbitQuote
import com.example.data.model.Subject
import com.example.data.model.SubjectSummary
import com.example.data.model.formatHours
import com.example.data.model.formatPercent
import com.example.data.model.prepVibeForPercent
import com.example.ui.components.GlassCard
import com.example.ui.components.RevisionAlertPill
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.ChemistryMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassFillCard
import com.example.ui.theme.GlassFillHero
import com.example.ui.theme.MathsLavender
import com.example.ui.theme.OrbitPrimary
import com.example.ui.theme.OverdueCoral
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OrbitUiState

@Composable
fun HomeScreen(
    uiState: OrbitUiState,
    onOpenRevisions: () -> Unit,
    onOpenSettings: () -> Unit,
    onRollQuote: () -> Unit,
    onOpenSubject: (Subject) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            item(key = "header", contentType = "header") {
                HomeTopBar(
                    displayName = uiState.displayName,
                    dueCount = uiState.dueCount,
                    onOpenRevisions = onOpenRevisions,
                    onOpenSettings = onOpenSettings
                )
            }

            // Hero Overall Progress Card
            item(key = "hero", contentType = "hero") {
                HeroProgressCard(
                    percent = uiState.overallProgressPercent,
                    fraction = uiState.overallProgressFraction,
                    completed = uiState.overallCompleted,
                    total = uiState.overallTotal,
                    totalHours = uiState.totalHoursStudied,
                    revisionIntervalDays = uiState.revisionIntervalDays
                )
            }

            // Random Motivation Quote Card
            item(key = "quote", contentType = "quote") {
                MotivationQuoteCard(
                    quote = uiState.currentQuote,
                    quoteVersion = uiState.quoteVersion,
                    onRollQuote = onRollQuote
                )
            }

            // Section Title
            item(key = "subjects_header", contentType = "section_title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Subjects",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${uiState.overallTotal} units · Paper 1",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }

            // Subject Bento Grid (Physics, Chemistry, Mathematics)
            item(key = "bento_grid") {
                val physics = uiState.subjectSummaries.firstOrNull { it.subject == Subject.PHYSICS }
                val chemistry = uiState.subjectSummaries.firstOrNull { it.subject == Subject.CHEMISTRY }
                val maths = uiState.subjectSummaries.firstOrNull { it.subject == Subject.MATHEMATICS }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (physics != null) {
                            SubjectBentoCard(
                                summary = physics,
                                icon = Icons.Rounded.Bolt,
                                onClick = { onOpenSubject(Subject.PHYSICS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (chemistry != null) {
                            SubjectBentoCard(
                                summary = chemistry,
                                icon = Icons.Rounded.Science,
                                onClick = { onOpenSubject(Subject.CHEMISTRY) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (maths != null) {
                        SubjectBentoWideCard(
                            summary = maths,
                            icon = Icons.Rounded.Functions,
                            onClick = { onOpenSubject(Subject.MATHEMATICS) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    displayName: String,
    dueCount: Int,
    onOpenRevisions: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Orbit",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(OrbitPrimary)
                )
            }
            Text(
                text = "Hey, $displayName",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            RevisionAlertPill(
                dueCount = dueCount,
                onClick = onOpenRevisions
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroProgressCard(
    percent: Float,
    fraction: Float,
    completed: Int,
    total: Int,
    totalHours: Double,
    revisionIntervalDays: Int
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "hero_ring_progress"
    )
    val (vibeLabel, vibeSub) = remember(percent) { prepVibeForPercent(percent) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        fillColor = GlassFillHero,
        accentGlow = OrbitPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Animated Circular Progress Ring (cached brushes for 120Hz)
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .drawWithCache {
                            val strokeWidth = 12.dp.toPx()
                            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            val inset = strokeWidth / 2f + 2.dp.toPx()
                            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                            val topLeft = Offset(inset, inset)
                            val trackColor = Color.White.copy(alpha = 0.08f)
                            val arcBrush = Brush.sweepGradient(
                                colors = listOf(
                                    PhysicsCyan,
                                    OrbitPrimary,
                                    MathsLavender,
                                    ChemistryMint,
                                    PhysicsCyan
                                )
                            )
                            val sparkColor = OrbitPrimary.copy(alpha = 0.85f)
                            val sparkRadius = strokeWidth * 0.42f
                            val sparkCenter = Offset(size.width / 2f, inset)

                            onDrawBehind {
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke
                                )
                                if (animatedFraction > 0.002f) {
                                    drawArc(
                                        brush = arcBrush,
                                        startAngle = -90f,
                                        sweepAngle = animatedFraction * 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke
                                    )
                                } else {
                                    drawCircle(
                                        color = sparkColor,
                                        radius = sparkRadius,
                                        center = sparkCenter
                                    )
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatPercent(percent),
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 27.sp),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$completed / $total Units",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                // Right Stats Stack
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "TOTAL STUDIED",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            letterSpacing = 0.9.sp
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatHours(totalHours),
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "hrs",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                    }

                    // Dynamic Prep Vibe Chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(OrbitPrimary.copy(alpha = 0.13f))
                            .border(
                                BorderStroke(1.dp, OrbitPrimary.copy(alpha = 0.30f)),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = OrbitPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Column {
                                Text(
                                    text = vibeLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                    color = OrbitPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = vibeSub,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Quiet Bottom Summary Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = ChemistryMint,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$revisionIntervalDays-day spaced recall active",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "${total - completed} left",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun MotivationQuoteCard(
    quote: OrbitQuote,
    quoteVersion: Int,
    onRollQuote: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val spinRotation by animateFloatAsState(
        targetValue = quoteVersion * 360f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "quote_refresh_spin"
    )

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        fillColor = GlassFillCard,
        accentGlow = MathsLavender
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedContent(
                targetState = quoteVersion to quote,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 })
                        .togetherWith(
                            fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 3 }
                        )
                },
                label = "quote_roll",
                modifier = Modifier.weight(1f)
            ) { (_, current) ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "“${current.text}”",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = current.tag.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MathsLavender.copy(alpha = 0.85f),
                        letterSpacing = 1.sp
                    )
                }
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRollQuote()
                },
                modifier = Modifier.testTag("refresh_quote_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh_quote),
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = spinRotation }
                )
            }
        }
    }
}

@Composable
private fun SubjectBentoCard(
    summary: SubjectSummary,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val accent = subjectAccentColor(summary.subject)
    val animatedProgress by animateFloatAsState(
        targetValue = summary.progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "subject_progress"
    )

    GlassCard(
        modifier = modifier
            .testTag("bento_${summary.subject.name.lowercase()}")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accent.copy(alpha = 0.22f)),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(24.dp),
        fillColor = GlassFillCard,
        accentGlow = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(BorderStroke(1.dp, accent.copy(alpha = 0.30f)), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (summary.overdueCount > 0) {
                    StatusBadgePill(
                        text = "${summary.overdueCount} due",
                        tint = OverdueCoral
                    )
                } else {
                    Text(
                        text = formatPercent(summary.progressPercent),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = summary.subject.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${summary.completedUnits} / ${summary.totalUnits} units",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            // Crisp Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(if (summary.completedUnits > 0) 0.04f else 0f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatHours(summary.hoursStudied)} hrs",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun SubjectBentoWideCard(
    summary: SubjectSummary,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val accent = subjectAccentColor(summary.subject)
    val animatedProgress by animateFloatAsState(
        targetValue = summary.progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "maths_progress"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bento_mathematics")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accent.copy(alpha = 0.22f)),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(24.dp),
        fillColor = GlassFillCard,
        accentGlow = accent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(BorderStroke(1.dp, accent.copy(alpha = 0.30f)), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = summary.subject.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (summary.overdueCount > 0) {
                            StatusBadgePill(
                                text = "${summary.overdueCount} due",
                                tint = OverdueCoral
                            )
                        }
                        Text(
                            text = formatPercent(summary.progressPercent),
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceAtLeast(if (summary.completedUnits > 0) 0.03f else 0f))
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${summary.completedUnits} / ${summary.totalUnits} units  ·  ${formatHours(summary.hoursStudied)} hrs",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
