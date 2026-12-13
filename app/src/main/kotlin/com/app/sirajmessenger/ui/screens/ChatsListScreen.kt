package com.app.sirajmessenger.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.app.sirajmessenger.ui.components.SirajChatListSkeleton
import com.app.sirajmessenger.ui.components.SirajIconTile
import com.app.sirajmessenger.ui.components.SirajMotion
import com.app.sirajmessenger.ui.components.SirajPrimaryButton
import com.app.sirajmessenger.ui.components.SirajSearchField
import com.app.sirajmessenger.ui.components.SirajSecondaryButton
import com.app.sirajmessenger.ui.components.SirajTypingDots
import com.app.sirajmessenger.ui.theme.LocalReduceMotion
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import com.app.sirajmessenger.ui.theme.tabular
import kotlinx.coroutines.launch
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
    val reduceMotion = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()
    val syncing by vm.syncingInbox.collectAsState()
    val pendingOutbox by vm.pendingOutboxCount.collectAsState()
    val peerTypingChatId by vm.peerTypingChatId.collectAsState()

    var query by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(SirajChatFolder.ALL.id) }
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
        Column(modifier = Modifier.fillMaxSize()) {
            // Airy Telegram/Signal-style matte header (zero boxed containers)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (cloudSignedIn) vm.syncCloudInbox() else onOpenAccount()
                        }
                        .padding(vertical = 2.dp),
                ) {
                    SirajBrandEmblem(size = 32.dp)
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.text,
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (cloudSignedIn) palette.mint else palette.muted.copy(alpha = 0.45f))
                                    .semantics {
                                        contentDescription = if (cloudSignedIn) strings.cloudConnected else strings.standaloneMode
                                    },
                            )
                        }
                        val subLine = if (state.profile.sirajId.isNotBlank()) {
                            "\u2066@${state.profile.sirajId}\u2069 · ${if (cloudSignedIn) strings.cloudConnected else strings.standaloneMode}"
                        } else {
                            if (cloudSignedIn) strings.cloudConnected else strings.standaloneMode
                        }
                        Text(
                            text = subLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (cloudSignedIn) palette.mint else palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SirajIconTile(
                        icon = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = strings.searchGlobalTitle,
                        tint = if (searchExpanded) palette.mint else palette.text,
                        onClick = {
                            if (searchExpanded) {
                                query = ""
                                searchExpanded = false
                            } else {
                                searchExpanded = true
                            }
                        },
                    )
                    SirajIconTile(
                        icon = Icons.Rounded.Lock,
                        contentDescription = strings.quickVault,
                        tint = palette.vaultAccent,
                        onClick = onOpenVault,
                    )
                    SirajIconTile(
                        icon = Icons.Rounded.Groups,
                        contentDescription = "إنشاء أو انضمام لمجموعة",
                        tint = palette.text,
                        onClick = { showCreateGroup = true },
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenProfile)
                            .semantics { contentDescription = "الملف الشخصي" },
                    ) {
                        AvatarBadge(
                            name = state.profile.name.ifBlank { strings.appName },
                            colorHex = 0xFF1E293BL,
                            size = 36.dp,
                            ringColor = palette.border,
                        )
                    }
                }
            }

            // Collapsible matte search pill (expands cleanly on demand)
            AnimatedVisibility(
                visible = searchExpanded,
                enter = if (reduceMotion) fadeIn(tween(1)) else fadeIn(tween(160, easing = SirajMotion.EaseOut)) + expandVertically(tween(180, easing = SirajMotion.EaseOut)),
                exit = if (reduceMotion) fadeOut(tween(1)) else fadeOut(tween(120, easing = SirajMotion.EaseOut)) + shrinkVertically(tween(150, easing = SirajMotion.EaseOut)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SirajSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = strings.searchPlaceholder,
                        modifier = Modifier.weight(1f),
                    )
                    SirajIconTile(
                        icon = Icons.Rounded.TravelExplore,
                        contentDescription = strings.searchGlobalTitle,
                        tint = palette.mint,
                        onClick = onOpenSearch,
                    )
                }
            }

            // Horizontal filter & quick-jump capsules (single sleek row, no 4-box dock)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                item(key = "filter-all") {
                    FilterCapsule(
                        label = strings.filterAll,
                        selected = filter == SirajChatFolder.ALL.id,
                        onClick = { filter = SirajChatFolder.ALL.id },
                    )
                }
                item(key = "filter-unread") {
                    FilterCapsule(
                        label = if (unreadChatsCount > 0) "${strings.filterUnread} ($unreadChatsCount)" else strings.filterUnread,
                        selected = filter == SirajChatFolder.UNREAD.id,
                        onClick = { filter = SirajChatFolder.UNREAD.id },
                    )
                }
                item(key = "filter-groups") {
                    FilterCapsule(
                        label = if (groupChatsCount > 0) "المجموعات ($groupChatsCount)" else "المجموعات",
                        selected = filter == SirajChatFolder.GROUPS.id,
                        onClick = { filter = SirajChatFolder.GROUPS.id },
                    )
                }
                item(key = "jump-lan") {
                    FilterCapsule(
                        label = strings.quickLan,
                        selected = false,
                        leadingIcon = Icons.Rounded.WifiTethering,
                        accentTint = palette.mint,
                        onClick = onOpenLan,
                    )
                }
                item(key = "jump-notes") {
                    FilterCapsule(
                        label = strings.quickNotes,
                        selected = false,
                        leadingIcon = Icons.Rounded.Bookmark,
                        accentTint = palette.accent,
                        onClick = {
                            val notesId = vm.openSelfNotes()
                            onOpenChat(notesId)
                        },
                    )
                }
                item(key = "filter-muted") {
                    FilterCapsule(
                        label = strings.filterMuted,
                        selected = filter == SirajChatFolder.MUTED.id,
                        onClick = { filter = SirajChatFolder.MUTED.id },
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = palette.border)

            LazyColumn(
                contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (pendingOutbox > 0) {
                    item(key = "outbox-banner", contentType = "outbox") {
                        Surface(
                            onClick = { vm.retryOfflineOutbox() },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.mintSoft,
                            border = BorderStroke(1.dp, palette.mint.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = palette.mint, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${strings.outboxPending(pendingOutbox)} · ${strings.retryOutbox}",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = palette.mint,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                when {
                    syncing && state.chats.isEmpty() -> {
                        item(key = "loading-skeleton", contentType = "skeleton") {
                            SirajChatListSkeleton(count = 7)
                        }
                    }
                    visibleChats.isEmpty() -> {
                        item(key = "empty-chats", contentType = "empty") {
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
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
                        }
                    }
                    else -> {
                        itemsIndexed(
                            items = visibleChats,
                            key = { _, chat -> chat.id },
                            contentType = { _, _ -> "chat_row" },
                        ) { index, chat ->
                            val isTypingHere = peerTypingChatId == chat.id
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { targetValue ->
                                    when (targetValue) {
                                        SwipeToDismissBoxValue.StartToEnd -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            val newMuted = !chat.muted
                                            vm.setChatMuted(chat.id, newMuted)
                                            scope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(
                                                    message = if (newMuted) "تم كتم ${chat.name}" else "تم تفعيل إشعارات ${chat.name}",
                                                    duration = SnackbarDuration.Short,
                                                )
                                            }
                                            false
                                        }
                                        SwipeToDismissBoxValue.EndToStart -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.setChatHidden(chat.id, true)
                                            scope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                val res = snackbarHostState.showSnackbar(
                                                    message = "نُقلت «${chat.name}» إلى الخزينة الخاصة",
                                                    actionLabel = "تراجع",
                                                    duration = SnackbarDuration.Short,
                                                )
                                                if (res == SnackbarResult.ActionPerformed) {
                                                    vm.setChatHidden(chat.id, false)
                                                }
                                            }
                                            false
                                        }
                                        SwipeToDismissBoxValue.Settled -> false
                                    }
                                },
                            )

                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    val dir = dismissState.dismissDirection
                                    val bgColor = when (dir) {
                                        SwipeToDismissBoxValue.StartToEnd -> palette.elevated
                                        SwipeToDismissBoxValue.EndToStart -> palette.vaultAccentSoft
                                        SwipeToDismissBoxValue.Settled -> Color.Transparent
                                    }
                                    val align = if (dir == SwipeToDismissBoxValue.EndToStart) {
                                        Alignment.CenterEnd
                                    } else {
                                        Alignment.CenterStart
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(bgColor)
                                            .padding(horizontal = 24.dp),
                                        contentAlignment = align,
                                    ) {
                                        when (dir) {
                                            SwipeToDismissBoxValue.StartToEnd -> {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = if (chat.muted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                                        contentDescription = null,
                                                        tint = palette.text,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                    Text(
                                                        text = if (chat.muted) strings.unmuteChat else strings.muteChat,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = palette.text,
                                                    )
                                                }
                                            }
                                            SwipeToDismissBoxValue.EndToStart -> {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Text(
                                                        text = strings.moveToVault,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = palette.vaultAccent,
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lock,
                                                        contentDescription = null,
                                                        tint = palette.vaultAccent,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                }
                                            }
                                            SwipeToDismissBoxValue.Settled -> Unit
                                        }
                                    }
                                },
                            ) {
                                FlatChatRow(
                                    chat = chat,
                                    isPeerTyping = isTypingHere,
                                    draftPrefix = strings.draftPrefix,
                                    onClick = {
                                        vm.markChatRead(chat.id)
                                        onOpenChat(chat.id)
                                    },
                                    onLongClick = { sheetChat = chat },
                                )
                            }

                            if (index < visibleChats.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = palette.border.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(start = 80.dp, end = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 84.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = palette.elevated,
                contentColor = palette.text,
                actionColor = palette.mint,
                shape = RoundedCornerShape(14.dp),
            )
        }

        FloatingActionButton(
            onClick = onOpenAddFriend,
            containerColor = palette.primary,
            contentColor = palette.primaryInk,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .size(56.dp),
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FlatChatRow(
    chat: ChatThread,
    isPeerTyping: Boolean,
    draftPrefix: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AvatarBadge(
            name = chat.name,
            colorHex = chat.avatarColorHex,
            size = 52.dp,
            showStatusDot = chat.isCloud,
            statusDotColor = palette.mint,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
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
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "موثّق",
                            tint = palette.mint,
                            modifier = Modifier.size(14.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "تشفير طرفي",
                            tint = palette.mint.copy(alpha = 0.65f),
                            modifier = Modifier.size(11.dp),
                        )
                    }
                    if (chat.muted) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsOff,
                            contentDescription = "مكتوم",
                            tint = palette.muted,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = chat.updatedAtLabel,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = if (chat.unreadCount > 0 && !chat.muted) palette.mint else palette.muted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    when {
                        isPeerTyping -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                SirajTypingDots(dotSize = 4.dp)
                                Text(
                                    text = "يكتب الآن…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mint,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        chat.draftText.isNotBlank() -> {
                            Text(
                                text = "$draftPrefix${chat.draftText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mint,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        else -> {
                            Text(
                                text = chat.lastMessage.ifBlank { chat.handle },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (chat.unreadCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (chat.muted) palette.elevated else palette.mint)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = if (chat.muted) palette.muted else Color(0xFF04201C),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterCapsule(
    label: String,
    selected: Boolean,
    leadingIcon: ImageVector? = null,
    accentTint: Color? = null,
    onClick: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(99.dp),
        color = if (selected) palette.primary else palette.surface,
        border = if (selected) null else BorderStroke(1.dp, palette.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) palette.primaryInk else (accentTint ?: palette.muted),
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = if (selected) palette.primaryInk else palette.text,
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
