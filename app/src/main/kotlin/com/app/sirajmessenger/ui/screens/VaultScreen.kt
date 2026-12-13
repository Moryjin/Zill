package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.SirajVaultAtmosphere
import com.app.sirajmessenger.ui.theme.tabular

@Composable
fun VaultScreen(
    vm: SirajViewModel,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onGoPrivacy: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // Exclusive Night Amethyst atmospheric shift so Private Vault isolation feels unmistakable.
    SirajVaultAtmosphere(active = true) {
        val palette = LocalSirajPalette.current
        val state by vm.state.collectAsState()
        val configured by vm.vaultConfigured.collectAsState()

        var pin by remember { mutableStateOf("") }
        var unlocked by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf("") }

        val hiddenChats = state.chats.filter { it.hidden }

        fun submitPin() {
            if (pin.length < 4) return
            val st = vm.vaultLockout.getStatus()
            if (st.locked) {
                error = "تم إيقاف المحاولات مؤقتاً — انتظر ${st.remainingSeconds} ثانية."
                return
            }
            if (vm.storage.verifyVaultPin(pin)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                vm.recordVaultUnlockSuccess()
                unlocked = true
                pin = ""
                error = ""
            } else {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val fail = vm.recordVaultUnlockFailure()
                pin = ""
                error = if (fail.locked) {
                    "تجاوزت المحاولات المسموحة. انتظر ${fail.remainingSeconds} ثانية."
                } else {
                    "رمز غير صحيح. المحاولات المتبقية: ${fail.attemptsLeft}"
                }
            }
        }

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
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        LanternEmptyCard(
                            icon = Icons.Rounded.Lock,
                            title = "عيّن رمز الخزينة أولاً",
                            description = "لحماية محادثاتك المخفية داخل المساحة المعزولة، قم بتعيين رمز قفل خاص من إعدادات الخصوصية.",
                            actions = {
                                Button(
                                    onClick = onGoPrivacy,
                                    shape = RoundedCornerShape(99.dp),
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
                    // Flagship Biometric-Style Night Amethyst Keypad (zero raw text box!)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(palette.primarySoft)
                                    .border(
                                        1.dp,
                                        Brush.verticalGradient(
                                            listOf(palette.accent.copy(alpha = 0.7f), palette.primary.copy(alpha = 0.2f)),
                                        ),
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent, modifier = Modifier.size(28.dp))
                            }
                            Text("أدخل رمز الخزينة", style = MaterialTheme.typography.headlineMedium, color = palette.text)
                            Text(
                                "مساحة معزولة ومخفية تماماً عن القائمة والبحث",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted,
                                textAlign = TextAlign.Center,
                            )

                            // Luminous PIN dots (4..8 digits)
                            val dotCount = maxOf(4, pin.length).coerceAtMost(8)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    modifier = Modifier.padding(top = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    repeat(dotCount) { idx ->
                                        val filled = idx < pin.length
                                        Box(
                                            modifier = Modifier
                                                .size(if (filled) 14.dp else 12.dp)
                                                .clip(CircleShape)
                                                .background(if (filled) palette.accent else Color.Transparent)
                                                .border(
                                                    width = 1.5.dp,
                                                    color = if (filled) palette.accent else palette.inputBorder,
                                                    shape = CircleShape,
                                                ),
                                        )
                                    }
                                }
                            }

                            if (error.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                SirajStatusBanner(message = error, isError = true)
                            }
                        }

                        // Tactile Circular Glass Numeric Keypad (always LTR standard phone layout)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(bottom = 12.dp),
                            ) {
                                listOf(
                                    listOf("1", "2", "3"),
                                    listOf("4", "5", "6"),
                                    listOf("7", "8", "9"),
                                ).forEach { rowDigits ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                        rowDigits.forEach { d ->
                                            VaultKeypadCircle(label = d) {
                                                if (pin.length < 8) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    pin += d
                                                    error = ""
                                                }
                                            }
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = pin.isNotEmpty()) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                pin = pin.dropLast(1)
                                                error = ""
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "حذف رقم",
                                            tint = if (pin.isNotEmpty()) palette.text else palette.muted.copy(alpha = 0.4f),
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    VaultKeypadCircle(label = "0") {
                                        if (pin.length < 8) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            pin += "0"
                                            error = ""
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .background(if (pin.length >= 4) palette.primary else palette.surface)
                                            .border(
                                                1.dp,
                                                if (pin.length >= 4) palette.accent else palette.border,
                                                CircleShape,
                                            )
                                            .clickable(enabled = pin.length >= 4) { submitPin() },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "فتح الخزينة",
                                            tint = if (pin.length >= 4) Color.White else palette.muted.copy(alpha = 0.45f),
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (hiddenChats.isEmpty()) {
                            item {
                                LanternEmptyCard(
                                    icon = Icons.Rounded.LockOpen,
                                    title = "لا توجد محادثات مخفية",
                                    description = "اسحب أي محادثة في القائمة الرئيسية أو اضغط عليها مطولاً لنقلها إلى الخزينة الخاصة.",
                                )
                            }
                        } else {
                            itemsIndexed(hiddenChats, key = { _, c -> c.id }) { idx, chat ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenChat(chat.id) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    AvatarBadge(
                                        name = chat.name,
                                        colorHex = chat.avatarColorHex,
                                        size = 50.dp,
                                        ringColor = palette.accent.copy(alpha = 0.65f),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(chat.name, style = MaterialTheme.typography.titleMedium, color = palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(chat.lastMessage.ifBlank { chat.handle }, style = MaterialTheme.typography.bodySmall, color = palette.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { vm.setChatHidden(chat.id, false) }) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = "إخراج من الخزينة", tint = palette.accent)
                                    }
                                }
                                if (idx < hiddenChats.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = palette.border,
                                        modifier = Modifier.padding(start = 78.dp, end = 16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultKeypadCircle(
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Box(
        modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(palette.surface.copy(alpha = 0.85f))
            .border(
                0.75.dp,
                Brush.verticalGradient(listOf(palette.accent.copy(alpha = 0.35f), palette.border)),
                CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.tabular(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = palette.text,
        )
    }
}
