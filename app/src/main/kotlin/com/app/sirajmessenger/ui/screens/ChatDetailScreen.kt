package com.app.sirajmessenger.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.model.CallType
import com.app.sirajmessenger.data.model.ChatMessage
import com.app.sirajmessenger.data.model.ChatThread
import com.app.sirajmessenger.data.model.MediaAttachment
import com.app.sirajmessenger.data.model.MediaAttachmentType
import com.app.sirajmessenger.data.model.ReplyReference
import com.app.sirajmessenger.data.model.SafetyNumberInfo
import com.app.sirajmessenger.data.model.SirajChatFolder
import com.app.sirajmessenger.data.model.SirajChatFolderFilter
import com.app.sirajmessenger.data.model.SirajSpoilerParser
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.SirajChatComposer
import com.app.sirajmessenger.ui.components.SirajDateDivider
import com.app.sirajmessenger.ui.components.SirajIconTile
import com.app.sirajmessenger.ui.components.SirajQrShareCard
import kotlinx.coroutines.launch
import com.app.sirajmessenger.ui.components.SirajMessageBubble
import com.app.sirajmessenger.ui.components.SirajPinnedBanner
import com.app.sirajmessenger.ui.components.SirajPrimaryButton
import com.app.sirajmessenger.ui.components.SirajSearchField
import com.app.sirajmessenger.ui.components.SirajSecondaryButton
import com.app.sirajmessenger.ui.components.SirajStatusBanner
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.LocalSirajStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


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

    LaunchedEffect(displayedMessages.size) {
        if (displayedMessages.isNotEmpty() && !showInChatSearch) {
            listState.animateScrollToItem(displayedMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (palette.isLiquidGlass) androidx.compose.ui.graphics.Color.Transparent else palette.background)
            .statusBarsPadding()
            .imePadding(),
    ) {
        // Redesigned Calm Chat Header
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SirajIconTile(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.back,
                    onClick = onBack,
                )
                AvatarBadge(
                    name = chat?.name ?: strings.appName,
                    colorHex = chat?.avatarColorHex ?: 0xFF0F766EL,
                    size = 42.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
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
                        )
                        if (chat?.verified == true) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.mint, modifier = Modifier.size(15.dp))
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isPeerTyping) {
                                if (strings.tabChats == "Chats") "typing..." else "يكتب الآن..."
                            } else {
                                chat?.handle.orEmpty()
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPeerTyping) palette.mint else palette.muted,
                            fontWeight = if (isPeerTyping) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (chat?.disappearingSeconds != null) {
                            StatusChip(text = "24h", mint = true)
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
                    tint = palette.primary,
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
                    tint = if (showInChatSearch) palette.primary else palette.text,
                    onClick = {
                        showInChatSearch = !showInChatSearch
                        if (!showInChatSearch) searchQuery = ""
                    },
                )
            }
        }

        // Expandable In-Chat Search Bar
        AnimatedVisibility(
            visible = showInChatSearch,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                SirajSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = strings.searchInChatPlaceholder,
                )
            }
        }

        // Milestone 9: Pinned Group Announcement Banner
        val groupAnn = chat?.groupInfo?.pinnedAnnouncement.orEmpty()
        if (chat?.isGroup == true && groupAnn.isNotBlank()) {
            SirajStatusBanner(message = "📢 إعلان المجموعة: $groupAnn")
        }

        // Sticky Pinned Message Banner
        if (pinnedMessages.isNotEmpty()) {
            val activePinned = pinnedMessages[pinnedCycleIndex % pinnedMessages.size]
            SirajPinnedBanner(
                messageText = activePinned.text,
                pinnedCount = pinnedMessages.size,
                onClick = { pinnedCycleIndex = (pinnedCycleIndex + 1) % pinnedMessages.size },
            )
        }

        // Messages Stream
        if (displayedMessages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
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
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                itemsIndexed(displayedMessages, key = { _, msg -> msg.id }) { idx, msg ->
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

        // Milestone 7: Quick Media / Voice Action Strip + Live Voice Recorder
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = { imagePicker.launch("image/*") },
                    shape = RoundedCornerShape(12.dp),
                    color = palette.elevated,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = "إرفاق صورة", tint = palette.primary, modifier = Modifier.size(16.dp))
                        Text("صورة", style = MaterialTheme.typography.labelSmall, color = palette.text)
                    }
                }
                Surface(
                    onClick = { filePicker.launch("*/*") },
                    shape = RoundedCornerShape(12.dp),
                    color = palette.elevated,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = "إرفاق ملف", tint = palette.primary, modifier = Modifier.size(16.dp))
                        Text("ملف", style = MaterialTheme.typography.labelSmall, color = palette.text)
                    }
                }
                Surface(
                    onClick = {
                        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        if (hasMic) {
                            vm.mediaEngine.startVoiceRecording()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = palette.elevated,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = "تسجيل صوتي", tint = palette.mint, modifier = Modifier.size(16.dp))
                        Text("صوتية", style = MaterialTheme.typography.labelSmall, color = palette.text)
                    }
                }
                Surface(
                    onClick = { draft = SirajSpoilerParser.wrapAsSpoiler(draft) },
                    shape = RoundedCornerShape(12.dp),
                    color = palette.elevated,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "نص مخفي", tint = palette.primary, modifier = Modifier.size(16.dp))
                        Text("مخفي ||", style = MaterialTheme.typography.labelSmall, color = palette.text)
                    }
                }
            }
        }

        // Floating Redesigned Composer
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
            onOpenTools = { showTools = true },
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
