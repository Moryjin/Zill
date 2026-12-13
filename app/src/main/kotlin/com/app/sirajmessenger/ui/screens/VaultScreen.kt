package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.SirajLiquidBackdrop
import com.app.sirajmessenger.ui.components.SirajStatusBanner
import com.app.sirajmessenger.ui.components.SirajTopBar
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.components.sirajTextFieldColors
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.SirajVaultAtmosphere

@Composable
fun VaultScreen(
    vm: SirajViewModel,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onGoPrivacy: () -> Unit,
) {
    // Exclusive Night Amethyst atmospheric shift so Private Vault isolation feels unmistakable.
    SirajVaultAtmosphere(active = true) {
        val palette = LocalSirajPalette.current
        val state by vm.state.collectAsState()
        val configured by vm.vaultConfigured.collectAsState()

        var pin by remember { mutableStateOf("") }
        var unlocked by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf("") }

        val hiddenChats = state.chats.filter { it.hidden }

        Box(modifier = Modifier.fillMaxSize()) {
            SirajLiquidBackdrop()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                SirajTopBar(
                    title = "الخزينة الخاصة",
                    onBack = onBack,
                    trailing = {
                        StatusChip(
                            text = if (unlocked) "مفتوحة" else "معزولة",
                            mint = false,
                        )
                    },
                )

                if (!configured) {
                    Box(modifier = Modifier.padding(18.dp)) {
                        LanternEmptyCard(
                            icon = Icons.Rounded.Lock,
                            title = "عيّن رمز الخزينة أولاً",
                            description = "لحماية محادثاتك المخفية داخل المساحة المعزولة، قم بتعيين رمز قفل خاص من إعدادات الخصوصية.",
                            actions = {
                                Button(
                                    onClick = onGoPrivacy,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primary,
                                        contentColor = palette.primaryInk,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                ) {
                                    Text("تعيين رمز القفل الآن", style = MaterialTheme.typography.titleMedium)
                                }
                            },
                        )
                    }
                } else if (!unlocked) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(palette.primarySoft)
                                    .border(1.dp, palette.primary.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.primary, modifier = Modifier.size(28.dp))
                            }
                            Text("أدخل رمز الخزينة الخاصة", style = MaterialTheme.typography.titleLarge, color = palette.text)
                            Text(
                                "المحادثات داخل الخزينة مخفية تماماً عن القائمة الرئيسية والبحث الشامل.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted,
                                textAlign = TextAlign.Center,
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                OutlinedTextField(
                                    value = pin,
                                    onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8); error = "" },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                                        textAlign = TextAlign.Center,
                                        letterSpacing = 8.sp,
                                    ),
                                    singleLine = true,
                                    colors = sirajTextFieldColors(),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (error.isNotBlank()) {
                                SirajStatusBanner(message = error, isError = true)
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
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primary,
                                    contentColor = palette.primaryInk,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                            ) {
                                Text("فتح الخزينة", style = MaterialTheme.typography.titleMedium)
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
                                        AvatarBadge(
                                            name = chat.name,
                                            colorHex = chat.avatarColorHex,
                                            size = 46.dp,
                                            ringColor = palette.primary.copy(alpha = 0.6f),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(chat.name, style = MaterialTheme.typography.titleMedium, color = palette.text)
                                            Text(chat.lastMessage, style = MaterialTheme.typography.bodySmall, color = palette.muted, maxLines = 1)
                                        }
                                        IconButton(onClick = { vm.setChatHidden(chat.id, false) }) {
                                            Icon(Icons.Rounded.Visibility, contentDescription = "إخراج من الخزينة", tint = palette.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
