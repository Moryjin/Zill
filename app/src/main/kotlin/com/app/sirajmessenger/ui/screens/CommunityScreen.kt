package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.calls.SirajCallEngine
import com.app.sirajmessenger.data.model.AppLanguage
import com.app.sirajmessenger.data.model.AppThemeMode
import com.app.sirajmessenger.data.model.CallType
import com.app.sirajmessenger.data.model.CommunityPost
import com.app.sirajmessenger.data.model.IceServerConfig
import com.app.sirajmessenger.data.model.PostAudience
import com.app.sirajmessenger.data.model.SirajAccentPreset
import com.app.sirajmessenger.data.model.SocialStory
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.theme.LocalSirajPalette


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(vm: SirajViewModel) {
    val palette = LocalSirajPalette.current
    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()

    var draft by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf(PostAudience.PUBLIC) }
    var feedFilter by remember { mutableStateOf("all") } // all | following | saved
    var showStoryComposer by remember { mutableStateOf(false) }
    var storyDraft by remember { mutableStateOf("") }
    var storyColor by remember { mutableStateOf(0xFF1E3A8AL) }
    var activeStory by remember { mutableStateOf<SocialStory?>(null) }
    var activeCommentsPost by remember { mutableStateOf<CommunityPost?>(null) }
    var commentDraft by remember { mutableStateOf("") }
    var reportedToast by remember { mutableStateOf("") }

    LaunchedEffect(cloudSignedIn) {
        if (cloudSignedIn) vm.syncCloudSocial()
    }

    val blockedSet = remember(state.blockedHandles) {
        state.blockedHandles.map { it.lowercase() }.toSet()
    }
    val followingSet = remember(state.followingHandles) {
        state.followingHandles.map { it.lowercase() }.toSet()
    }
    val now = System.currentTimeMillis()
    val activeStories = remember(state.stories, blockedSet) {
        state.stories.filter { it.expiresAtMs > now && it.authorHandle.lowercase() !in blockedSet }
    }
    val posts = remember(state.posts, blockedSet, followingSet, feedFilter) {
        state.posts
            .filter { it.authorHandle.lowercase() !in blockedSet }
            .filter { p ->
                when (feedFilter) {
                    "following" -> p.authorHandle.lowercase() in followingSet
                    "saved" -> p.saved
                    else -> true
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(if (palette.isLiquidGlass) androidx.compose.ui.graphics.Color.Transparent else palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("الشبكة الاجتماعية المستقلة", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                    Text("المجتمع والقصص", style = MaterialTheme.typography.headlineLarge, color = palette.text)
                }
                if (cloudSignedIn) {
                    OutlinedButton(onClick = { vm.syncCloudSocial() }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, tint = palette.mint, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("مزامنة", style = MaterialTheme.typography.labelSmall, color = palette.text)
                    }
                }
            }
        }

        // Milestone 10: 24-Hour Stories Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Surface(
                        onClick = { showStoryComposer = true },
                        shape = RoundedCornerShape(18.dp),
                        color = palette.primarySoft,
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.size(width = 86.dp, height = 104.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "أضف قصة", tint = palette.primaryInk)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("قصتك (24س)", style = MaterialTheme.typography.labelSmall, color = palette.text, maxLines = 1)
                        }
                    }
                }
                items(activeStories, key = { it.id }) { story ->
                    Surface(
                        onClick = {
                            vm.markStoryViewed(story.id)
                            activeStory = story
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = Color(story.bgColorHex),
                        border = BorderStroke(if (story.viewed) 1.dp else 2.5.dp, if (story.viewed) palette.border else palette.primary),
                        modifier = Modifier.size(width = 96.dp, height = 104.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                story.text,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                story.authorName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Composer with Audience Privacy Selector
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("شارك فكرة أو تحديثاً جديداً…") },
                        minLines = 2,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = {
                                audience = if (audience == PostAudience.PUBLIC) PostAudience.FOLLOWERS else PostAudience.PUBLIC
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = palette.elevated,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (audience == PostAudience.PUBLIC) Icons.Rounded.Public else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    if (audience == PostAudience.PUBLIC) "عام للجميع" else "للمتابعين فقط",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.text,
                                )
                            }
                        }
                        Button(
                            enabled = draft.trim().length >= 2,
                            onClick = {
                                if (vm.addCommunityPost(draft, audience)) draft = ""
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = palette.primaryInk,
                            ),
                        ) {
                            Icon(Icons.Rounded.Create, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("نشر الآن", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Feed Filters
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("all" to "الكل", "following" to "المتابَعون (${state.followingHandles.size})", "saved" to "المحفوظات").forEach { (key, label) ->
                    val selected = feedFilter == key
                    Surface(
                        onClick = { feedFilter = key },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) palette.primary else palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) palette.primaryInk else palette.text,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        if (reportedToast.isNotBlank()) {
            item {
                Text(reportedToast, style = MaterialTheme.typography.bodySmall, color = palette.mint)
            }
        }

        if (posts.isEmpty()) {
            item {
                LanternEmptyCard(
                    icon = Icons.Rounded.DynamicFeed,
                    title = "لا توجد منشورات مطابقة",
                    description = "مساحة المجتمع نظيفة وخالية من البيانات التجريبية — انشر أول تحديث أو زامن السحابة.",
                )
            }
        } else {
            items(posts, key = { it.id }) { post ->
                val isFollowing = post.authorHandle.lowercase() in followingSet
                val isMine = state.profile.sirajId.isNotBlank() &&
                    post.authorHandle.equals("@${state.profile.sirajId}", ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AvatarBadge(name = post.authorName, colorHex = 0xFFD97706L, size = 40.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(post.authorName, style = MaterialTheme.typography.titleMedium, color = palette.text)
                                Text(
                                    "${post.authorHandle} · ${post.createdAtLabel} · ${if (post.audience == PostAudience.PUBLIC) "عام" else "للمتابعين"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted,
                                )
                            }
                            if (!isMine) {
                                OutlinedButton(
                                    onClick = { vm.toggleFollowHandle(post.authorHandle) },
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (isFollowing) "متابَع" else "متابعة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFollowing) palette.mint else palette.primary,
                                    )
                                }
                            }
                        }
                        Text(post.text, style = MaterialTheme.typography.bodyLarge, color = palette.text)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { vm.togglePostLike(post.id) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (post.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "إعجاب",
                                        tint = if (post.liked) palette.danger else palette.muted,
                                        modifier = Modifier.size(19.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("${post.likesCount}", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeCommentsPost = post }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Comment,
                                        contentDescription = "تعليقات",
                                        tint = palette.muted,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("${post.comments.size}", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                                }
                                IconButton(onClick = { vm.togglePostSave(post.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = if (post.saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "حفظ",
                                        tint = if (post.saved) palette.primary else palette.muted,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                            if (!isMine) {
                                IconButton(
                                    onClick = {
                                        vm.submitSafetyReport(post.authorHandle, "إبلاغ عن منشور: ${post.text.take(60)}")
                                        reportedToast = "تم توثيق البلاغ على ${post.authorHandle}."
                                    },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.Rounded.Flag, contentDescription = "إبلاغ", tint = palette.muted, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Story Composer Sheet
    if (showStoryComposer) {
        val storyPalette = listOf(0xFF1E3A8AL, 0xFF0F766EL, 0xFF7C2D12L, 0xFF581C87L)
        ModalBottomSheet(onDismissRequest = { showStoryComposer = false }, containerColor = palette.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("نشر قصة جديدة (تختفي خلال 24 ساعة)", style = MaterialTheme.typography.titleLarge, color = palette.text)
                OutlinedTextField(
                    value = storyDraft,
                    onValueChange = { storyDraft = it.take(300) },
                    placeholder = { Text("اكتب حالتك أو لحظتك اليوم…") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    storyPalette.forEach { hex ->
                        Surface(
                            onClick = { storyColor = hex },
                            shape = CircleShape,
                            color = Color(hex),
                            border = BorderStroke(if (storyColor == hex) 3.dp else 1.dp, palette.primary),
                            modifier = Modifier.size(34.dp),
                        ) {}
                    }
                }
                Button(
                    enabled = storyDraft.trim().isNotEmpty(),
                    onClick = {
                        if (vm.publishStory(storyDraft, storyColor)) {
                            storyDraft = ""
                            showStoryComposer = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("نشر القصة")
                }
            }
        }
    }

    // Story Full-Screen Viewer Dialog
    activeStory?.let { story ->
        Dialog(
            onDismissRequest = { activeStory = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(story.bgColorHex))
                    .padding(24.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(story.authorName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(story.authorHandle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                    IconButton(onClick = { activeStory = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }
                Text(
                    story.text,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }

    // Post Comments Sheet
    activeCommentsPost?.let { selected ->
        val freshPost = state.posts.find { it.id == selected.id } ?: selected
        ModalBottomSheet(onDismissRequest = { activeCommentsPost = null }, containerColor = palette.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("التعليقات (${freshPost.comments.size})", style = MaterialTheme.typography.titleLarge, color = palette.text)
                if (freshPost.comments.isEmpty()) {
                    Text("لا توجد تعليقات بعد — كن أول من يعلّق.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                } else {
                    freshPost.comments.forEach { c ->
                        Surface(shape = RoundedCornerShape(12.dp), color = palette.elevated, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${c.authorName} · ${c.createdAtLabel}", style = MaterialTheme.typography.labelMedium, color = palette.primary)
                                Text(c.text, style = MaterialTheme.typography.bodyMedium, color = palette.text)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text("اكتب تعليقك…") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        enabled = commentDraft.trim().isNotEmpty(),
                        onClick = {
                            if (vm.addPostComment(freshPost.id, commentDraft)) commentDraft = ""
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.primaryInk),
                    ) {
                        Text("إرسال")
                    }
                }
            }
        }
    }
}
