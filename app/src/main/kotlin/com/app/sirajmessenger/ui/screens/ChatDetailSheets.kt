package com.app.sirajmessenger.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.model.ChatMessage
import com.app.sirajmessenger.data.model.ChatThread
import com.app.sirajmessenger.data.model.SafetyNumberInfo
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.SirajBottomSheetContainer
import com.app.sirajmessenger.ui.components.SirajQrShareCard
import com.app.sirajmessenger.ui.components.SirajStatusBanner
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings

private val QUICK_REACTIONS = listOf("❤️", "👍", "✨", "😂", "🔥", "🤲")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatMessageActionsSheet(
    vm: SirajViewModel,
    chatId: String,
    msg: ChatMessage,
    onDismiss: () -> Unit,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onForward: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
    ) {
        SirajBottomSheetContainer {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                QUICK_REACTIONS.forEach { emoji ->
                    Surface(
                        onClick = {
                            vm.toggleReaction(chatId, msg.id, emoji)
                            onDismiss()
                        },
                        shape = CircleShape,
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(emoji, fontSize = 19.sp)
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.border)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SheetActionRow(Icons.AutoMirrored.Rounded.Reply, strings.actionReply, onClick = onReply)
                if (msg.fromMe) {
                    SheetActionRow(Icons.Rounded.Edit, strings.actionEdit, onClick = onEdit)
                }
                SheetActionRow(Icons.AutoMirrored.Rounded.Forward, strings.actionForward, onClick = onForward)
                SheetActionRow(Icons.Rounded.ContentCopy, strings.actionCopy) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Zill Message", msg.text))
                    onDismiss()
                }
                SheetActionRow(
                    icon = Icons.Rounded.PushPin,
                    title = if (msg.pinned) strings.actionUnpin else strings.actionPin,
                ) {
                    vm.toggleMessagePinned(chatId, msg.id)
                    onDismiss()
                }
                SheetActionRow(
                    icon = if (msg.saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    title = if (msg.saved) strings.actionUnsave else strings.actionSave,
                ) {
                    vm.toggleMessageSaved(chatId, msg.id)
                    onDismiss()
                }
                SheetActionRow(
                    icon = Icons.Rounded.Delete,
                    title = strings.actionDelete,
                    tint = palette.danger,
                ) {
                    vm.deleteMessage(chatId, msg.id)
                    onDismiss()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatForwardSheet(
    vm: SirajViewModel,
    chatId: String,
    allChats: List<ChatThread>,
    msgToForward: ChatMessage,
    onDismiss: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val destinations = allChats.filter { it.id != chatId }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
    ) {
        SirajBottomSheetContainer {
            Text(strings.forwardSheetTitle, style = MaterialTheme.typography.titleMedium, color = palette.text)
            if (destinations.isEmpty()) {
                SirajStatusBanner(message = strings.openNotesCta)
                TextButton(
                    onClick = {
                        val notesId = vm.openSelfNotes()
                        vm.forwardMessage(chatId, msgToForward.id, notesId)
                        onDismiss()
                    },
                ) {
                    Text(strings.openNotesCta, color = palette.mint)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    destinations.forEach { dest ->
                        Surface(
                            onClick = {
                                vm.forwardMessage(chatId, msgToForward.id, dest.id)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.elevated,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AvatarBadge(name = dest.name, colorHex = dest.avatarColorHex, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dest.name, style = MaterialTheme.typography.titleMedium, color = palette.text)
                                    Text(dest.handle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatToolsSheet(
    vm: SirajViewModel,
    chat: ChatThread,
    onDismiss: () -> Unit,
    onOpenGroupMgmt: () -> Unit,
    onOpenSafety: () -> Unit,
    onDeleted: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
    ) {
        SirajBottomSheetContainer {
            Text(strings.chatToolsTitle, style = MaterialTheme.typography.titleLarge, color = palette.text)
            HorizontalDivider(color = palette.border)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (chat.isGroup && chat.groupInfo != null) {
                    SheetActionRow(
                        icon = Icons.Rounded.Groups,
                        title = "إدارة المجموعة والأعضاء",
                        tint = palette.primary,
                        onClick = onOpenGroupMgmt,
                    )
                }
                SheetActionRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "رقم الأمان والتحقق",
                    tint = palette.mint,
                    onClick = onOpenSafety,
                )
                SheetActionRow(
                    icon = Icons.Rounded.Timer,
                    title = if (chat.disappearingSeconds == null) strings.disappearing24h else strings.disappearingOff,
                ) {
                    vm.setChatDisappearing24h(chat.id, chat.disappearingSeconds == null)
                    onDismiss()
                }
                SheetActionRow(
                    icon = Icons.Rounded.Lock,
                    title = if (chat.hidden) strings.removeFromVault else strings.moveToVault,
                    tint = palette.vaultAccent,
                ) {
                    vm.setChatHidden(chat.id, !chat.hidden)
                    onDismiss()
                }
                SheetActionRow(
                    icon = if (chat.muted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    title = if (chat.muted) strings.unmuteChat else strings.muteChat,
                ) {
                    vm.setChatMuted(chat.id, !chat.muted)
                    onDismiss()
                }
                SheetActionRow(
                    icon = Icons.Rounded.Delete,
                    title = strings.deleteChat,
                    tint = palette.danger,
                ) {
                    vm.deleteChat(chat.id)
                    onDeleted()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatSafetyNumberSheet(
    vm: SirajViewModel,
    chat: ChatThread,
    loading: Boolean,
    safetyInfo: SafetyNumberInfo?,
    onUpdateSafetyInfo: (SafetyNumberInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
    ) {
        SirajBottomSheetContainer {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("التحقق من رقم الأمان", style = MaterialTheme.typography.titleLarge, color = palette.text)
                Text(
                    "قارن هذا الرقم مع صديقك للتأكد من أن محادثتكما مشفّرة بين جهازيكما فقط.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    textAlign = TextAlign.Center,
                )
                if (loading) {
                    CircularProgressIndicator(color = palette.mint, modifier = Modifier.padding(24.dp))
                } else {
                    val info = safetyInfo
                    if (info == null) {
                        SirajStatusBanner(
                            message = "الطرف الآخر (${chat.handle}) لم يفعّل مفاتيح التشفير المتقدم على جهازه بعد.",
                            isError = false,
                        )
                        Text(
                            "بصمة جهازك المحلية: ${vm.localIdentityShortFingerprint()}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = palette.text,
                        )
                    } else {
                        if (info.keyChangedWarning) {
                            SirajStatusBanner(
                                message = "تحذير أمني: تغيّر مفتاح هوية ${info.peerHandle} منذ آخر تحقق! تأكد منه عبر قناة مباشرة قبل المتابعة.",
                                isError = true,
                            )
                        } else if (info.peerVerified) {
                            SirajStatusBanner(
                                message = "تم التحقق من تطابق رقم الأمان مع ${info.peerHandle}.",
                                isError = false,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.elevated,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    info.groups.chunked(4).forEach { rowGroups ->
                                        Text(
                                            text = rowGroups.joinToString("   "),
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = palette.text,
                                        )
                                    }
                                }
                            }
                        }
                        SirajQrShareCard(
                            value = info.qrPayload,
                            title = "رمز التحقق مع ${info.peerHandle}",
                            subtitle = "قارن الأرقام الـ 60 أو امسح الرمز وجهاً لوجه",
                            shareMessage = "رقم أمان ظل مع ${info.peerHandle}: ${info.formatted60Digits}",
                            qrSize = 136.dp,
                        )
                        Button(
                            onClick = {
                                vm.markPeerSafetyNumberVerified(info.peerHandle, info.formatted60Digits)
                                onUpdateSafetyInfo(info.copy(peerVerified = true, keyChangedWarning = false))
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (info.peerVerified) palette.mint else palette.primary,
                                contentColor = palette.primaryInk,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (info.peerVerified) "الهوية موثّقة ✓" else "تأكيد تطابق الرقم وتوثيق الهوية")
                        }
                    }
                }
            }
        }
    }
}
