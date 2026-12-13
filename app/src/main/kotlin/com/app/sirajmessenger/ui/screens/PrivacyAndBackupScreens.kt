package com.app.sirajmessenger.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.local.BackupParseResult
import com.app.sirajmessenger.data.local.LocalBackupEngine
import com.app.sirajmessenger.data.model.isValidSirajId
import com.app.sirajmessenger.data.qr.QrCodeUtils
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.SirajQrShareCard
import com.app.sirajmessenger.ui.components.SirajTopBar
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.components.sirajTextFieldColors
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun PrivacyScreen(
    vm: SirajViewModel,
    onBack: () -> Unit,
    onOpenVault: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val state by vm.state.collectAsState()
    val configured by vm.vaultConfigured.collectAsState()
    val e2eePublished by vm.e2eePublished.collectAsState()
    val localFingerprint = remember(state.profile.sirajId) { vm.localIdentityShortFingerprint() }

    var pin by remember { mutableStateOf("") }
    var pinFeedback by remember { mutableStateOf("") }
    var blockInput by remember { mutableStateOf("") }
    var reportHandle by remember { mutableStateOf("") }
    var reportReason by remember { mutableStateOf("") }
    var reportFeedback by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        SirajTopBar(title = "الخصوصية والأمان", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.vaultAccent.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    StatusChip(text = if (configured) "القفل مفعّل" else "غير مفعّل", mint = configured)
                    Spacer(Modifier.height(10.dp))
                    Text("قفل الخزينة الخاصة", style = MaterialTheme.typography.titleLarge, color = palette.text)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8); pinFeedback = "" },
                        placeholder = { Text("4 إلى 8 أرقام") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                pinFeedback = if (vm.saveVaultPin(pin)) {
                                    pin = ""
                                    "تم حفظ رمز القفل وحماية الخزينة الخاصة بنجاح."
                                } else {
                                    "أدخل رمزاً رقمياً من 4 إلى 8 أرقام."
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.vaultAccent, contentColor = androidx.compose.ui.graphics.Color.White),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (configured) "تحديث الرمز" else "تفعيل القفل")
                        }
                        OutlinedButton(
                            onClick = onOpenVault,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.vaultAccent.copy(alpha = 0.5f)),
                        ) {
                            Text("فتح الخزينة", color = palette.vaultAccent)
                        }
                    }
                    if (pinFeedback.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(pinFeedback, color = palette.mint, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = palette.mint)
                        Text("حماية هوية جهازك", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    }
                    Text(
                        "مفاتيح التشفير الخاصة بك محفوظة بأمان داخل هذا الجهاز فقط ولا تغادره أبداً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                    Text(
                        "بصمة الجهاز: $localFingerprint",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.text,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusChip(
                            text = if (e2eePublished) "المفتاح العام منشور" else "محلي فقط",
                            mint = e2eePublished,
                        )
                        OutlinedButton(
                            onClick = { vm.publishLocalE2eeBundle() },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("تحديث ومزامنة المفتاح", color = palette.primary)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الردود الساخرة ضد السكرين شوت (100 رسالة) 😏", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    Text(
                        "حماية منع التقاط الشاشة مفعّلة دائماً على مستوى النظام (FLAG_SECURE). ويمكنك أيضاً معاينة الردود الساخرة الجاهزة أدناه.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                    OutlinedButton(
                        onClick = { vm.previewScreenshotRoast() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("جرّب رسالة ساخرة عشوائية الآن", color = palette.primary)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = palette.danger)
                        Text("الحسابات المحظورة (${state.blockedHandles.size})", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    }
                    OutlinedTextField(
                        value = blockInput,
                        onValueChange = { blockInput = it },
                        placeholder = { Text("@username") },
                        singleLine = true,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { if (vm.blockHandle(blockInput)) blockInput = "" },
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.danger),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("حظر وإخفاء فوري")
                    }
                    state.blockedHandles.forEach { blocked ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.elevated)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(blocked, style = MaterialTheme.typography.labelLarge, color = palette.text)
                            OutlinedButton(onClick = { vm.unblockHandle(blocked) }, shape = RoundedCornerShape(10.dp)) {
                                Text("إلغاء الحظر", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = palette.primary)
                        Text("توثيق بلاغ سلامة (${state.reports.size})", style = MaterialTheme.typography.titleMedium, color = palette.text)
                    }
                    OutlinedTextField(
                        value = reportHandle,
                        onValueChange = { reportHandle = it; reportFeedback = "" },
                        placeholder = { Text("معرّف الحساب @username") },
                        singleLine = true,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it; reportFeedback = "" },
                        placeholder = { Text("سبب البلاغ وتفاصيله") },
                        minLines = 2,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            if (vm.submitSafetyReport(reportHandle, reportReason)) {
                                reportHandle = ""
                                reportReason = ""
                                reportFeedback = "تم توثيق البلاغ محلياً مع الطابع الزمني."
                            } else {
                                reportFeedback = "أكمل المعرّف والسبب قبل الحفظ."
                            }
                        },
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("حفظ البلاغ")
                    }
                    if (reportFeedback.isNotBlank()) {
                        Text(reportFeedback, color = palette.mint, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun DataBackupScreen(
    vm: SirajViewModel,
    onBack: () -> Unit,
    onWiped: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val context = LocalContext.current
    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()
    val devices by vm.registeredDevices.collectAsState()
    val stats = LocalBackupEngine.computeStats(state)

    LaunchedEffect(cloudSignedIn) {
        if (cloudSignedIn) vm.registerAndRefreshDevices()
    }

    var feedback by remember { mutableStateOf("") }
    var customUrl by remember { mutableStateOf(vm.cloud.activeEndpoint().first) }
    var customKey by remember { mutableStateOf("") }
    var showCloudOverride by remember { mutableStateOf(false) }
    var wipePhrase by remember { mutableStateOf("") }

    var backupPassphrase by remember { mutableStateOf("") }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val payload = vm.exportBackupJson(backupPassphrase.takeIf { it.trim().length >= 6 })
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
            }
            val modeLabel = if (backupPassphrase.trim().length >= 6) "مشفّرة بكلمة مرور" else "نسخة عادية"
            feedback = "تم تصدير النسخة الاحتياطية ($modeLabel) بنجاح (${stats.chats} محادثة · ${stats.messages} رسالة)."
        }.onFailure {
            feedback = "تعذر حفظ الملف: ${it.message}"
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("ملف فارغ")
            when (val res = vm.restoreBackupJson(raw, backupPassphrase.takeIf { it.isNotBlank() })) {
                is BackupParseResult.Success ->
                    feedback = "تمت الاستعادة بنجاح (${res.stats.chats} محادثة · ${res.stats.messages} رسالة)."
                is BackupParseResult.NeedsPassphrase ->
                    feedback = "هذا الملف محمي بكلمة مرور (${res.stats.chats} محادثة). أدخل كلمة مرور النسخة أدناه ثم اختر الملف مجدداً."
                is BackupParseResult.Failure ->
                    feedback = res.error
            }
        }.onFailure {
            feedback = "تعذرت قراءة الملف: ${it.message}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        SirajTopBar(title = "الأجهزة والبيانات", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.nightCard,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.PhonelinkLock, contentDescription = null, tint = palette.primary)
                        Column {
                            Text("بياناتك محفوظة على جهازك", style = MaterialTheme.typography.titleMedium, color = palette.nightText)
                            Text("تخزين محلي سريع ونسخ احتياطي آمن وقتما تشاء", style = MaterialTheme.typography.bodySmall, color = palette.nightMuted)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("محادثات" to stats.chats, "رسائل" to stats.messages, "منشورات" to stats.posts).forEach { (lbl, num) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.surface.copy(alpha = 0.25f))
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("$num", style = MaterialTheme.typography.titleLarge, color = palette.primary)
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = palette.nightMuted)
                            }
                        }
                    }
                }
            }

            if (feedback.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.mintSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(feedback, color = palette.mint, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }

            OutlinedTextField(
                value = backupPassphrase,
                onValueChange = { backupPassphrase = it },
                label = { Text("كلمة مرور حماية النسخة (اختياري · 6 أحرف فأكثر)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = sirajTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    val suffix = if (backupPassphrase.trim().length >= 6) "encrypted" else "backup"
                    exportLauncher.launch("zill-$suffix-$stamp.json")
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(Icons.Rounded.FileDownload, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("تصدير نسخة احتياطية كاملة", style = MaterialTheme.typography.titleMedium)
            }

            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = palette.mint)
                Spacer(Modifier.width(8.dp))
                Text("استعادة من ملف نسخة احتياطية", color = palette.text, style = MaterialTheme.typography.titleMedium)
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("خادم المزامنة السحابية", style = MaterialTheme.typography.titleMedium, color = palette.text)
                        StatusChip(text = if (vm.cloud.isCustomEndpoint()) "خادم مخصص" else "سحابة ظل", mint = true)
                    }
                    Text(
                        if (vm.cloud.isCustomEndpoint()) vm.cloud.activeEndpoint().first else "متصل بسحابة ظل الافتراضية",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                    if (showCloudOverride) {
                        OutlinedTextField(
                            value = customUrl,
                            onValueChange = { customUrl = it },
                            label = { Text("رابط الخادم الخاص") },
                            singleLine = true,
                            colors = sirajTextFieldColors(),
                            shape = RoundedCornerShape(13.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = customKey,
                            onValueChange = { customKey = it },
                            label = { Text("مفتاح الوصول") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            colors = sirajTextFieldColors(),
                            shape = RoundedCornerShape(13.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    if (vm.saveCustomSupabase(customUrl, customKey)) {
                                        showCloudOverride = false
                                        customKey = ""
                                        feedback = "تم تفعيل الخادم المخصص بنجاح."
                                    } else {
                                        feedback = "تحقق من صحة رابط الخادم ومفتاح الوصول."
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                            ) {
                                Text("حفظ")
                            }
                            OutlinedButton(
                                onClick = {
                                    vm.resetSupabaseToDefault()
                                    customUrl = vm.cloud.activeEndpoint().first
                                    showCloudOverride = false
                                    feedback = "تمت العودة إلى سحابة ظل الافتراضية."
                                },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("الافتراضي", color = palette.text)
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showCloudOverride = true },
                            shape = RoundedCornerShape(13.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("استخدام خادم مخصص", color = palette.primary)
                        }
                    }
                }
            }

            if (cloudSignedIn) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Devices, contentDescription = null, tint = palette.primary)
                                Text("الأجهزة والجلسات النشطة", style = MaterialTheme.typography.titleMedium, color = palette.text)
                            }
                            StatusChip(text = "${devices.size.coerceAtLeast(1)} جهاز", mint = true)
                        }

                        devices.forEach { dev ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.elevated,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (dev.isCurrentDevice) "${dev.deviceName} (هذا الجهاز)" else dev.deviceName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.text,
                                        )
                                        Text(
                                            text = "v${dev.appVersion} · آخر نشاط: ${dev.lastSeenAtLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.muted,
                                        )
                                    }
                                    if (!dev.isCurrentDevice) {
                                        OutlinedButton(
                                            onClick = {
                                                vm.revokeRegisteredDevice(dev.deviceId)
                                                feedback = "تم إلغاء جلسة الجهاز ${dev.deviceName}."
                                            },
                                            border = BorderStroke(1.dp, palette.danger),
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text("إنهاء", color = palette.danger, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                vm.signOutAllCloudDevices()
                                feedback = "تم تسجيل الخروج من جميع الأجهزة النشطة."
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.primary),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("تسجيل الخروج من جميع الأجهزة", color = palette.primary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.dangerSoft,
                border = BorderStroke(1.dp, palette.danger),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = palette.danger)
                        Text("المسح المحلي الشامل (وضع الطوارئ)", style = MaterialTheme.typography.titleMedium, color = palette.danger)
                    }
                    Text(
                        "يمسح جميع المحادثات ورمز الخزينة وجلسة الحساب من هذا الجهاز نهائياً. للتأكيد اكتب: امسح ظل",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.text,
                    )
                    OutlinedTextField(
                        value = wipePhrase,
                        onValueChange = { wipePhrase = it },
                        placeholder = { Text("امسح ظل") },
                        singleLine = true,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        enabled = wipePhrase.trim() == "امسح ظل",
                        onClick = { vm.deleteAccountAndWipe(onWiped) },
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.danger),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("مسح الحساب والبيانات نهائياً الآن")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
