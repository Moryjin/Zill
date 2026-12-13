package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.model.ChatMessage
import com.app.sirajmessenger.data.model.ChatThread
import com.app.sirajmessenger.data.model.SirajChatFolder
import com.app.sirajmessenger.data.model.SirajChatFolderFilter
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.SirajBottomSheetContainer
import com.app.sirajmessenger.ui.components.SirajBrandEmblem
import com.app.sirajmessenger.ui.components.SirajIconTile
import com.app.sirajmessenger.ui.components.SirajPrimaryButton
import com.app.sirajmessenger.ui.components.SirajSearchField
import com.app.sirajmessenger.ui.components.SirajSecondaryButton
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal fun isSameDay(aMs: Long, bMs: Long): Boolean {
    val calA = Calendar.getInstance().apply { timeInMillis = aMs }
    val calB = Calendar.getInstance().apply { timeInMillis = bMs }
    return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
        calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
}

internal fun shouldGroupMessages(first: ChatMessage?, second: ChatMessage?): Boolean {
    if (first == null || second == null) return false
    if (first.fromMe != second.fromMe) return false
    if (!isSameDay(first.createdAtMs, second.createdAtMs)) return false
    return kotlin.math.abs(second.createdAtMs - first.createdAtMs) <= 3 * 60_000L
}

internal fun formatDateHeader(
    timestampMs: Long,
    todayLabel: String,
    yesterdayLabel: String,
    nowMs: Long = System.currentTimeMillis(),
): String {
    if (isSameDay(timestampMs, nowMs)) return todayLabel
    val yesterday = nowMs - 24 * 60 * 60_000L
    if (isSameDay(timestampMs, yesterday)) return yesterdayLabel
    return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(timestampMs))
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatsScreen(
    vm: SirajViewModel,
    onOpenChat: (String) -> Unit,
    onOpenAddFriend: () -> Unit,
    onOpenLan: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()
    val syncing by vm.syncingInbox.collectAsState()
    val pendingOutbox by vm.pendingOutboxCount.collectAsState()

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }
    var sheetChat by remember { mutableStateOf<ChatThread?>(null) }
    var showCreateGroup by remember { mutableStateOf(false) }

    val blockedSet = remember(state.blockedHandles) { state.blockedHandles.map { it.lowercase() }.toSet() }
    val visibleChats = remember(state.chats, blockedSet, query, filter) {
        SirajChatFolderFilter.filter(
            chats = state.chats,
            folderId = filter,
            blockedHandlesLower = blockedSet,
            query = query,
        )
    }
    val unreadChatsCount = remember(state.chats, blockedSet) {
        state.chats.count { !it.hidden && it.handle.lowercase() !in blockedSet && it.unreadCount > 0 }
    }
    val groupChatsCount = remember(state.chats, blockedSet) {
        state.chats.count { !it.hidden && it.handle.lowercase() !in blockedSet && it.isGroup }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        SirajBrandEmblem(size = 36.dp)
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.text,
                                )
                                Surface(
                                    onClick = { if (cloudSignedIn) vm.syncCloudInbox() else onOpenAccount() },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (cloudSignedIn) palette.mintSoft else palette.elevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (cloudSignedIn) palette.mint.copy(alpha = 0.25f) else palette.border,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (syncing) Icons.Rounded.Sync else Icons.Rounded.CloudDone,
                                            contentDescription = null,
                                            tint = if (cloudSignedIn) palette.mint else palette.muted,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = if (cloudSignedIn) strings.cloudConnected else strings.standaloneMode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (cloudSignedIn) palette.mint else palette.muted,
                                        )
                                    }
                                }
                            }
                            if (state.profile.sirajId.isNotBlank()) {
                                Text(
                                    text = "\u2066@${state.profile.sirajId}\u2069",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted,
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        SirajIconTile(
                            icon = Icons.Rounded.Groups,
                            contentDescription = "إنشاء أو انضمام لمجموعة",
                            tint = palette.text,
                            onClick = { showCreateGroup = true },
                        )
                        SirajIconTile(
                            icon = Icons.Rounded.Search,
                            contentDescription = strings.searchGlobalTitle,
                            onClick = onOpenSearch,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(15.dp))
                                .clickable(onClick = onOpenProfile),
                        ) {
                            AvatarBadge(
                                name = state.profile.name.ifBlank { strings.appName },
                                colorHex = 0xFF1E293BL,
                                size = 46.dp,
                                ringColor = palette.border,
                            )
                        }
                    }
                }
            }

            if (pendingOutbox > 0) {
                item(key = "outbox-banner") {
                    Surface(
                        onClick = { vm.retryOfflineOutbox() },
                        shape = RoundedCornerShape(14.dp),
                        color = palette.mintSoft,
                        border = BorderStroke(1.dp, palette.mint.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = palette.mint, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${strings.outboxPending(pendingOutbox)} · ${strings.retryOutbox}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.mint,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item(key = "search-bar") {
                SirajSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = strings.searchPlaceholder,
                )
            }

            item(key = "quick-dock") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickDockTile(Icons.Rounded.PersonAdd, strings.quickAddFriend, palette.primary, Modifier.weight(1f), onOpenAddFriend)
                    QuickDockTile(Icons.Rounded.WifiTethering, strings.quickLan, palette.mint, Modifier.weight(1f), onOpenLan)
                    QuickDockTile(Icons.Rounded.Bookmark, strings.quickNotes, palette.accent, Modifier.weight(1f)) {
                        val notesId = vm.openSelfNotes()
                        onOpenChat(notesId)
                    }
                    QuickDockTile(Icons.Rounded.Lock, strings.quickVault, palette.vaultAccent, Modifier.weight(1f), onOpenVault)
                }
            }

            item(key = "filter-chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val folders = listOf(
                        SirajChatFolder.ALL.id to strings.filterAll,
                        SirajChatFolder.UNREAD.id to if (unreadChatsCount > 0) "${strings.filterUnread} ($unreadChatsCount)" else strings.filterUnread,
                        SirajChatFolder.GROUPS.id to if (groupChatsCount > 0) "المجموعات ($groupChatsCount)" else "المجموعات",
                        SirajChatFolder.MUTED.id to strings.filterMuted,
                    )
                    items(folders, key = { it.first }) { (id, lbl) ->
                        val active = filter == id
                        Surface(
                            onClick = { filter = id },
                            shape = RoundedCornerShape(99.dp),
                            color = if (active) palette.primary else palette.surface,
                            border = if (active) null else BorderStroke(1.dp, palette.border),
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) palette.primaryInk else palette.muted,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            if (visibleChats.isEmpty()) {
                item(key = "empty-chats") {
                    LanternEmptyCard(
                        icon = Icons.Rounded.Forum,
                        title = strings.noChatsTitle,
                        description = strings.noChatsDesc,
                        actions = {
                            SirajPrimaryButton(
                                text = strings.startChatCta,
                                icon = Icons.Rounded.PersonAdd,
                                onClick = onOpenAddFriend,
                            )
                            SirajSecondaryButton(
                                text = strings.openNotesCta,
                                icon = Icons.Rounded.Bookmark,
                                onClick = {
                                    val notesId = vm.openSelfNotes()
                                    onOpenChat(notesId)
                                },
                            )
                        },
                    )
                }
            } else {
                items(visibleChats, key = { it.id }) { chat ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .combinedClickable(
                                onClick = {
                                    vm.markChatRead(chat.id)
                                    onOpenChat(chat.id)
                                },
                                onLongClick = { sheetChat = chat },
                            ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AvatarBadge(
                                name = chat.name,
                                colorHex = chat.avatarColorHex,
                                size = 48.dp,
                                showStatusDot = chat.isCloud,
                                statusDotColor = palette.mint,
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(
                                        text = chat.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (chat.verified) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.mint, modifier = Modifier.size(15.dp))
                                    }
                                    if (chat.muted) {
                                        Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = palette.muted, modifier = Modifier.size(14.dp))
                                    }
                                }
                                if (chat.draftText.isNotBlank()) {
                                    Text(
                                        text = "${strings.draftPrefix}${chat.draftText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mint,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                } else {
                                    Text(
                                        text = chat.lastMessage.ifBlank { chat.handle },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = chat.updatedAtLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (chat.unreadCount > 0) palette.mint else palette.muted,
                                )
                                if (chat.unreadCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(palette.mint)
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString(),
                                            color = Color(0xFF04201C),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenAddFriend,
            containerColor = palette.primary,
            contentColor = palette.primaryInk,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp),
        ) {
            Icon(Icons.Rounded.PersonAdd, contentDescription = strings.quickAddFriend)
        }
    }

    sheetChat?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { sheetChat = null },
            containerColor = palette.surface,
        ) {
            SirajBottomSheetContainer {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(target.name, style = MaterialTheme.typography.titleLarge, color = palette.text)
                    Text(target.handle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
                }
                HorizontalDivider(color = palette.border)
                SheetActionRow(
                    icon = if (target.muted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    title = if (target.muted) strings.unmuteChat else strings.muteChat,
                ) {
                    vm.setChatMuted(target.id, !target.muted)
                    sheetChat = null
                }
                SheetActionRow(
                    icon = Icons.Rounded.Lock,
                    title = if (target.hidden) strings.removeFromVault else strings.moveToVault,
                    tint = palette.vaultAccent,
                ) {
                    vm.setChatHidden(target.id, !target.hidden)
                    sheetChat = null
                }
                SheetActionRow(
                    icon = Icons.Rounded.Delete,
                    title = strings.deleteChat,
                    tint = palette.danger,
                ) {
                    vm.deleteChat(target.id)
                    sheetChat = null
                }
            }
        }
    }

    if (showCreateGroup) {
        CreateOrJoinGroupSheet(
            vm = vm,
            onDismiss = { showCreateGroup = false },
            onGroupReady = { id -> onOpenChat(id) },
        )
    }
}

@Composable
private fun QuickDockTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.elevated)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun SheetActionRow(
    icon: ImageVector,
    title: String,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val color = tint ?: palette.text
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = color)
    }
}
