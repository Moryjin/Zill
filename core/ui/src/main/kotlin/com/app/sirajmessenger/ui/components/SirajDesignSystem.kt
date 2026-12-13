package com.app.sirajmessenger.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.data.model.ChatMessage
import com.app.sirajmessenger.data.model.MessageDeliveryStatus
import com.app.sirajmessenger.data.model.SirajSpoilerParser
import com.app.sirajmessenger.ui.theme.LocalReduceMotion
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajRadii
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import com.app.sirajmessenger.ui.theme.tabular
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Accessible input field colors enforcing >=3:1 resting contrast and crisp focus feedback.
 */
@Composable
fun sirajTextFieldColors(
    containerColor: Color? = null,
): TextFieldColors {
    val palette = LocalSirajPalette.current
    val container = containerColor ?: palette.elevated
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.inputBorderFocused,
        unfocusedBorderColor = palette.inputBorder,
        focusedContainerColor = container,
        unfocusedContainerColor = container,
        focusedTextColor = palette.text,
        unfocusedTextColor = palette.text,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.muted,
        focusedPlaceholderColor = palette.muted,
        unfocusedPlaceholderColor = palette.muted,
        cursorColor = palette.accent,
    )
}

@Composable
fun SirajSplashScreen() {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            SirajBrandEmblem(size = 86.dp)
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineLarge,
                color = palette.text,
            )
            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = palette.mint,
            )
        }
    }
}

@Composable
fun SirajPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    val palette = LocalSirajPalette.current
    val radii = LocalSirajRadii.current
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(radii.button),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.primaryInk,
            disabledContainerColor = palette.elevated,
            disabledContentColor = palette.muted,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = palette.primaryInk,
            )
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun SirajSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    accentColor: Color? = null,
) {
    val palette = LocalSirajPalette.current
    val radii = LocalSirajRadii.current
    val tint = accentColor ?: palette.text
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(radii.button),
        border = BorderStroke(1.dp, accentColor?.copy(alpha = 0.55f) ?: palette.inputBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = tint, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SirajSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSirajPalette.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, color = palette.muted, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.muted, modifier = Modifier.size(20.dp))
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.muted, modifier = Modifier.size(18.dp))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(99.dp),
        colors = sirajTextFieldColors(containerColor = palette.surface),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun SirajSectionHeader(
    title: String,
    badge: String? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSirajPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = palette.text)
        if (!badge.isNullOrBlank()) {
            StatusChip(text = badge, mint = true)
        }
    }
}

/**
 * Ultra-subtle procedural Obsidian Constellation chat wallpaper (zero image bloat, cached draw).
 * Gives the conversation stream Telegram-grade atmospheric depth without competing with text.
 */
@Composable
fun SirajChatWallpaperCanvas(modifier: Modifier = Modifier) {
    val palette = LocalSirajPalette.current
    val dotColor = if (palette.isDark) Color.White.copy(alpha = 0.032f) else Color(0xFF0F172A).copy(alpha = 0.04f)
    val accentDot = palette.mint.copy(alpha = if (palette.isDark) 0.055f else 0.045f)
    val ringColor = if (palette.isDark) Color.White.copy(alpha = 0.022f) else Color(0xFF0F172A).copy(alpha = 0.025f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val spacing = 34.dp.toPx()
                val dotRadius = 1.25.dp.toPx()
                val strokeWidth = 0.8.dp.toPx()
                onDrawBehind {
                    var row = 0
                    var y = spacing * 0.5f
                    while (y < size.height) {
                        var col = 0
                        var x = if (row % 2 == 0) spacing * 0.5f else spacing
                        while (x < size.width) {
                            val isAccent = (row * 7 + col * 13) % 19 == 0
                            drawCircle(
                                color = if (isAccent) accentDot else dotColor,
                                radius = if (isAccent) dotRadius * 1.45f else dotRadius,
                                center = Offset(x, y),
                            )
                            if ((row * 5 + col * 11) % 31 == 0) {
                                drawCircle(
                                    color = ringColor,
                                    radius = spacing * 0.36f,
                                    center = Offset(x, y),
                                    style = Stroke(width = strokeWidth),
                                )
                            }
                            x += spacing
                            col++
                        }
                        y += spacing
                        row++
                    }
                }
            },
    )
}

@Composable
fun SirajDateDivider(label: String) {
    val palette = LocalSirajPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(99.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = palette.muted,
            )
        }
    }
}

@Composable
fun SirajPinnedBanner(
    messageText: String,
    pinnedCount: Int,
    onClick: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    Surface(
        onClick = onClick,
        color = palette.surface,
        border = BorderStroke(0.5.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(palette.mint),
            )
            Icon(Icons.Rounded.PushPin, contentDescription = null, tint = palette.mint, modifier = Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (pinnedCount > 1) "${strings.pinnedLabel} ($pinnedCount)" else strings.pinnedLabel,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = palette.mint,
                )
                Text(
                    text = messageText,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SirajDeliveryStatusIcon(
    status: MessageDeliveryStatus,
    tint: Color,
) {
    val palette = LocalSirajPalette.current
    val (icon, color) = when (status) {
        MessageDeliveryStatus.PENDING -> Icons.Rounded.Schedule to tint.copy(alpha = 0.72f)
        MessageDeliveryStatus.SENT -> Icons.Rounded.Check to tint.copy(alpha = 0.85f)
        MessageDeliveryStatus.DELIVERED -> Icons.Rounded.DoneAll to tint.copy(alpha = 0.88f)
        MessageDeliveryStatus.READ -> Icons.Rounded.DoneAll to palette.mint
        MessageDeliveryStatus.FAILED -> Icons.Rounded.ErrorOutline to palette.danger
    }
    Icon(
        imageVector = icon,
        contentDescription = status.name,
        tint = color,
        modifier = Modifier.size(14.dp),
    )
}

/**
 * Flagship Zill message bubble (Telegram / Signal craft):
 * - 75% max-width, 13x9dp padding, 18dp corners with 5dp tail, 3dp intra-group / 14dp inter-speaker gap
 * - Smooth 170ms EaseOut slide-in on send (respects Reduce Motion)
 * - Disappearing-message timer badge, tabular timestamps, RTL-aware swipe-to-reply with haptic click
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun SirajMessageBubble(
    message: ChatMessage,
    groupedWithPrev: Boolean,
    groupedWithNext: Boolean,
    onLongPress: () -> Unit,
    onSwipeReply: () -> Unit,
    onReactionTap: (String) -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val thresholdPx = with(density) { 52.dp.toPx() }
    val maxDragPx = with(density) { 72.dp.toPx() }
    var rawDragPx by remember { mutableFloatStateOf(0f) }
    var crossedThreshold by remember { mutableStateOf(false) }
    val animatedOffset by animateFloatAsState(
        targetValue = rawDragPx,
        animationSpec = SirajMotion.CrispSpring,
        label = "swipeReplyOffset",
    )

    // Subtle slide-in from composer direction for fresh messages (zero jump, skips if Reduce Motion)
    val isRecent = remember(message.id) {
        !reduceMotion && kotlin.math.abs(System.currentTimeMillis() - message.createdAtMs) < 3_500L
    }
    val enterSlideY = remember(message.id) { Animatable(if (isRecent) 14f else 0f) }
    val enterAlpha = remember(message.id) { Animatable(if (isRecent) 0f else 1f) }
    LaunchedEffect(message.id) {
        if (isRecent) {
            enterSlideY.animateTo(0f, tween(170, easing = SirajMotion.EaseOut))
        }
    }
    LaunchedEffect(message.id) {
        if (isRecent) {
            enterAlpha.animateTo(1f, tween(150, easing = SirajMotion.EaseOut))
        }
    }

    val topCorner = if (groupedWithPrev) 6.dp else 18.dp
    val tailCorner = if (groupedWithNext) 6.dp else 5.dp
    val bubbleShape = if (message.fromMe) {
        RoundedCornerShape(
            topStart = 18.dp,
            topEnd = topCorner,
            bottomStart = 18.dp,
            bottomEnd = tailCorner,
        )
    } else {
        RoundedCornerShape(
            topStart = topCorner,
            topEnd = 18.dp,
            bottomStart = tailCorner,
            bottomEnd = 18.dp,
        )
    }

    val bubbleFg = if (message.fromMe) palette.myBubbleText else palette.text
    val subFg = if (message.fromMe) palette.myBubbleText.copy(alpha = 0.68f) else palette.muted
    val bubbleBrush = remember(message.fromMe, palette.myBubble, palette.theirBubble, palette.isDark) {
        if (message.fromMe) {
            val base = palette.myBubble
            val lighter = Color(
                red = (base.red + (1f - base.red) * 0.12f).coerceIn(0f, 1f),
                green = (base.green + (1f - base.green) * 0.14f).coerceIn(0f, 1f),
                blue = (base.blue + (1f - base.blue) * 0.14f).coerceIn(0f, 1f),
                alpha = 1f,
            )
            val deeper = Color(
                red = (base.red * 0.82f).coerceIn(0f, 1f),
                green = (base.green * 0.82f).coerceIn(0f, 1f),
                blue = (base.blue * 0.86f).coerceIn(0f, 1f),
                alpha = 1f,
            )
            Brush.linearGradient(listOf(lighter, base, deeper))
        } else {
            val base = palette.theirBubble
            Brush.verticalGradient(listOf(base, base))
        }
    }
    val specularBorder = remember(message.fromMe, palette.myBubbleBorder, palette.border, palette.isDark) {
        if (message.fromMe) {
            Brush.verticalGradient(
                listOf(
                    if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.12f),
                    palette.myBubbleBorder.copy(alpha = 0.35f),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    if (palette.isDark) Color.White.copy(alpha = 0.11f) else palette.border,
                    palette.border.copy(alpha = 0.5f),
                ),
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = enterSlideY.value
                alpha = enterAlpha.value
            }
            .padding(
                top = if (groupedWithPrev) 3.dp else 14.dp,
                bottom = if (groupedWithNext) 0.dp else 2.dp,
            )
            .pointerInput(message.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (abs(rawDragPx) >= thresholdPx) {
                            onSwipeReply()
                        }
                        rawDragPx = 0f
                        crossedThreshold = false
                    },
                    onDragCancel = {
                        rawDragPx = 0f
                        crossedThreshold = false
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        rawDragPx = (rawDragPx + dragAmount * 0.65f).coerceIn(-maxDragPx, maxDragPx)
                        if (abs(rawDragPx) >= thresholdPx && !crossedThreshold) {
                            crossedThreshold = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                )
            },
    ) {
        val maxBubbleWidth = (maxWidth * 0.75f).coerceIn(220.dp, 420.dp)
        val replyProgress = (abs(animatedOffset) / thresholdPx).coerceIn(0f, 1f)
        if (replyProgress > 0.08f) {
            Box(
                modifier = Modifier
                    .align(if (message.fromMe) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 12.dp)
                    .size(34.dp)
                    .graphicsLayer {
                        alpha = replyProgress
                        val s = 0.75f + 0.25f * replyProgress
                        scaleX = s
                        scaleY = s
                    }
                    .clip(CircleShape)
                    .background(palette.mintSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Reply,
                    contentDescription = strings.actionReply,
                    tint = palette.mint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffset.roundToInt(), 0) },
            horizontalAlignment = if (message.fromMe) Alignment.End else Alignment.Start,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 82.dp, max = maxBubbleWidth)
                    .clip(bubbleShape)
                    .background(bubbleBrush)
                    .border(0.75.dp, specularBorder, bubbleShape)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongPress()
                        },
                    ),
            ) {
                Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.5.dp)) {
                    message.replyTo?.let { quote ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 7.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (message.fromMe) Color.Black.copy(alpha = 0.20f) else palette.elevated,
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(palette.mint),
                            )
                            Text(
                                text = quote.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = bubbleFg.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    val spoiler = remember(message.text) { SirajSpoilerParser.parse(message.text) }
                    if (spoiler.isSpoiler) {
                        SpoilerParticleVeil(
                            secretText = spoiler.content,
                            textColor = bubbleFg,
                            particleColor = palette.mint,
                        )
                    } else {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = bubbleFg,
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (message.expiresAtMs != null) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = "رسالة مختفية",
                                tint = palette.mint.copy(alpha = 0.85f),
                                modifier = Modifier.size(11.dp),
                            )
                        }
                        if (message.pinned) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null, tint = subFg, modifier = Modifier.size(11.dp))
                        }
                        if (message.saved) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = subFg, modifier = Modifier.size(11.dp))
                        }
                        if (message.editedAtMs != null) {
                            Text(strings.editedLabel, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = subFg)
                        }
                        Text(
                            text = message.createdAtLabel,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            fontSize = 10.5.sp,
                            color = subFg,
                        )
                        if (message.fromMe) {
                            SirajDeliveryStatusIcon(status = message.deliveryStatus, tint = subFg)
                        }
                    }
                }
            }

            if (message.reactions.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp),
                ) {
                    message.reactions.forEach { emoji ->
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onReactionTap(emoji)
                            },
                            shape = RoundedCornerShape(99.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, palette.border),
                        ) {
                            Text(
                                text = emoji,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Flagship Telegram / Signal thumb-zone pill composer:
 * - Leading '+' attachment trigger (image / file / spoiler / tools)
 * - Auto-growing multiline input with accessible resting/focused contour
 * - Smooth morphing trailing button (Microphone <-> Send/Save) via AnimatedContent
 */
@Composable
fun SirajChatComposer(
    text: String,
    onTextChange: (String) -> Unit,
    replyPreview: String?,
    onClearReply: () -> Unit,
    editingPreview: String?,
    onCancelEdit: () -> Unit,
    onOpenTools: () -> Unit,
    onSend: () -> Unit,
    onStartVoice: (() -> Unit)? = null,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val reduceMotion = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val canSend = text.isNotBlank()
    var focused by remember { mutableStateOf(false) }

    val capsuleBorder by animateColorAsState(
        targetValue = if (focused) palette.inputBorderFocused else palette.inputBorder,
        animationSpec = tween(if (reduceMotion) 0 else 150, easing = SirajMotion.EaseOut),
        label = "composerBorder",
    )
    val actionBg by animateColorAsState(
        targetValue = when {
            canSend -> palette.primary
            onStartVoice != null -> palette.elevated
            else -> palette.elevated
        },
        animationSpec = tween(if (reduceMotion) 0 else 150, easing = SirajMotion.EaseOut),
        label = "composerActionBg",
    )
    val actionFg by animateColorAsState(
        targetValue = when {
            canSend -> palette.primaryInk
            onStartVoice != null -> palette.mint
            else -> palette.muted
        },
        animationSpec = tween(if (reduceMotion) 0 else 150, easing = SirajMotion.EaseOut),
        label = "composerActionFg",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        val bannerText = editingPreview ?: replyPreview
        val isEditing = editingPreview != null
        AnimatedVisibility(
            visible = bannerText != null,
            enter = fadeIn(tween(150)) + expandVertically(tween(170, easing = SirajMotion.EaseOut)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(140, easing = SirajMotion.EaseOut)),
        ) {
            if (bannerText != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(palette.mint),
                        )
                        Icon(
                            imageVector = if (isEditing) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply,
                            contentDescription = null,
                            tint = palette.mint,
                            modifier = Modifier.size(16.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEditing) strings.editingMessage else strings.replyingTo,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mint,
                            )
                            Text(
                                text = bannerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { if (isEditing) onCancelEdit() else onClearReply() },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = palette.muted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Unified matte input capsule containing '+' attach trigger + auto-expanding text field
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.surface)
                    .border(1.dp, capsuleBorder, RoundedCornerShape(24.dp))
                    .padding(start = 4.dp, end = 14.dp, top = 2.dp, bottom = 2.dp),
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenTools()
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.chatToolsTitle,
                        tint = palette.muted,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = strings.composerHint,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.text),
                        cursorBrush = SolidColor(palette.mint),
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                    )
                }
            }

            // Morphing Mic <-> Send / Save button
            val showMic = !canSend && !isEditing && onStartVoice != null
            Surface(
                onClick = {
                    if (canSend) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSend()
                    } else if (showMic) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartVoice?.invoke()
                    }
                },
                shape = CircleShape,
                color = actionBg,
                border = if (canSend) null else BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .size(48.dp)
                    .semantics {
                        contentDescription = when {
                            isEditing -> strings.editingMessage
                            canSend -> "إرسال"
                            showMic -> "تسجيل رسالة صوتية"
                            else -> "إرسال"
                        }
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = Triple(showMic, isEditing, canSend),
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(0)).togetherWith(fadeOut(tween(0)))
                            } else {
                                (fadeIn(tween(150, easing = SirajMotion.EaseOut)) + scaleIn(tween(150, easing = SirajMotion.EaseOut), initialScale = 0.82f))
                                    .togetherWith(fadeOut(tween(110)) + scaleOut(tween(110), targetScale = 0.82f))
                            }
                        },
                        label = "micSendMorph",
                    ) { (mic, editing, _) ->
                        Icon(
                            imageVector = when {
                                editing -> Icons.Rounded.Check
                                mic -> Icons.Rounded.Mic
                                else -> Icons.AutoMirrored.Rounded.Send
                            },
                            contentDescription = null,
                            tint = actionFg,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }
    }
}
