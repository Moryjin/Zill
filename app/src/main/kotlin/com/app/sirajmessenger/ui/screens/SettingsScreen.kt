package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.calls.SirajCallEngine
import com.app.sirajmessenger.data.model.AppLanguage
import com.app.sirajmessenger.data.model.AppThemeMode
import com.app.sirajmessenger.data.model.CallType
import com.app.sirajmessenger.data.model.CommunityPost
import com.app.sirajmessenger.data.model.IceServerConfig
import com.app.sirajmessenger.data.model.PostAudience
import com.app.sirajmessenger.data.model.SirajAccentPreset
import com.app.sirajmessenger.data.model.SocialStory
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.theme.LocalSirajPalette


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
    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()
    var stunInput by remember(state.iceServerConfig.stunUrl) { mutableStateOf(state.iceServerConfig.stunUrl) }
    var turnInput by remember(state.iceServerConfig.turnUrl) { mutableStateOf(state.iceServerConfig.turnUrl) }
    var turnUser by remember(state.iceServerConfig.turnUsername) { mutableStateOf(state.iceServerConfig.turnUsername) }
    var turnPass by remember(state.iceServerConfig.turnCredential) { mutableStateOf(state.iceServerConfig.turnCredential) }
    var iceSaved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (palette.isLiquidGlass) Color.Transparent else palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Text("مركز التحكم", style = MaterialTheme.typography.labelSmall, color = palette.primary)
            Text("الإعدادات", style = MaterialTheme.typography.headlineLarge, color = palette.text)
        }

        Surface(
            onClick = onOpenProfile,
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AvatarBadge(name = state.profile.name.ifBlank { "سراج" }, colorHex = 0xFFD97706L, size = 54.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.profile.name.ifBlank { "حساب سراج" }, style = MaterialTheme.typography.titleMedium, color = palette.text)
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

        SettingsGroup("المظهر · زجاج سائل وهوية الفانوس") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(AppThemeMode.LIQUID_GLASS_DARK, "زجاج سائل مظلم", Color(0xFF0B142A)),
                    Triple(AppThemeMode.LIQUID_GLASS_LIGHT, "زجاج سائل نهاري", Color(0xFFE8F1FC)),
                ).forEach { (mode, title, swatch) ->
                    val selected = state.themeMode == mode
                    Surface(
                        onClick = { vm.setThemeMode(mode) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) palette.primarySoft else palette.elevated,
                        border = BorderStroke(1.6.dp, if (selected) palette.primary else palette.border),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(swatch),
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) palette.primary else palette.text,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(AppThemeMode.LIGHT, "فاتح", Color(0xFFF8F5EE)),
                    Triple(AppThemeMode.DARK, "داكن", Color(0xFF0C1020)),
                    Triple(AppThemeMode.AMOLED, "AMOLED", Color(0xFF000000)),
                ).forEach { (mode, title, swatch) ->
                    val selected = state.themeMode == mode
                    Surface(
                        onClick = { vm.setThemeMode(mode) },
                        shape = RoundedCornerShape(15.dp),
                        color = if (selected) palette.primarySoft else palette.elevated,
                        border = BorderStroke(1.5.dp, if (selected) palette.primary else palette.border),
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
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(swatch),
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) palette.primary else palette.text,
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(SirajAccentPreset.AMBER, "فانوس", Color(0xFFF59E0B)),
                    Triple(SirajAccentPreset.EMERALD, "واحة", Color(0xFF14B8A6)),
                    Triple(SirajAccentPreset.COBALT, "سماء", Color(0xFF3B82F6)),
                    Triple(SirajAccentPreset.ROSE, "ياقوت", Color(0xFFF43F5E)),
                ).forEach { (preset, label, color) ->
                    val active = state.accentPreset == preset
                    Surface(
                        onClick = { vm.setAccentPreset(preset) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) palette.primarySoft else palette.elevated,
                        border = BorderStroke(1.2.dp, if (active) palette.primary else palette.border),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(color),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) palette.primary else palette.text,
                            )
                        }
                    }
                }
            }
        }

        SettingsGroup("الحساب والبيانات") {
            SettingsTile(Icons.Rounded.Person, "الملف الشخصي وبطاقة QR", "الاسم والمعرّف ومشاركة رمز QR", onClick = onOpenProfile)
            HorizontalDivider(color = palette.border)
            SettingsTile(
                Icons.Rounded.CloudDone,
                "الحساب السحابي والبريد الإلكتروني",
                if (cloudSignedIn) "متصل الآن · ${state.profile.email}" else "سجّل ببريدك الإلكتروني للمراسلة عبر الإنترنت",
                onClick = onOpenAccount,
            )
            HorizontalDivider(color = palette.border)
            SettingsTile(Icons.Rounded.Devices, "النسخ الاحتياطي والأجهزة", "حفظ واستعادة بياناتك وإعدادات الخادم", onClick = onOpenDataBackup)
        }

        SettingsGroup("الخصوصية والاتصال القريب") {
            SettingsTile(Icons.Rounded.Security, "الخصوصية والأمان والحظر", "رمز المساحة الخاصة، الحظر، والبلاغات", onClick = onOpenPrivacy)
            HorizontalDivider(color = palette.border)
            SettingsTile(Icons.Rounded.Lock, "المساحة الخاصة (المخفية)", "محادثاتك المقفلة برمز سري", onClick = onOpenVault)
            HorizontalDivider(color = palette.border)
            SettingsTile(Icons.Rounded.WifiTethering, "المراسلة القريبة بدون إنترنت", "تواصل مباشر مع الأجهزة على نفس Wi-Fi أو البلوتوث", onClick = onOpenLan)
        }

        SettingsGroup("التفضيلات") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("إيصالات القراءة", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    Text("إظهار حالة قراءة الرسائل", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                }
                Switch(
                    checked = state.readReceipts,
                    onCheckedChange = { vm.setReadReceipts(it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
                )
            }
            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("الإشعارات المحلية", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    Text("تنبيه عند وصول الرسائل الجديدة", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                }
                Switch(
                    checked = state.notificationsEnabled,
                    onCheckedChange = { vm.setNotificationsEnabled(it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
                )
            }
            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("منع التقاط الشاشة", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    Text("حماية محادثاتك من لقطات الشاشة وتسجيلها", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                }
                Switch(
                    checked = state.screenshotProtectionEnabled,
                    onCheckedChange = { vm.setScreenshotProtection(it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
                )
            }
            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("اتجاه الواجهة واللغة", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    Text(
                        if (state.language == AppLanguage.ARABIC) "العربية" else "English",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                }
                Switch(
                    checked = state.language == AppLanguage.ARABIC,
                    onCheckedChange = { vm.setLanguage(if (it) AppLanguage.ARABIC else AppLanguage.ENGLISH) },
                    colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
                )
            }
        }

        // Milestone 11: Call Network Settings & Call History
        SettingsGroup("المكالمات وسجل الاتصالات (${state.callHistory.size})") {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = stunInput,
                    onValueChange = { stunInput = it; iceSaved = false },
                    label = { Text("خادم الاتصال الرئيسي") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = turnInput,
                    onValueChange = { turnInput = it; iceSaved = false },
                    label = { Text("خادم الترحيل للشبكات المقيدة (اختياري)") },
                    placeholder = { Text("turn:your-relay-host:3478") },
                    singleLine = true,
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = turnPass,
                            onValueChange = { turnPass = it; iceSaved = false },
                            label = { Text("كلمة المرور") },
                            singleLine = true,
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
                                color = palette.primary,
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "سراج · مراسلة عربية خاصة وآمنة",
            style = MaterialTheme.typography.bodySmall,
            color = palette.muted,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    val palette = LocalSirajPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = palette.muted)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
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
                .clip(RoundedCornerShape(12.dp))
                .background(palette.primarySoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.text)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.muted)
    }
}
