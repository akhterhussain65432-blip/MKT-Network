package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.ui.MiningMetrics
import com.example.ui.components.GoldWordmark
import com.example.ui.components.LanguageChipButton
import com.example.ui.components.MktCoinAvatar
import com.example.ui.components.MktGlassCard
import com.example.ui.components.formatMktBalance
import com.example.ui.components.formatRemainingTimer
import com.example.ui.theme.AmethystAccent
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnGold
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.PlumElevated
import com.example.ui.theme.PlumSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    profile: UserProfile,
    metrics: MiningMetrics,
    teamCount: Int,
    isBusy: Boolean,
    rewardCelebration: Double?,
    onMineClick: () -> Unit,
    onDismissCelebration: () -> Unit,
    onInviteClick: () -> Unit,
    onOpenLanguagePicker: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val strings = LocalAppStrings.current

    if (rewardCelebration != null) {
        AlertDialog(
            onDismissRequest = onDismissCelebration,
            containerColor = PlumElevated,
            icon = {
                MktCoinAvatar(size = 64.dp, ringWidth = 2.5.dp)
            },
            title = {
                Text(
                    text = strings.rewardClaimedTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldBright,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "+${formatMktBalance(rewardCelebration, 2)} ${strings.rewardClaimedBody}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissCelebration) {
                    Text(strings.actionAwesome, color = GoldPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header: Brand Logo + Language Button + Live Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    MktCoinAvatar(size = 36.dp, ringWidth = 1.5.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    GoldWordmark(text = stringResource(id = R.string.app_name), fontSizeSp = 19f)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (metrics.active) EmeraldActive.copy(alpha = 0.14f) else PlumElevated,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(
                            1.dp,
                            if (metrics.active) EmeraldActive.copy(alpha = 0.55f) else PlumBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            metrics.readyToClaim -> GoldPrimary
                                            metrics.active -> EmeraldActive
                                            else -> TextMuted
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = when {
                                    metrics.readyToClaim -> strings.statusClaimReady
                                    metrics.active -> strings.statusLive
                                    else -> strings.statusIdle
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    metrics.readyToClaim -> GoldBright
                                    metrics.active -> EmeraldActive
                                    else -> TextSecondary
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    LanguageChipButton(onClick = onOpenLanguagePicker)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Balance Card
            MktGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("balance_card"),
                borderColor = GoldPrimary.copy(alpha = 0.35f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.balanceLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = formatMktBalance(metrics.displayBalanceMkt, 4),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp
                            ),
                            color = GoldBright,
                            modifier = Modifier.testTag("balance_value")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.mkt_unit),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GoldPrimary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    AnimatedVisibility(
                        visible = metrics.active && !metrics.readyToClaim,
                        enter = fadeIn() + scaleIn()
                    ) {
                        Text(
                            text = "+${formatMktBalance(metrics.liveAccruedMkt, 4)} ${strings.accruingSuffix}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = EmeraldActive,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            GoldenMiningOrb(
                metrics = metrics,
                isBusy = isBusy,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onMineClick()
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Timer & Session Progress
            MktGlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (metrics.readyToClaim) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = when {
                                metrics.readyToClaim -> EmeraldActive
                                metrics.active -> GoldPrimary
                                else -> TextMuted
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                metrics.readyToClaim -> strings.cycleComplete
                                metrics.active -> "${formatRemainingTimer(metrics.remainingMs)} ${strings.remainingSuffix}"
                                else -> strings.readySessionTimer
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = if (metrics.active && !metrics.readyToClaim) JetBrainsMonoFamily else OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (metrics.readyToClaim) EmeraldActive else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("mining_timer")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { if (metrics.active) metrics.progress else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = if (metrics.readyToClaim) EmeraldActive else GoldPrimary,
                        trackColor = PlumBorder.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (metrics.active) {
                            "${(metrics.progress * 100).toInt()}% ${strings.targetProgressSuffix}"
                        } else {
                            strings.readyToStart
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2-Column Mining Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    icon = Icons.Rounded.Bolt,
                    iconTint = GoldPrimary,
                    label = strings.miningSpeedLabel,
                    value = strings.miningSpeedValue,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Rounded.Shield,
                    iconTint = AmethystAccent,
                    label = strings.dailyCapLabel,
                    value = strings.dailyCapValue,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Team Boost Callout
            Surface(
                color = PlumSurface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, PlumBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onInviteClick)
                    .testTag("home_invite_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            color = GoldPrimary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${strings.miningCircleLabel}: $teamCount",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = strings.inviteBonusHint,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Text(
                        text = strings.actionInviteShort,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = GoldPrimary,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GoldenMiningOrb(
    metrics: MiningMetrics,
    isBusy: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "orbScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "miningOrbAnim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (metrics.readyToClaim) 850 else 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbPulse"
    )
    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbSpin"
    )

    val cdText = stringResource(id = R.string.cd_mining_button)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(258.dp)
            .scale(scale)
            .semantics { contentDescription = cdText }
            .testTag("mining_orb_button")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val glowColor = when {
                metrics.readyToClaim -> EmeraldActive
                metrics.active -> GoldPrimary
                else -> AmethystAccent
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = if (metrics.active) 0.34f else 0.18f),
                        Color.Transparent
                    )
                ),
                radius = radius * pulse
            )

            drawCircle(
                color = PlumBorder.copy(alpha = 0.7f),
                radius = radius - 10.dp.toPx(),
                style = Stroke(width = 6.dp.toPx())
            )

            if (metrics.active) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(GoldDeep, GoldPrimary, GoldBright, if (metrics.readyToClaim) EmeraldActive else GoldPrimary)
                    ),
                    startAngle = -90f,
                    sweepAngle = (metrics.progress * 360f).coerceAtLeast(10f),
                    useCenter = false,
                    topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                    size = Size(
                        size.width - 20.dp.toPx(),
                        size.height - 20.dp.toPx()
                    ),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )

                rotate(spin) {
                    drawArc(
                        color = GoldBright.copy(alpha = 0.5f),
                        startAngle = 0f,
                        sweepAngle = 55f,
                        useCenter = false,
                        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                        size = Size(
                            size.width - 4.dp.toPx(),
                            size.height - 4.dp.toPx()
                        ),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .size(204.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = GoldBright),
                    enabled = !isBusy,
                    role = Role.Button,
                    onClick = onClick
                ),
            shape = CircleShape,
            color = ObsidianVoid,
            border = BorderStroke(
                3.dp,
                Brush.linearGradient(
                    if (metrics.readyToClaim) listOf(EmeraldActive, GoldBright, EmeraldActive)
                    else listOf(GoldBright, GoldDeep, GoldPrimary)
                )
            ),
            shadowElevation = 18.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.img_mkt_coin),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (metrics.active && !metrics.readyToClaim) 0.48f else 0.92f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    ObsidianVoid.copy(alpha = if (metrics.active) 0.72f else 0.52f),
                                    ObsidianVoid.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                if (isBusy) {
                    CircularProgressIndicator(
                        color = GoldBright,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                metrics.readyToClaim -> Icons.Rounded.CardGiftcard
                                else -> Icons.Rounded.Bolt
                            },
                            contentDescription = null,
                            tint = if (metrics.readyToClaim) EmeraldActive else GoldBright,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = when {
                                metrics.readyToClaim -> EmeraldActive
                                metrics.active -> ObsidianVoid.copy(alpha = 0.78f)
                                else -> GoldPrimary
                            },
                            shape = RoundedCornerShape(18.dp),
                            border = if (metrics.active && !metrics.readyToClaim) {
                                BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f))
                            } else null
                        ) {
                            Text(
                                text = when {
                                    metrics.readyToClaim -> strings.claimRewardLabel
                                    metrics.active -> strings.miningActiveLabel
                                    else -> strings.tapToMine
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    lineHeight = 17.sp,
                                    letterSpacing = 0.7.sp
                                ),
                                color = when {
                                    metrics.readyToClaim -> ObsidianVoid
                                    metrics.active -> GoldBright
                                    else -> OnGold
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    MktGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
