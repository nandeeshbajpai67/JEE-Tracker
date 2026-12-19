package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.OrbitTab
import com.example.data.model.Subject
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ChemistryMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderStrong
import com.example.ui.theme.GlassFillCard
import com.example.ui.theme.GlassFillDock
import com.example.ui.theme.GlassFillHero
import com.example.ui.theme.GlassHighlightTop
import com.example.ui.theme.MathsLavender
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OrbMint
import com.example.ui.theme.OrbSapphire
import com.example.ui.theme.OrbViolet
import com.example.ui.theme.OrbitPrimary
import com.example.ui.theme.OverdueCoral
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun subjectAccentColor(subject: Subject): Color = when (subject) {
    Subject.PHYSICS -> PhysicsCyan
    Subject.CHEMISTRY -> ChemistryMint
    Subject.MATHEMATICS -> MathsLavender
}

/**
 * 120Hz-optimized ambient obsidian background with 3 gently drifting radial glow orbs.
 * Each orb gradient is cached once on GPU with drawWithCache and translated exclusively via
 * graphicsLayer so zero Brush allocations or CPU redraws happen per frame.
 */
@Composable
fun AmbientOrbBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "ambient_orbs")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Sapphire top-left orb (17% opacity)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = size.width * (-0.34f + 0.08f * drift)
                    translationY = size.height * (-0.34f + 0.05f * drift)
                }
                .drawWithCache {
                    val radius = size.width * 0.78f
                    val brush = Brush.radialGradient(
                        colors = listOf(OrbSapphire.copy(alpha = 0.17f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = radius
                    )
                    onDrawBehind {
                        drawCircle(brush = brush, radius = radius, center = Offset(size.width * 0.5f, size.height * 0.5f))
                    }
                }
        )

        // Violet right-mid orb (15% opacity)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = size.width * (0.38f - 0.07f * drift)
                    translationY = size.height * (-0.14f + 0.06f * drift)
                }
                .drawWithCache {
                    val radius = size.width * 0.72f
                    val brush = Brush.radialGradient(
                        colors = listOf(OrbViolet.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = radius
                    )
                    onDrawBehind {
                        drawCircle(brush = brush, radius = radius, center = Offset(size.width * 0.5f, size.height * 0.5f))
                    }
                }
        )

        // Mint bottom-left orb (14% opacity)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = size.width * (-0.28f + 0.06f * drift)
                    translationY = size.height * (0.36f - 0.05f * drift)
                }
                .drawWithCache {
                    val radius = size.width * 0.70f
                    val brush = Brush.radialGradient(
                        colors = listOf(OrbMint.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = radius
                    )
                    onDrawBehind {
                        drawCircle(brush = brush, radius = radius, center = Offset(size.width * 0.5f, size.height * 0.5f))
                    }
                }
        )

        content()
    }
}

/**
 * Rich frosted glass card for Hero panels and featured dashboard surfaces.
 * Uses drawWithCache to cache specular highlight and accent glow brushes across 120Hz frames.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    fillColor: Color = GlassFillHero,
    borderColor: Color = GlassBorder,
    accentGlow: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val borderBrush = remember(borderColor) {
        Brush.verticalGradient(
            colors = listOf(
                GlassBorderStrong,
                borderColor,
                borderColor.copy(alpha = 0.5f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillColor)
            .drawWithCache {
                val glowCenter = Offset(size.width * 0.85f, size.height * 0.15f)
                val glowRadius = size.maxDimension * 0.85f
                val glowBrush = accentGlow?.let {
                    Brush.radialGradient(
                        colors = listOf(it.copy(alpha = 0.14f), Color.Transparent),
                        center = glowCenter,
                        radius = glowRadius
                    )
                }
                val topSheen = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, GlassHighlightTop, Color.Transparent)
                )
                val sheenSize = Size(size.width, 1.dp.toPx())
                onDrawBehind {
                    if (glowBrush != null) {
                        drawCircle(brush = glowBrush, radius = glowRadius, center = glowCenter)
                    }
                    drawRect(brush = topSheen, size = sheenSize)
                }
            }
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Lightweight translucent glass card optimized for 120Hz scrolling inside LazyColumn.
 */
@Composable
fun LightweightGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    fillColor: Color = GlassFillCard,
    borderColor: Color = GlassBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = OrbitPrimary.copy(alpha = 0.18f)),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillColor)
            .border(BorderStroke(1.dp, borderColor), shape)
            .then(clickMod),
        content = content
    )
}

/**
 * Top-corner glowing revision alert pill (amber/coral when due, soft mint when all fresh).
 */
@Composable
fun RevisionAlertPill(
    dueCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isDue = dueCount > 0
    val accent = if (isDue) OverdueCoral else ChemistryMint
    val bgTint = if (isDue) OverdueCoral.copy(alpha = 0.14f) else ChemistryMint.copy(alpha = 0.11f)
    val borderTint = if (isDue) AlertAmber.copy(alpha = 0.45f) else ChemistryMint.copy(alpha = 0.30f)
    val cd = stringResource(R.string.cd_revision_alert)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = cd }
            .testTag("revision_alert_pill")
            .clip(CircleShape)
            .background(bgTint)
            .border(BorderStroke(1.dp, borderTint), CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isDue) Icons.Rounded.NotificationsActive else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = if (isDue) AlertAmber else ChemistryMint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isDue) "$dueCount Due" else "All Fresh",
                style = MaterialTheme.typography.labelMedium,
                color = if (isDue) accent else ChemistryMint,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

/**
 * Thumb-friendly floating bottom glass pill dock with 3 tabs, smooth spring label expansion,
 * and live overdue badge.
 */
@Composable
fun OrbitPillDock(
    currentTab: OrbitTab,
    dueCount: Int,
    onSelectTab: (OrbitTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = GlassFillDock,
            border = BorderStroke(1.dp, GlassBorderStrong),
            shadowElevation = 6.dp,
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockItem(
                    label = stringResource(R.string.nav_home),
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    selected = currentTab == OrbitTab.HOME,
                    accent = OrbitPrimary,
                    badgeCount = 0,
                    testTag = "nav_home",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(OrbitTab.HOME)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockItem(
                    label = stringResource(R.string.nav_syllabus),
                    selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
                    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                    selected = currentTab == OrbitTab.SYLLABUS,
                    accent = PhysicsCyan,
                    badgeCount = 0,
                    testTag = "nav_syllabus",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(OrbitTab.SYLLABUS)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockItem(
                    label = stringResource(R.string.nav_revisions),
                    selectedIcon = Icons.Rounded.Schedule,
                    unselectedIcon = Icons.Outlined.Schedule,
                    selected = currentTab == OrbitTab.REVISIONS,
                    accent = if (dueCount > 0) AlertAmber else ChemistryMint,
                    badgeCount = dueCount,
                    testTag = "nav_revisions",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(OrbitTab.REVISIONS)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DockItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    accent: Color,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.17f) else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dock_bg"
    )
    val contentTint by animateColorAsState(
        targetValue = if (selected) accent else TextSecondary,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dock_tint"
    )

    Box(
        modifier = modifier
            .height(50.dp)
            .clip(CircleShape)
            .background(bg)
            .testTag(testTag)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accent.copy(alpha = 0.25f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Box {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = contentTint,
                    modifier = Modifier.size(20.dp)
                )
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(OverdueCoral)
                            .border(1.dp, ObsidianBg, CircleShape)
                    )
                }
            }
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(150)) + expandHorizontally(
                    spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)
                ),
                exit = fadeOut(tween(100)) + shrinkHorizontally(
                    spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = contentTint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadgePill(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 9.dp
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f))
            .border(BorderStroke(0.8.dp, tint.copy(alpha = 0.30f)), CircleShape)
            .padding(horizontal = horizontalPadding, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
fun GlassDivider(modifier: Modifier = Modifier) {
    val brush = remember {
        Brush.horizontalGradient(
            listOf(Color.Transparent, GlassBorder, Color.Transparent)
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(brush)
    )
}

@Composable
fun SubtleEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color = TextMuted,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        fillColor = GlassFillCard,
        accentGlow = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f))
                    .border(BorderStroke(1.dp, accent.copy(alpha = 0.32f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
