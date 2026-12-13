package com.app.sirajmessenger.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.model.CallType
import com.app.sirajmessenger.data.model.ChatMessage
import com.app.sirajmessenger.data.model.MediaAttachment
import com.app.sirajmessenger.data.model.MediaAttachmentType
import com.app.sirajmessenger.data.model.ReplyReference
import com.app.sirajmessenger.data.model.SafetyNumberInfo
import com.app.sirajmessenger.data.model.SirajSpoilerParser
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.SirajBottomSheetContainer
import com.app.sirajmessenger.ui.components.SirajChatComposer
import com.app.sirajmessenger.ui.components.SirajChatWallpaperCanvas
import com.app.sirajmessenger.ui.components.SirajDateDivider
import com.app.sirajmessenger.ui.components.SirajIconTile
import com.app.sirajmessenger.ui.components.SirajMessageBubble
import com.app.sirajmessenger.ui.components.SirajMotion
import com.app.sirajmessenger.ui.components.SirajPinnedBanner
import com.app.sirajmessenger.ui.components.SirajSearchField
import com.app.sirajmessenger.ui.components.SirajStatusBanner
import com.app.sirajmessenger.ui.components.SirajTypingDots
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.theme.LocalReduceMotion
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import com.app.sirajmessenger.ui.theme.tabular
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    vm: SirajViewModel,
    chatId: String,
    onBack: () -> Unit,
    onStartCall: () -> Unit = {},
) {
    val palette = LocalSirajPalette.current
    val strings = LocalSirajStrings.current
    val reduceMotion = LocalReduceMotion.current
    val context = LocalContext.current
    val state by vm.state.collectAsState()
    val peerTypingChatId by vm.peerTypingChatId.collectAsState()
    val voiceRecording by vm.voiceRecordingState.collectAsState()
    val voicePlayback by vm.voicePlaybackState.collectAsState()
    val isPeerTyping = peerTypingChatId == chatId
    val chat = state.chats.find { it.id == chatId }

    var draft by remember(chatId) { mutableStateOf(chat?.draftText.orEmpty()) }
    var replyTarget by remember { mutableStateOf<ReplyReference?>(null) }
    var editTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var selectedMsg by remember { mutableStateOf<ChatMessage?>(null) }
    var forwardMsg by remember { mutableStateOf<ChatMessage?>(null) }
    var viewerImage by remember { mutableStateOf<MediaAttachment?>(null) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showTools by remember { mutableStateOf(false) }
    var showGroupMgmt by remember { mutableStateOf(false) }
    var showSafetySheet by remember { mutableStateOf(false) }
    var safetyLoading by remember { mutableStateOf(false) }
    var safetyInfo by remember { mutableStateOf<SafetyNumberInfo?>(null) }
    var showInChatSearch by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            vm.sendUriAttachment(chatId, uri, MediaAttachmentType.IMAGE)
        }
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            vm.sendUriAttachment(chatId, uri)
        }
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            vm.mediaEngine.startVoiceRecording()
        }
    }
    var pendingCallType by remember { mutableStateOf<CallType?>(null) }
    val callPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val audioOk = results[Manifest.permission.RECORD_AUDIO] == true
        val ct = pendingCallType
        pendingCallType = null
        if (audioOk && ct != null) {
            vm.startCall(chatId, ct)
            onStartCall()
        }
    }
    var searchQuery by remember { mutableStateOf("") }
    var pinnedCycleIndex by remember { mutableIntStateOf(0) }

    val listState = rememberLazyListState()

    DisposableEffect(chatId) {
        vm.openChatSession(chatId)
        onDispose {
            vm.saveDraft(chatId, draft)
            vm.closeChatSession()
        }
    }

    val allMessages = chat?.messages.orEmpty()
    val pinnedMessages = remember(allMessages) { allMessages.filter { it.pinned } }
    val displayedMessages = remember(allMessages, showInChatSearch, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (!showInChatSearch || q.isEmpty()) allMessages
        else allMessages.filter { it.text.lowercase().contains(q) }
    }

    val isScrolledUp by remember(displayedMessages.size) {
        derivedStateOf {
            val lastIdx = displayedMessages.lastIndex
            if (lastIdx <= 0) {
                false
            } else {
                val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: lastIdx
                lastVisible < lastIdx - 1
            }
        }
    }

    var lastKnownCount by remember(chatId) { mutableIntStateOf(displayedMessages.size) }
    var unseenBelowCount by remember(chatId) { mutableIntStateOf(0) }

    LaunchedEffect(isScrolledUp) {
        if (!isScrolledUp) {
            unseenBelowCount = 0
        }
    }

    LaunchedEffect(displayedMessages.size) {
        val currentSize = displayedMessages.size
        if (currentSize > 0 && !showInChatSearch) {
            val latest = displayedMessages.lastOrNull()
            val delta = (currentSize - lastKnownCount).coerceAtLeast(0)
            if (lastKnownCount == 0 || !isScrolledUp || latest?.fromMe == true) {
                if (reduceMotion) {
                    listState.scrollToItem(displayedMessages.lastIndex)
                } else {
                    listState.animateScrollToItem(displayedMessages.lastIndex)
                }
                unseenBelowCount = 0
            } else if (delta > 0) {
                unseenBelowCount += delta
            }
        }
        lastKnownCount = currentSize
    }

    val startVoiceWithPermission: () -> Unit = {
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            vm.mediaEngine.startVoiceRecording()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .imePadding(),
    ) {
        // Clean Borderless Matte Conversation Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.background),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SirajIconTile(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.back,
                    onClick = onBack,
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showTools = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AvatarBadge(
                        name = chat?.name ?: strings.appName,
                        colorHex = chat?.avatarColorHex ?: 0xFF0F766EL,
                        size = 40.dp,
                        showStatusDot = chat?.isCloud == true,
                        statusDotColor = palette.mint,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = chat?.name ?: strings.tabChats,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (chat?.verified == true) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "موثّق",
                                    tint = palette.mint,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (isPeerTyping) {
                                SirajTypingDots(dotSize = 4.dp)
                                Text(
                                    text = if (strings.tabChats == "Chats") "typing…" else "يكتب الآن…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mint,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "تشفير طرفي",
                                    tint = palette.mint,
                                    modifier = Modifier.size(11.dp),
                                )
                                val transportLabel = when {
                                    chat?.isGroup == true -> {
                                        val memberCount = chat.groupInfo?.members?.size ?: 0
                                        if (memberCount > 0) "مجموعة مشفّرة · $memberCount" else "مجموعة مشفّرة"
                                    }
                                    chat?.isCloud == true -> "تشفير طرفي · سحابة"
                                    else -> "تشفير طرفي · محلي"
                                }
                                Text(
                                    text = transportLabel,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = palette.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (chat?.disappearingSeconds != null) {
                                StatusChip(text = "24h", mint = true)
                            }
                        }
                    }
                }
                SirajIconTile(
                    icon = Icons.Rounded.Call,
                    contentDescription = "مكالمة صوتية",
                    tint = palette.mint,
                    onClick = {
                        val hasAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        if (hasAudio) {
                            vm.startCall(chatId, CallType.AUDIO)
                            onStartCall()
                        } else {
                            pendingCallType = CallType.AUDIO
                            callPermLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                        }
                    },
                )
                SirajIconTile(
                    icon = Icons.Rounded.Videocam,
                    contentDescription = "مكالمة فيديو",
                    tint = palette.text,
                    onClick = {
                        val hasAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                            PackageManager.PERMISSION_GRANTED
                        if (hasAudio && hasCam) {
                            vm.startCall(chatId, CallType.VIDEO)
                            onStartCall()
                        } else {
                            pendingCallType = CallType.VIDEO
                            callPermLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA))
                        }
                    },
                )
                SirajIconTile(
                    icon = Icons.Rounded.Search,
                    contentDescription = strings.searchInChatPlaceholder,
                    tint = if (showInChatSearch) palette.mint else palette.muted,
                    onClick = {
                        showInChatSearch = !showInChatSearch
                        if (!showInChatSearch) searchQuery = ""
                    },
                )
                SirajIconTile(
                    icon = Icons.Rounded.MoreVert,
                    contentDescription = "خيارات المحادثة",
                    tint = palette.muted,
                    onClick = { showTools = true },
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
        }

        // Expandable In-Chat Search Bar
        AnimatedVisibility(
            visible = showInChatSearch,
            enter = if (reduceMotion) fadeIn(tween(1)) else fadeIn(tween(160, easing = SirajMotion.EaseOut)) + expandVertically(tween(180, easing = SirajMotion.EaseOut)),
            exit = if (reduceMotion) fadeOut(tween(1)) else fadeOut(tween(120, easing = SirajMotion.EaseOut)) + shrinkVertically(tween(150, easing = SirajMotion.EaseOut)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                SirajSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = strings.searchInChatPlaceholder,
                )
            }
        }

        val groupAnn = chat?.groupInfo?.pinnedAnnouncement.orEmpty()
        if (chat?.isGroup == true && groupAnn.isNotBlank()) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                SirajStatusBanner(message = "إعلان المجموعة: $groupAnn")
            }
        }

        if (pinnedMessages.isNotEmpty()) {
            val activePinned = pinnedMessages[pinnedCycleIndex % pinnedMessages.size]
            SirajPinnedBanner(
                messageText = activePinned.text,
                pinnedCount = pinnedMessages.size,
                onClick = { pinnedCycleIndex = (pinnedCycleIndex + 1) % pinnedMessages.size },
            )
        }

        // Message Stream + Procedural Obsidian Constellation Wallpaper + Floating Scroll-to-Bottom Pill
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            SirajChatWallpaperCanvas()
            if (displayedMessages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    LanternEmptyCard(
                        icon = Icons.Rounded.Forum,
                        title = if (showInChatSearch) strings.searchEmptyTitle else strings.noMessagesYet,
                        description = if (showInChatSearch) strings.searchEmptyDesc else strings.noMessagesDesc,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(
                        items = displayedMessages,
                        key = { _, msg -> msg.id },
                        contentType = { _, msg -> if (msg.attachment != null) "media_msg" else "text_msg" },
                    ) { idx, msg ->
                        val prev = displayedMessages.getOrNull(idx - 1)
                        val next = displayedMessages.getOrNull(idx + 1)
                        val showDate = prev == null || !isSameDay(prev.createdAtMs, msg.createdAtMs)
                        if (showDate) {
                            SirajDateDivider(
                                label = formatDateHeader(msg.createdAtMs, strings.today, strings.yesterday),
                            )
                        }
                        val msgAttachment = msg.attachment
                        if (msgAttachment != null) {
                            MessageAttachmentCard(
                                messageId = msg.id,
                                attachment = msgAttachment,
                                fromMe = msg.fromMe,
                                playbackState = voicePlayback,
                                onToggleVoice = { id, src -> vm.mediaEngine.toggleVoicePlayback(id, src) },
                                onOpenImage = { viewerImage = it },
                                onSeekVoice = { id, fraction -> vm.mediaEngine.seekVoicePlayback(id, fraction) },
                                onCycleSpeed = { vm.mediaEngine.cyclePlaybackSpeed() },
                            )
                        }
                        SirajMessageBubble(
                            message = msg,
                            groupedWithPrev = shouldGroupMessages(prev, msg),
                            groupedWithNext = shouldGroupMessages(msg, next),
                            onLongPress = { selectedMsg = msg },
                            onSwipeReply = {
                                editTarget = null
                                replyTarget = ReplyReference(id = msg.id, text = msg.text, fromMe = msg.fromMe)
                            },
                            onReactionTap = { emoji -> vm.toggleReaction(chatId, msg.id, emoji) },
                        )
                    }
                }
            }

            // Floating Scroll-to-Bottom Button with Unread Counter Pill
            androidx.compose.animation.AnimatedVisibility(
                visible = isScrolledUp && displayedMessages.isNotEmpty(),
                enter = if (reduceMotion) fadeIn(tween(1)) else fadeIn(tween(160, easing = SirajMotion.EaseOut)) + scaleIn(tween(160, easing = SirajMotion.EaseOut), initialScale = 0.85f),
                exit = if (reduceMotion) fadeOut(tween(1)) else fadeOut(tween(130, easing = SirajMotion.EaseOut)) + scaleOut(tween(130, easing = SirajMotion.EaseOut), targetScale = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 12.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (unseenBelowCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.mint)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (unseenBelowCount > 99) "99+" else unseenBelowCount.toString(),
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF04201C),
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            unseenBelowCount = 0
                            coroutineScope.launch {
                                if (displayedMessages.isNotEmpty()) {
                                    if (reduceMotion) {
                                        listState.scrollToItem(displayedMessages.lastIndex)
                                    } else {
                                        listState.animateScrollToItem(displayedMessages.lastIndex)
                                    }
                                }
                            }
                        },
                        shape = CircleShape,
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "انزل إلى أحدث رسالة",
                                tint = palette.text,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        // Single-Row Thumb-Zone Composer (morphs Mic <-> Send, cleanly swaps to Recording Bar when active)
        if (voiceRecording.isRecording) {
            VoiceRecordingLiveBar(
                recording = voiceRecording,
                onCancel = { vm.mediaEngine.cancelVoiceRecording() },
                onSendVoice = {
                    val voice = vm.mediaEngine.stopAndFinishVoiceRecording()
                    if (voice != null) vm.sendPreparedAttachment(chatId, voice)
                },
            )
        } else {
            SirajChatComposer(
                text = draft,
                onTextChange = {
                    draft = it
                    if (editTarget == null) {
                        vm.saveDraft(chatId, it)
                        vm.notifyTyping(chatId, it.isNotBlank())
                    }
                },
                replyPreview = replyTarget?.text,
                onClearReply = { replyTarget = null },
                editingPreview = editTarget?.text,
                onCancelEdit = {
                    editTarget = null
                    draft = chat?.draftText.orEmpty()
                },
                onOpenTools = { showAttachmentSheet = true },
                onStartVoice = startVoiceWithPermission,
                onSend = {
                    val editing = editTarget
                    if (editing != null) {
                        vm.editMessage(chatId, editing.id, draft)
                        editTarget = null
                        draft = ""
                    } else {
                        vm.sendMessage(chatId, draft, replyTarget)
                        replyTarget = null
                        draft = ""
                        vm.saveDraft(chatId, "")
                    }
                },
            )
        }
    }

    // Matte Attachment & Quick Composer Tools Sheet (replaces clunky 4-chip bar)
    if (showAttachmentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAttachmentSheet = false },
            containerColor = palette.surface,
        ) {
            SirajBottomSheetContainer {
                Text("إرفاق وأدوات الرسالة", style = MaterialTheme.typography.titleMedium, color = palette.text)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AttachmentActionTile(
                        icon = Icons.Rounded.Image,
                        label = "صورة",
                        accent = palette.mint,
                        modifier = Modifier.weight(1f),
                    ) {
                        showAttachmentSheet = false
                        imagePicker.launch("image/*")
                    }
                    AttachmentActionTile(
                        icon = Icons.Rounded.AttachFile,
                        label = "ملف",
                        accent = palette.primary,
                        modifier = Modifier.weight(1f),
                    ) {
                        showAttachmentSheet = false
                        filePicker.launch("*/*")
                    }
                    AttachmentActionTile(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "مخفي ||",
                        accent = palette.vaultAccent,
                        modifier = Modifier.weight(1f),
                    ) {
                        showAttachmentSheet = false
                        draft = SirajSpoilerParser.wrapAsSpoiler(draft)
                    }
                    AttachmentActionTile(
                        icon = Icons.Rounded.Tune,
                        label = "المحادثة",
                        accent = palette.muted,
                        modifier = Modifier.weight(1f),
                    ) {
                        showAttachmentSheet = false
                        showTools = true
                    }
                }
            }
        }
    }

    selectedMsg?.let { msg ->
        ChatMessageActionsSheet(
            vm = vm,
            chatId = chatId,
            msg = msg,
            onDismiss = { selectedMsg = null },
            onReply = {
                editTarget = null
                replyTarget = ReplyReference(id = msg.id, text = msg.text, fromMe = msg.fromMe)
                selectedMsg = null
            },
            onEdit = {
                replyTarget = null
                editTarget = msg
                draft = msg.text
                selectedMsg = null
            },
            onForward = {
                forwardMsg = msg
                selectedMsg = null
            },
        )
    }

    forwardMsg?.let { msgToForward ->
        ChatForwardSheet(
            vm = vm,
            chatId = chatId,
            allChats = state.chats,
            msgToForward = msgToForward,
            onDismiss = { forwardMsg = null },
        )
    }

    if (showTools && chat != null) {
        ChatToolsSheet(
            vm = vm,
            chat = chat,
            onDismiss = { showTools = false },
            onOpenGroupMgmt = {
                showTools = false
                showGroupMgmt = true
            },
            onOpenSafety = {
                showTools = false
                showSafetySheet = true
                safetyLoading = true
                coroutineScope.launch {
                    safetyInfo = vm.loadSafetyNumberForChat(chat.id)
                    safetyLoading = false
                }
            },
            onDeleted = {
                showTools = false
                onBack()
            },
        )
    }

    if (showSafetySheet && chat != null) {
        ChatSafetyNumberSheet(
            vm = vm,
            chat = chat,
            loading = safetyLoading,
            safetyInfo = safetyInfo,
            onUpdateSafetyInfo = { safetyInfo = it },
            onDismiss = { showSafetySheet = false },
        )
    }

    viewerImage?.let { img ->
        FullScreenImageViewerDialog(
            attachment = img,
            onDismiss = { viewerImage = null },
        )
    }

    if (showGroupMgmt && chat != null && chat.groupInfo != null) {
        GroupManagementSheet(
            vm = vm,
            chat = chat,
            onDismiss = { showGroupMgmt = false },
        )
    }
}

@Composable
private fun AttachmentActionTile(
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
        color = palette.elevated,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
