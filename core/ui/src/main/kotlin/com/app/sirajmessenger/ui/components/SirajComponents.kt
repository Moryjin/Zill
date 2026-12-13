package com.app.sirajmessenger.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.data.qr.QrCodeUtils
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import com.app.sirajmessenger.ui.theme.ReadexProFamily

@Composable
fun SirajTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (onBack != null) {
            SirajIconTile(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.back,
                onClick = onBack,
            )
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailing != null) {
            trailing()
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}

/**
 * Matte Stealth canvas backdrop. Draws a pure matte surface by default, and a restrained
 * radial atmosphere whisper only when an ambient orb color is explicitly set (e.g. Vault Mode).
 */
@Composable
fun SirajLiquidBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalSirajPalette.current
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        if (palette.ambientOrbPrimary == Color.Transparent) return@Canvas
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.ambientOrbPrimary, Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.14f),
                radius = size.minDimension * 0.85f,
            ),
            radius = size.minDimension * 0.85f,
            center = Offset(size.width * 0.5f, size.height * 0.14f),
        )
    }
}

@Composable
fun SirajIconTile(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color? = null,
) {
    val palette = LocalSirajPalette.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = SirajMotion.CrispSpring,
        label = "iconTileScale",
    )
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { this.contentDescription = contentDescription },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint ?: palette.text,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SirajStatusBanner(
    message: String,
    isError: Boolean = false,
    icon: ImageVector = Icons.Rounded.Info,
) {
    val palette = LocalSirajPalette.current
    val bg = if (isError) palette.dangerSoft else palette.mintSoft
    val fg = if (isError) palette.danger else palette.mint
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = fg,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Geometric Zill (ظل) brand emblem: two overlapping matte monoliths casting a protective
 * eclipse shadow with a precision Spectral Teal signal accent.
 */
@Composable
fun SirajBrandEmblem(size: Dp = 64.dp) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val containerShape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = Modifier
            .size(size)
            .clip(containerShape)
            .background(Color(0xFF080A0E))
            .border(1.dp, palette.border, containerShape)
            .semantics { contentDescription = strings.appName },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height
            // Back shadow monolith (subtle depth silhouette)
            drawRoundRect(
                color = Color(0xFF1B2433),
                topLeft = Offset(w * 0.10f, h * 0.20f),
                size = Size(w * 0.62f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            )
            // Front eclipse speech-shield monolith
            drawRoundRect(
                color = Color(0xFFF3F4F6),
                topLeft = Offset(w * 0.28f, h * 0.12f),
                size = Size(w * 0.62f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            )
            // Inner obsidian cutout forming a clean shadow crescent / eclipse
            drawCircle(
                color = Color(0xFF080A0E),
                radius = w * 0.20f,
                center = Offset(w * 0.54f, h * 0.43f),
            )
            // Spectral Teal E2EE / Offline signal beacon dot
            drawCircle(
                color = Color(0xFF2DD4BF),
                radius = w * 0.085f,
                center = Offset(w * 0.72f, h * 0.76f),
            )
        }
    }
}

@Deprecated("Use SirajBrandEmblem", ReplaceWith("SirajBrandEmblem(size)"))
@Composable
fun LanternBrandEmblem(size: Dp = 64.dp) {
    SirajBrandEmblem(size = size)
}

@Composable
fun AvatarBadge(
    name: String,
    colorHex: Long,
    size: Dp = 48.dp,
    ringColor: Color? = null,
    showStatusDot: Boolean = false,
    statusDotColor: Color? = null,
) {
    val palette = LocalSirajPalette.current
    val letter = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "ظ"
    val shape = RoundedCornerShape(size * 0.34f)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Color(colorHex))
                .border(
                    width = if (ringColor != null) 1.5.dp else 1.dp,
                    color = ringColor ?: Color.White.copy(alpha = 0.14f),
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = letter,
                color = Color.White,
                fontFamily = ReadexProFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.38f).sp,
            )
        }
        if (showStatusDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.25f).coerceIn(10f, 14f).dp)
                    .clip(CircleShape)
                    .background(palette.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(statusDotColor ?: palette.mint),
            )
        }
    }
}

@Composable
fun StatusChip(
    text: String,
    mint: Boolean = false,
) {
    val palette = LocalSirajPalette.current
    val bg = if (mint) palette.mintSoft else palette.primarySoft
    val fg = if (mint) palette.mint else palette.primary
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.18f), RoundedCornerShape(99.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Unified stealth settings row with minimum 48dp touch height, crisp icon badge, and optional trailing content.
 */
@Composable
fun SirajSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    iconTint: Color? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalSirajPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(palette.elevated)
                .border(1.dp, palette.border, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint ?: palette.accent,
                modifier = Modifier.size(19.dp),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.text)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
            }
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.muted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Unified bottom-sheet body container enforcing matte spacing and navigation-bar insets.
 */
@Composable
fun SirajBottomSheetContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun LanternEmptyCard(
    icon: ImageVector,
    title: String,
    description: String,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val palette = LocalSirajPalette.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.elevated)
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.text,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
                textAlign = TextAlign.Center,
            )
            if (actions != null) {
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    content = actions,
                )
            }
        }
    }
}

@Composable
fun SirajQrShareCard(
    value: String,
    title: String,
    subtitle: String,
    shareMessage: String,
    qrSize: Dp = 172.dp,
) {
    val palette = LocalSirajPalette.current
    val context = LocalContext.current
    val matrix = remember(value) { QrCodeUtils.generateMatrix(value) }
    var copied by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(12.dp),
            ) {
                Canvas(modifier = Modifier.size(qrSize)) {
                    if (matrix.isEmpty()) return@Canvas
                    val rows = matrix.size
                    val cell = size.width / rows.toFloat()
                    for (y in 0 until rows) {
                        val row = matrix[y]
                        for (x in row.indices) {
                            if (row[x]) {
                                drawRect(
                                    color = Color(0xFF080A0E),
                                    topLeft = Offset(x * cell, y * cell),
                                    size = Size(cell + 0.5f, cell + 0.5f),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.text)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Zill Invite", value))
                        copied = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.inputBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (copied) palette.mint else palette.text,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (copied) "تم النسخ" else "نسخ الرابط",
                        color = if (copied) palette.mint else palette.text,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMessage)
                        }
                        context.startActivity(Intent.createChooser(intent, "مشاركة عبر ظل"))
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.primaryInk,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("مشاركة", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

enum class SirajBottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    CHATS("chats", "المحادثات", Icons.Rounded.Forum),
    LAN("lan", "قريب منك", Icons.Rounded.WifiTethering),
    COMMUNITY("community", "المجتمع", Icons.Rounded.Groups),
    SETTINGS("settings", "الإعدادات", Icons.Rounded.Tune),
}

@Composable
fun SirajFloatingBottomBar(
    currentRoute: String?,
    unreadChatsCount: Int,
    onSelect: (SirajBottomTab) -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val haptic = LocalHapticFeedback.current
    fun tabLabel(tab: SirajBottomTab): String = when (tab) {
        SirajBottomTab.CHATS -> strings.tabChats
        SirajBottomTab.LAN -> strings.tabLan
        SirajBottomTab.COMMUNITY -> strings.tabCommunity
        SirajBottomTab.SETTINGS -> strings.tabSettings
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background.copy(alpha = 0.96f))
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SirajBottomTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val bg by animateColorAsState(
                        targetValue = if (selected) palette.elevated else Color.Transparent,
                        animationSpec = tween(160, easing = SirajMotion.EaseOut),
                        label = "tabBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) palette.primary else palette.muted,
                        animationSpec = tween(160, easing = SirajMotion.EaseOut),
                        label = "tabFg",
                    )
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed) 0.95f else 1f,
                        animationSpec = SirajMotion.CrispSpring,
                        label = "tabPressScale",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(RoundedCornerShape(18.dp))
                            .background(bg)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(tab)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tabLabel(tab),
                                    tint = fg,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                        .size(21.dp),
                                )
                                if (tab == SirajBottomTab.CHATS && unreadChatsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(palette.mint)
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                    ) {
                                        Text(
                                            text = if (unreadChatsCount > 99) "99+" else unreadChatsCount.toString(),
                                            color = Color(0xFF04201C),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = tabLabel(tab),
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SirajTabletNavigationRail(
    currentRoute: String?,
    unreadChatsCount: Int,
    onSelect: (SirajBottomTab) -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val haptic = LocalHapticFeedback.current
    fun tabLabel(tab: SirajBottomTab): String = when (tab) {
        SirajBottomTab.CHATS -> strings.tabChats
        SirajBottomTab.LAN -> strings.tabLan
        SirajBottomTab.COMMUNITY -> strings.tabCommunity
        SirajBottomTab.SETTINGS -> strings.tabSettings
    }
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 0.dp,
            modifier = Modifier
                .width(86.dp)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SirajBrandEmblem(size = 44.dp)
                Spacer(Modifier.height(6.dp))
                SirajBottomTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val bg by animateColorAsState(
                        targetValue = if (selected) palette.elevated else Color.Transparent,
                        animationSpec = tween(160, easing = SirajMotion.EaseOut),
                        label = "railBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) palette.primary else palette.muted,
                        animationSpec = tween(160, easing = SirajMotion.EaseOut),
                        label = "railFg",
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (pressed) 0.94f else 1f,
                        animationSpec = SirajMotion.CrispSpring,
                        label = "railScale",
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(tab)
                            }
                            .padding(vertical = 10.dp),
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tabLabel(tab),
                                tint = fg,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .size(21.dp),
                            )
                            if (tab == SirajBottomTab.CHATS && unreadChatsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.mint)
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = if (unreadChatsCount > 99) "99+" else unreadChatsCount.toString(),
                                        color = Color(0xFF04201C),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tabLabel(tab),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
