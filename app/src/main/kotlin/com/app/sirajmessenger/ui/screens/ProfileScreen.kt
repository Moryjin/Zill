package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.model.isValidSirajId
import com.app.sirajmessenger.data.qr.QrCodeUtils
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.SirajPrimaryButton
import com.app.sirajmessenger.ui.components.SirajQrShareCard
import com.app.sirajmessenger.ui.components.SirajStatusBanner
import com.app.sirajmessenger.ui.components.SirajTopBar
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.components.sirajTextFieldColors
import com.app.sirajmessenger.ui.theme.LocalSirajPalette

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
    var savedIsError by remember { mutableStateOf(false) }

    val activeHandle = if (handle.isNotBlank()) "@${handle.trimStart('@')}" else "@zill"
    val inviteUri = QrCodeUtils.buildHandleInviteUri(activeHandle)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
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
            AvatarBadge(
                name = name.ifBlank { "ظل" },
                colorHex = 0xFF1E293BL,
                size = 84.dp,
                ringColor = palette.mint.copy(alpha = 0.55f),
            )
            StatusChip(text = "المستوى ${state.profile.level} · ${state.profile.xp}/${state.profile.xpToNext} XP", mint = true)
            LinearProgressIndicator(
                progress = { (state.profile.xp.toFloat() / state.profile.xpToNext.coerceAtLeast(1)).coerceIn(0f, 1f) },
                color = palette.mint,
                trackColor = palette.elevated,
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
            )

            SirajQrShareCard(
                value = inviteUri,
                title = name.ifBlank { "حساب ظل" },
                subtitle = activeHandle,
                shareMessage = "أضفني على ظل عبر المعرّف $activeHandle\n$inviteUri",
                qrSize = 156.dp,
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; savedMsg = "" },
                        label = { Text("الاسم الظاهر") },
                        singleLine = true,
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = handle,
                            onValueChange = { handle = it.lowercase().filter { c -> c.isLetterOrDigit() || c in "._-" }; savedMsg = "" },
                            label = { Text("معرّف ظل الإنجليزي") },
                            prefix = { Text("@", color = palette.mint) },
                            singleLine = true,
                            colors = sirajTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (savedMsg.isNotBlank()) {
                        SirajStatusBanner(message = savedMsg, isError = savedIsError)
                    }
                    SirajPrimaryButton(
                        text = "حفظ التغييرات",
                        onClick = {
                            if (name.trim().length >= 2 && isValidSirajId(handle)) {
                                vm.updateProfile(name, handle)
                                savedIsError = false
                                savedMsg = "تم حفظ ملفك الشخصي ومزامنته بنجاح."
                            } else {
                                savedIsError = true
                                savedMsg = "تحقق من الاسم ومعرّف ظل الإنجليزي."
                            }
                        },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
