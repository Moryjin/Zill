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
fun ProfileScreen(
    vm: SirajViewModel,
    onBack: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val state by vm.state.collectAsState()
    var name by remember(state.profile.name) { mutableStateOf(state.profile.name) }
    var handle by remember(state.profile.sirajId) { mutableStateOf(state.profile.sirajId) }
    var savedMsg by remember { mutableStateOf("") }

    val activeHandle = if (handle.isNotBlank()) "@${handle.trimStart('@')}" else "@siraj"
    val inviteUri = QrCodeUtils.buildHandleInviteUri(activeHandle)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (palette.isLiquidGlass) androidx.compose.ui.graphics.Color.Transparent else palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        SirajTopBar(title = "الملف الشخصي", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AvatarBadge(name = name.ifBlank { "سراج" }, colorHex = 0xFFD97706L, size = 86.dp)
            StatusChip(text = "المستوى ${state.profile.level} · ${state.profile.xp}/${state.profile.xpToNext} XP", mint = true)
            LinearProgressIndicator(
                progress = { (state.profile.xp.toFloat() / state.profile.xpToNext.coerceAtLeast(1)).coerceIn(0f, 1f) },
                color = palette.primary,
                trackColor = palette.elevated,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp)),
            )

            SirajQrShareCard(
                value = inviteUri,
                title = name.ifBlank { "حساب سراج" },
                subtitle = activeHandle,
                shareMessage = "أضفني على سراج عبر المعرّف $activeHandle\n$inviteUri",
                qrSize = 156.dp,
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; savedMsg = "" },
                        label = { Text("الاسم الظاهر") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it.lowercase().filter { c -> c.isLetterOrDigit() || c in "._-" }; savedMsg = "" },
                        label = { Text("معرّف سراج الإنجليزي") },
                        prefix = { Text("@", color = palette.primary) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (savedMsg.isNotBlank()) {
                        Text(savedMsg, color = palette.mint, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            if (name.trim().length >= 2 && isValidSirajId(handle)) {
                                vm.updateProfile(name, handle)
                                savedMsg = "تم حفظ ملفك الشخصي ومزامنته بنجاح."
                            } else {
                                savedMsg = "تحقق من الاسم ومعرّف سراج الإنجليزي."
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("حفظ التغييرات", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
