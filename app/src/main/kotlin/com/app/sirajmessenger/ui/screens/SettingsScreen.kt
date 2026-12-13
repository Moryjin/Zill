package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.calls.SirajCallEngine
import com.app.sirajmessenger.data.model.AppLanguage
import com.app.sirajmessenger.data.model.AppThemeMode
import com.app.sirajmessenger.data.model.CallType
import com.app.sirajmessenger.data.model.IceServerConfig
import com.app.sirajmessenger.data.model.SirajAccentPreset
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.SirajSettingsRow
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.components.sirajTextFieldColors
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import com.app.sirajmessenger.ui.theme.normalizedForZill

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
    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()
    val effectiveTheme = state.themeMode.normalizedForZill()

    var stunInput by remember(state.iceServerConfig.stunUrl) { mutableStateOf(state.iceServerConfig.stunUrl) }
    var turnInput by remember(state.iceServerConfig.turnUrl) { mutableStateOf(state.iceServerConfig.turnUrl) }
    var turnUser by remember(state.iceServerConfig.turnUsername) { mutableStateOf(state.iceServerConfig.turnUsername) }
    var turnPass by remember(state.iceServerConfig.turnCredential) { mutableStateOf(state.iceServerConfig.turnCredential) }
    var iceSaved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(strings.appName, style = MaterialTheme.typography.labelSmall, color = palette.mint)
            Text(strings.tabSettings, style = MaterialTheme.typography.headlineLarge, color = palette.text)
        }

        Surface(
            onClick = onOpenProfile,
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AvatarBadge(
                    name = state.profile.name.ifBlank { "ظل" },
                    colorHex = 0xFF1E293BL,
                    size = 52.dp,
                    ringColor = palette.mint.copy(alpha = 0.5f),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.profile.name.ifBlank { "حساب ظل" }, style = MaterialTheme.typography.titleMedium, color = palette.text)
                    Text(
                        state.profile.email.ifBlank {
                            if (state.profile.sirajId.isNotBlank()) "@${state.profile.sirajId}" else "أكمل بيانات ملفك الشخصي"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                }
                StatusChip(text = "المستوى ${state.profile.level}", mint = true)
            }
        }

        SettingsGroup("المظهر · ظل المطفى") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(AppThemeMode.DARK, "داكن مطفى", Color(0xFF080A0E)),
                    Triple(AppThemeMode.AMOLED, "AMOLED", Color(0xFF000000)),
                    Triple(AppThemeMode.LIGHT, "فاتح", Color(0xFFF6F7F9)),
                ).forEach { (mode, title, swatch) ->
                    val selected = effectiveTheme == mode
                    Surface(
                        onClick = { vm.setThemeMode(mode) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.elevated else palette.background,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) palette.mint else palette.border,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(swatch)
                                    .border(1.dp, palette.border, RoundedCornerShape(7.dp)),
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) palette.text else palette.muted,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Honest accent hues matching each preset name; Night Amethyst (#8B5CF6) stays exclusive to Vault.
                listOf(
                    Triple(SirajAccentPreset.EMERALD, "تيل", Color(0xFF2DD4BF)),
                    Triple(SirajAccentPreset.AMBER, "عنبر", Color(0xFFF59E0B)),
                    Triple(SirajAccentPreset.COBALT, "أزرق", Color(0xFF3B82F6)),
                    Triple(SirajAccentPreset.ROSE, "قرمزي", Color(0xFFF43F5E)),
                ).forEach { (preset, label, color) ->
                    val active = state.accentPreset == preset
                    Surface(
                        onClick = { vm.setAccentPreset(preset) },
                        shape = RoundedCornerShape(11.dp),
                        color = if (active) palette.elevated else palette.background,
                        border = BorderStroke(1.2.dp, if (active) color else palette.border),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(RoundedCornerShape(3.5.dp))
                                    .background(color),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) palette.text else palette.muted,
                            )
                        }
                    }
                }
            }
        }

        SettingsGroup("الحساب والبيانات") {
            SirajSettingsRow(Icons.Rounded.Person, "الملف الشخصي وبطاقة QR", "الاسم والمعرّف ومشاركة رمز QR", onClick = onOpenProfile)
            HorizontalDivider(color = palette.border)
            SirajSettingsRow(
                Icons.Rounded.CloudDone,
                "الحساب السحابي والبريد الإلكتروني",
                if (cloudSignedIn) "متصل الآن · ${state.profile.email}" else "سجّل ببريدك الإلكتروني للمراسلة عبر الإنترنت",
                onClick = onOpenAccount,
                iconTint = palette.mint,
            )
            HorizontalDivider(color = palette.border)
            SirajSettingsRow(Icons.Rounded.Devices, "النسخ الاحتياطي والأجهزة", "حفظ واستعادة بياناتك وإعدادات الخادم", onClick = onOpenDataBackup)
        }

        SettingsGroup("الخصوصية والاتصال القريب") {
            SirajSettingsRow(Icons.Rounded.Security, "الخصوصية والأمان والحظر", "رمز الخزينة، الحظر، والبلاغات", onClick = onOpenPrivacy, iconTint = palette.mint)
            HorizontalDivider(color = palette.border)
            SirajSettingsRow(Icons.Rounded.Lock, "الخزينة الخاصة (المخفية)", "محادثاتك المقفلة برمز سري", onClick = onOpenVault, iconTint = palette.vaultAccent)
            HorizontalDivider(color = palette.border)
            SirajSettingsRow(Icons.Rounded.WifiTethering, "المراسلة القريبة بدون إنترنت", "تواصل مباشر مع الأجهزة على نفس Wi-Fi أو البلوتوث", onClick = onOpenLan, iconTint = palette.mint)
        }

        SettingsGroup("التفضيلات") {
            SettingsToggleRow(
                title = "إيصالات القراءة",
                subtitle = "إظهار حالة قراءة الرسائل",
                checked = state.readReceipts,
                onCheckedChange = { vm.setReadReceipts(it) },
            )
            HorizontalDivider(color = palette.border)
            SettingsToggleRow(
                title = "الإشعارات المحلية",
                subtitle = "تنبيه عند وصول الرسائل الجديدة",
                checked = state.notificationsEnabled,
                onCheckedChange = { vm.setNotificationsEnabled(it) },
            )
            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "منع التقاط الشاشة",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.text,
                    )
                    Text(
                        text = "مفعّل دائماً لحماية محادثاتك من اللقطات والتسجيل",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                }
                StatusChip(text = "مفعّل دائماً", mint = true)
            }
            HorizontalDivider(color = palette.border)
            SettingsToggleRow(
                title = "اتجاه الواجهة واللغة",
                subtitle = if (state.language == AppLanguage.ARABIC) "العربية" else "English",
                checked = state.language == AppLanguage.ARABIC,
                onCheckedChange = { vm.setLanguage(if (it) AppLanguage.ARABIC else AppLanguage.ENGLISH) },
            )
        }

        SettingsGroup("المكالمات وسجل الاتصالات (${state.callHistory.size})") {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = stunInput,
                    onValueChange = { stunInput = it; iceSaved = false },
                    label = { Text("خادم الاتصال الرئيسي") },
                    singleLine = true,
                    colors = sirajTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = turnInput,
                    onValueChange = { turnInput = it; iceSaved = false },
                    label = { Text("خادم الترحيل للشبكات المقيدة (اختياري)") },
                    placeholder = { Text("turn:your-relay-host:3478") },
                    singleLine = true,
                    colors = sirajTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (turnInput.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = turnUser,
                            onValueChange = { turnUser = it; iceSaved = false },
                            label = { Text("اسم المستخدم") },
                            singleLine = true,
                            colors = sirajTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = turnPass,
                            onValueChange = { turnPass = it; iceSaved = false },
                            label = { Text("كلمة المرور") },
                            singleLine = true,
                            colors = sirajTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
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
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (iceSaved) "تم حفظ إعدادات المكالمات ✓" else "حفظ إعدادات الاتصال")
                }

                if (state.callHistory.isNotEmpty()) {
                    HorizontalDivider(color = palette.border)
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
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.elevated)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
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
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.mint,
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "${strings.appName} · ${strings.splashTagline}",
            style = MaterialTheme.typography.bodySmall,
            color = palette.muted,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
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
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = palette.muted,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}
