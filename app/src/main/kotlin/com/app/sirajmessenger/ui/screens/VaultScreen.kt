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
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun VaultScreen(
    vm: SirajViewModel,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onGoPrivacy: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val state by vm.state.collectAsState()
    val configured by vm.vaultConfigured.collectAsState()
    val e2eePublished by vm.e2eePublished.collectAsState()
    val localFingerprint = remember(state.profile.sirajId) { vm.localIdentityShortFingerprint() }

    var pin by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val hiddenChats = state.chats.filter { it.hidden }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (palette.isLiquidGlass) androidx.compose.ui.graphics.Color.Transparent else palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        SirajTopBar(title = "المساحة الخاصة", onBack = onBack)

        if (!configured) {
            Box(modifier = Modifier.padding(18.dp)) {
                LanternEmptyCard(
                    icon = Icons.Rounded.Lock,
                    title = "عيّن رمز القفل أولاً",
                    description = "لحماية محادثاتك المخفية، قم بتعيين رمز قفل خاص من إعدادات الخصوصية.",
                    actions = {
                        Button(
                            onClick = onGoPrivacy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("تعيين رمز القفل الآن")
                        }
                    },
                )
            }
        } else if (!unlocked) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.primaryInk, modifier = Modifier.size(30.dp))
                    }
                    Text("أدخل رمز المساحة الخاصة", style = MaterialTheme.typography.titleLarge, color = palette.text)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8); error = "" },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center, letterSpacing = 8.sp),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (error.isNotBlank()) {
                        Text(error, color = palette.danger, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                    Button(
                        onClick = {
                            val st = vm.vaultLockout.getStatus()
                            if (st.locked) {
                                error = "تم إيقاف المحاولات مؤقتاً — انتظر ${st.remainingSeconds} ثانية."
                                return@Button
                            }
                            if (vm.storage.verifyVaultPin(pin)) {
                                vm.recordVaultUnlockSuccess()
                                unlocked = true
                                pin = ""
                            } else {
                                val fail = vm.recordVaultUnlockFailure()
                                pin = ""
                                error = if (fail.locked) {
                                    "تجاوزت المحاولات المسموحة. انتظر ${fail.remainingSeconds} ثانية."
                                } else {
                                    "رمز غير صحيح. المحاولات المتبقية: ${fail.attemptsLeft}"
                                }
                            }
                        },
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Text("فتح المساحة", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (hiddenChats.isEmpty()) {
                    item {
                        LanternEmptyCard(
                            icon = Icons.Rounded.LockOpen,
                            title = "لا توجد محادثات مخفية",
                            description = "اضغط مطولاً على أي محادثة في الشاشة الرئيسية واختر «نقل إلى المساحة الخاصة».",
                        )
                    }
                } else {
                    items(hiddenChats, key = { it.id }) { chat ->
                        Surface(
                            onClick = { onOpenChat(chat.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AvatarBadge(name = chat.name, colorHex = chat.avatarColorHex, size = 46.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(chat.name, style = MaterialTheme.typography.titleMedium, color = palette.text)
                                    Text(chat.lastMessage, style = MaterialTheme.typography.bodySmall, color = palette.muted, maxLines = 1)
                                }
                                IconButton(onClick = { vm.setChatHidden(chat.id, false) }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = "إخراج", tint = palette.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
