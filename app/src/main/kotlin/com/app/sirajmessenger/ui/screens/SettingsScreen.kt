package com.app.sirajmessenger.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.calls.SirajCallEngine
import com.app.sirajmessenger.data.model.AppLanguage
import com.app.sirajmessenger.data.model.AppThemeMode
import com.app.sirajmessenger.data.model.CallType
import com.app.sirajmessenger.data.model.IceServerConfig
import com.app.sirajmessenger.data.model.SirajAccentPreset
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.SirajMotion
import com.app.sirajmessenger.ui.components.SirajSettingsRow
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.components.sirajTextFieldColors
import com.app.sirajmessenger.ui.theme.LocalReduceMotion
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import com.app.sirajmessenger.ui.theme.normalizedForZill
import com.app.sirajmessenger.ui.theme.tabular

@Composable
fun SettingsScreen(
    vm: SirajViewModel,
    onOpenProfile: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenDataBackup: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenLan: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val reduceMotion = LocalReduceMotion.current
    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()
    val effectiveTheme = state.themeMode.normalizedForZill()

    var stunInput by remember(state.iceServerConfig.stunUrl) { mutableStateOf(state.iceServerConfig.stunUrl) }
    var turnInput by remember(state.iceServerConfig.turnUrl) { mutableStateOf(state.iceServerConfig.turnUrl) }
    var turnUser by remember(state.iceServerConfig.turnUsername) { mutableStateOf(state.iceServerConfig.turnUsername) }
    var turnPass by remember(state.iceServerConfig.turnCredential) { mutableStateOf(state.iceServerConfig.turnCredential) }
    var iceSaved by remember { mutableStateOf(false) }
    var showAdvancedNetwork by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Editorial Screen Header
        Text(
            text = strings.tabSettings,
            style = MaterialTheme.typography.headlineLarge,
            color = palette.text,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        // Luxury Profile Hero Banner (clean, zero gaming clutter)
        val profileRim = remember(palette.isDark) {
            Brush.verticalGradient(
                listOf(
                    if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.border,
                    palette.border.copy(alpha = 0.4f),
                ),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surface)
                .border(0.75.dp, profileRim, RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenProfile)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AvatarBadge(
                name = state.profile.name.ifBlank { strings.appName },
                colorHex = 0xFF0F766EL,
                size = 56.dp,
                showStatusDot = cloudSignedIn,
                statusDotColor = palette.mint,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = state.profile.name.ifBlank { "حساب ظل" },
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = when {
                    state.profile.sirajId.isNotBlank() && state.profile.email.isNotBlank() ->
                        "\u2066@${state.profile.sirajId}\u2069 · ${state.profile.email}"
                    state.profile.sirajId.isNotBlank() -> "\u2066@${state.profile.sirajId}\u2069"
                    state.profile.email.isNotBlank() -> state.profile.email
                    else -> "أكمل بيانات ملفك الشخصي وبطاقة QR"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.muted.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp),
            )
        }

        // Visual Appearance Card: Miniature Theme Previews + Circular Accent Swatches
        SettingsGroup("المظهر") {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    listOf(
                        Triple(AppThemeMode.DARK, "داكن", Color(0xFF0A0E17) to Color(0xFF0F3D3E)),
                        Triple(AppThemeMode.AMOLED, "AMOLED", Color(0xFF000000) to Color(0xFF0D3537)),
                        Triple(AppThemeMode.LIGHT, "فاتح", Color(0xFFF6F7F9) to Color(0xFF0F172A)),
                    ).forEach { (mode, title, previewColors) ->
                        val selected = effectiveTheme == mode
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) palette.elevated else Color.Transparent)
                                .border(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = if (selected) palette.mint else palette.border,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { vm.setThemeMode(mode) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                        ) {
                            // Mini chat preview thumbnail
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(previewColors.first)
                                    .border(0.5.dp, palette.border, RoundedCornerShape(9.dp))
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (mode == AppThemeMode.LIGHT) Color(0xFFE2E8F0) else Color(0xFF1E2636)),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .fillMaxWidth(0.65f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(previewColors.second),
                                )
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) palette.text else palette.muted,
                                maxLines = 1,
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = palette.border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("لون التمييز", style = MaterialTheme.typography.labelLarge, color = palette.muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(
                            Triple(SirajAccentPreset.EMERALD, "تيل", Color(0xFF2DD4BF)),
                            Triple(SirajAccentPreset.AMBER, "عنبر", Color(0xFFF59E0B)),
                            Triple(SirajAccentPreset.COBALT, "أزرق", Color(0xFF3B82F6)),
                            Triple(SirajAccentPreset.ROSE, "قرمزي", Color(0xFFF43F5E)),
                        ).forEach { (preset, label, swatch) ->
                            val active = state.accentPreset == preset
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (active) 2.dp else 0.dp,
                                        color = if (active) swatch else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { vm.setAccentPreset(preset) }
                                    .padding(if (active) 4.dp else 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(swatch),
                                )
                            }
                        }
                    }
                }
            }
        }

        SettingsGroup("الحساب والبيانات") {
            SirajSettingsRow(Icons.Rounded.Person, "الملف الشخصي وبطاقة QR", "الاسم والمعرّف ومشاركة رمز الدعوة", onClick = onOpenProfile, iconTint = palette.primary)
            InsetSettingsDivider()
            SirajSettingsRow(
                Icons.Rounded.CloudDone,
                "الحساب السحابي",
                if (cloudSignedIn) "متصل · ${state.profile.email}" else "سجّل ببريدك للمراسلة عبر الإنترنت",
                onClick = onOpenAccount,
                iconTint = palette.mint,
            )
            InsetSettingsDivider()
            SirajSettingsRow(Icons.Rounded.Devices, "النسخ الاحتياطي والأجهزة", "حفظ واستعادة بياناتك المشفّرة", onClick = onOpenDataBackup, iconTint = palette.muted)
        }

        SettingsGroup("الخصوصية والاتصال القريب") {
            SirajSettingsRow(Icons.Rounded.Security, "الخصوصية والأمان", "رمز الخزينة، الحظر، وبصمة الجهاز", onClick = onOpenPrivacy, iconTint = palette.mint)
            InsetSettingsDivider()
            SirajSettingsRow(Icons.Rounded.Lock, "الخزينة الخاصة", "محادثاتك المخفية برمز قفل مستقل", onClick = onOpenVault, iconTint = palette.vaultAccent)
            InsetSettingsDivider()
            SirajSettingsRow(Icons.Rounded.WifiTethering, "المراسلة القريبة دون إنترنت", "غرف Wi-Fi LAN وبلوتوث مشفّرة", onClick = onOpenLan, iconTint = palette.mint)
        }

        SettingsGroup("التفضيلات والحماية") {
            SettingsToggleRow(
                title = "إيصالات القراءة",
                subtitle = "إظهار حالة قراءة الرسائل",
                checked = state.readReceipts,
                onCheckedChange = { vm.setReadReceipts(it) },
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsToggleRow(
                title = "الإشعارات المحلية",
                subtitle = "تنبيه عند وصول الرسائل الجديدة",
                checked = state.notificationsEnabled,
                onCheckedChange = { vm.setNotificationsEnabled(it) },
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.mintSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.mint, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("منع التقاط الشاشة", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    Text("حماية دائمة على مستوى النظام", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                }
                StatusChip(text = "مفعّل دائماً", mint = true)
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsToggleRow(
                title = "اللغة العربية (RTL)",
                subtitle = if (state.language == AppLanguage.ARABIC) "العربية" else "English",
                checked = state.language == AppLanguage.ARABIC,
                onCheckedChange = { vm.setLanguage(if (it) AppLanguage.ARABIC else AppLanguage.ENGLISH) },
            )
        }

        // Collapsible Advanced Network / Call Logs (keeps Settings executive & calm!)
        SettingsGroup("المكالمات والشبكة") {
            SirajSettingsRow(
                icon = Icons.Rounded.SettingsEthernet,
                title = "خوادم الاتصال وسجل المكالمات",
                subtitle = if (state.callHistory.isNotEmpty()) "${state.callHistory.size} مكالمة · إعدادات STUN / TURN" else "إعدادات خادم الاتصال المتقدمة",
                onClick = { showAdvancedNetwork = !showAdvancedNetwork },
                iconTint = palette.muted,
                trailing = {
                    Icon(
                        imageVector = if (showAdvancedNetwork) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(20.dp),
                    )
                },
            )
            AnimatedVisibility(
                visible = showAdvancedNetwork,
                enter = if (reduceMotion) fadeIn(tween(1)) else fadeIn(tween(160, easing = SirajMotion.EaseOut)) + expandVertically(tween(180, easing = SirajMotion.EaseOut)),
                exit = if (reduceMotion) fadeOut(tween(1)) else fadeOut(tween(120, easing = SirajMotion.EaseOut)) + shrinkVertically(tween(150, easing = SirajMotion.EaseOut)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                    OutlinedTextField(
                        value = stunInput,
                        onValueChange = { stunInput = it; iceSaved = false },
                        label = { Text("خادم STUN الرئيسي") },
                        singleLine = true,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = turnInput,
                        onValueChange = { turnInput = it; iceSaved = false },
                        label = { Text("خادم TURN للشبكات المقيدة (اختياري)") },
                        placeholder = { Text("turn:your-relay-host:3478") },
                        singleLine = true,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (turnInput.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = turnUser,
                                onValueChange = { turnUser = it; iceSaved = false },
                                label = { Text("المستخدم") },
                                singleLine = true,
                                colors = sirajTextFieldColors(),
                                shape = RoundedCornerShape(13.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = turnPass,
                                onValueChange = { turnPass = it; iceSaved = false },
                                label = { Text("كلمة المرور") },
                                singleLine = true,
                                colors = sirajTextFieldColors(),
                                shape = RoundedCornerShape(13.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Button(
                        onClick = {
                            vm.updateIceServerConfig(
                                IceServerConfig(
                                    stunUrl = stunInput.trim(),
                                    turnUrl = turnInput.trim(),
                                    turnUsername = turnUser.trim(),
                                    turnCredential = turnPass,
                                ),
                            )
                            iceSaved = true
                        },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (iceSaved) "تم حفظ الإعدادات ✓" else "حفظ إعدادات الاتصال")
                    }

                    if (state.callHistory.isNotEmpty()) {
                        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                        Text("آخر المكالمات", style = MaterialTheme.typography.labelLarge, color = palette.muted)
                        state.callHistory.take(5).forEach { log ->
                            val statusLabel = when (log.status.name) {
                                "COMPLETED", "CONNECTED" -> "مكتملة"
                                "MISSED" -> "فائتة"
                                "DECLINED" -> "مرفوضة"
                                "FAILED" -> "تعذّر الاتصال"
                                else -> "مكالمة"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.elevated)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, tint = palette.mint, modifier = Modifier.size(16.dp))
                                    Column {
                                        Text(log.peerName, style = MaterialTheme.typography.labelLarge, color = palette.text)
                                        Text(
                                            "${if (log.type == CallType.VIDEO) "فيديو" else "صوت"} · $statusLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.muted,
                                        )
                                    }
                                }
                                Text(
                                    SirajCallEngine.formatCallDuration(log.durationSec),
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = palette.mint,
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "${strings.appName} · ${strings.splashTagline}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp),
        )
    }
}

@Composable
private fun InsetSettingsDivider() {
    val palette = LocalSirajPalette.current
    HorizontalDivider(
        thickness = 0.5.dp,
        color = palette.border.copy(alpha = 0.75f),
        modifier = Modifier.padding(start = 63.dp, end = 16.dp),
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalSirajPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.text)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF04201C),
                checkedTrackColor = palette.mint,
                uncheckedTrackColor = palette.elevated,
                uncheckedBorderColor = palette.inputBorder,
            ),
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    val palette = LocalSirajPalette.current
    val rim = remember(palette.isDark) {
        Brush.verticalGradient(
            listOf(
                if (palette.isDark) Color.White.copy(alpha = 0.10f) else palette.border,
                palette.border.copy(alpha = 0.45f),
            ),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = palette.muted,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.surface)
                .border(0.75.dp, rim, RoundedCornerShape(18.dp)),
        ) {
            content()
        }
    }
}
