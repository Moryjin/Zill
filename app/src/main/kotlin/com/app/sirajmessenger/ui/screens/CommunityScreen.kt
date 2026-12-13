package com.app.sirajmessenger.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.model.CommunityPost
import com.app.sirajmessenger.data.model.PostAudience
import com.app.sirajmessenger.data.model.SocialStory
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.LanternEmptyCard
import com.app.sirajmessenger.ui.components.SirajBottomSheetContainer
import com.app.sirajmessenger.ui.components.SirajIconTile
import com.app.sirajmessenger.ui.components.SirajPrimaryButton
import com.app.sirajmessenger.ui.components.sirajTextFieldColors
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(vm: SirajViewModel) {
    val palette = LocalSirajPalette.current
    val state by vm.state.collectAsState()
    val cloudSignedIn by vm.cloudSignedIn.collectAsState()

    var draft by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf(PostAudience.PUBLIC) }
    var feedFilter by remember { mutableStateOf("all") }
    var showPostComposer by remember { mutableStateOf(false) }
    var showStoryComposer by remember { mutableStateOf(false) }
    var storyDraft by remember { mutableStateOf("") }
    var storyColor by remember { mutableStateOf(0xFF0F766EL) }
    var activeStory by remember { mutableStateOf<SocialStory?>(null) }
    var activeCommentsPost by remember { mutableStateOf<CommunityPost?>(null) }
    var commentDraft by remember { mutableStateOf("") }
    var reportedToast by remember { mutableStateOf("") }

    LaunchedEffect(cloudSignedIn) {
        if (cloudSignedIn) vm.syncCloudSocial()
    }

    val blockedSet = remember(state.blockedHandles) { state.blockedHandles.map { it.lowercase() }.toSet() }
    val followingSet = remember(state.followingHandles) { state.followingHandles.map { it.lowercase() }.toSet() }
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

    val storyRingBrush = remember(palette.mint, palette.accent) {
        Brush.sweepGradient(listOf(palette.mint, Color(0xFF38BDF8), palette.vaultAccent, palette.mint))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp),
        ) {
            // Editorial Header
            item(key = "community-header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("المجتمع", style = MaterialTheme.typography.headlineLarge, color = palette.text)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (cloudSignedIn) {
                            SirajIconTile(
                                icon = Icons.Rounded.Sync,
                                contentDescription = "مزامنة المجتمع",
                                tint = palette.mint,
                                onClick = { vm.syncCloudSocial() },
                            )
                        }
                        SirajIconTile(
                            icon = Icons.Rounded.Create,
                            contentDescription = "منشور جديد",
                            tint = palette.text,
                            onClick = { showPostComposer = true },
                        )
                    }
                }
            }

            // Circular Story Rings (Telegram / Instagram craft — zero clunky boxes!)
            item(key = "stories-strip") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "add-story") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .width(68.dp)
                                .clickable { showStoryComposer = true },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(palette.surface)
                                    .border(1.5.dp, palette.mint.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "أضف قصة", tint = palette.mint, modifier = Modifier.size(26.dp))
                            }
                            Text(
                                text = "قصتك",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    items(activeStories, key = { it.id }) { story ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .width(68.dp)
                                .clickable {
                                    vm.markStoryViewed(story.id)
                                    activeStory = story
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (story.viewed) 1.dp else 2.2.dp,
                                        brush = if (story.viewed) Brush.linearGradient(listOf(palette.border, palette.border)) else storyRingBrush,
                                        shape = CircleShape,
                                    )
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                AvatarBadge(
                                    name = story.authorName,
                                    colorHex = story.bgColorHex,
                                    size = 54.dp,
                                )
                            }
                            Text(
                                text = story.authorName,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Sleek Filter Pills
            item(key = "feed-filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        "all" to "الكل",
                        "following" to "المتابَعون (${state.followingHandles.size})",
                        "saved" to "المحفوظات",
                    ).forEach { (key, label) ->
                        val selected = feedFilter == key
                        Surface(
                            onClick = { feedFilter = key },
                            shape = RoundedCornerShape(99.dp),
                            color = if (selected) palette.primary else palette.surface,
                            border = if (selected) null else BorderStroke(1.dp, palette.border),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = if (selected) palette.primaryInk else palette.text,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            }

            if (reportedToast.isNotBlank()) {
                item(key = "toast") {
                    Text(
                        reportedToast,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mint,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    )
                }
            }

            if (posts.isEmpty()) {
                item(key = "empty-posts") {
                    LanternEmptyCard(
                        icon = Icons.Rounded.DynamicFeed,
                        title = "لا توجد منشورات بعد",
                        description = "شارك فكرة سريعة أو قصة يومية مع مجتمع ظل الخاص بك.",
                        actions = {
                            SirajPrimaryButton(
                                text = "اكتب أول منشور",
                                icon = Icons.Rounded.Create,
                                onClick = { showPostComposer = true },
                            )
                        },
                    )
                }
            } else {
                // Flat Editorial Threads/X-style Feed (zero heavy boxes!)
                itemsIndexed(posts, key = { _, p -> p.id }) { idx, post ->
                    val isFollowing = post.authorHandle.lowercase() in followingSet
                    val isMine = state.profile.sirajId.isNotBlank() &&
                        post.authorHandle.equals("@${state.profile.sirajId}", ignoreCase = true)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
                        ) {
                            AvatarBadge(name = post.authorName, colorHex = 0xFF0F766EL, size = 42.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(post.authorName, style = MaterialTheme.typography.titleMedium, color = palette.text)
                                Text(
                                    "\u2066${post.authorHandle}\u2069 · ${post.createdAtLabel} · ${if (post.audience == PostAudience.PUBLIC) "عام" else "للمتابعين"}",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = palette.muted,
                                )
                            }
                            if (!isMine) {
                                Surface(
                                    onClick = { vm.toggleFollowHandle(post.authorHandle) },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isFollowing) palette.mintSoft else palette.surface,
                                    border = BorderStroke(1.dp, if (isFollowing) palette.mint.copy(alpha = 0.4f) else palette.border),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.PersonAdd,
                                            contentDescription = null,
                                            tint = if (isFollowing) palette.mint else palette.text,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            if (isFollowing) "متابَع" else "متابعة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isFollowing) palette.mint else palette.text,
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = post.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.text,
                            modifier = Modifier.padding(start = 53.dp),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 46.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { vm.togglePostLike(post.id) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (post.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "إعجاب",
                                        tint = if (post.liked) palette.danger else palette.muted,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("${post.likesCount}", style = MaterialTheme.typography.labelMedium.tabular(), color = palette.muted)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { activeCommentsPost = post }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Comment,
                                        contentDescription = "تعليقات",
                                        tint = palette.muted,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("${post.comments.size}", style = MaterialTheme.typography.labelMedium.tabular(), color = palette.muted)
                                }
                                IconButton(onClick = { vm.togglePostSave(post.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = if (post.saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "حفظ",
                                        tint = if (post.saved) palette.mint else palette.muted,
                                        modifier = Modifier.size(18.dp),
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
                                    Icon(Icons.Rounded.Flag, contentDescription = "إبلاغ", tint = palette.muted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    if (idx < posts.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = palette.border.copy(alpha = 0.7f))
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showPostComposer = true },
            containerColor = palette.mint,
            contentColor = Color(0xFF04201C),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .size(54.dp),
        ) {
            Icon(Icons.Rounded.Create, contentDescription = "منشور جديد")
        }
    }

    // Post Composer Bottom Sheet
    if (showPostComposer) {
        ModalBottomSheet(onDismissRequest = { showPostComposer = false }, containerColor = palette.surface) {
            SirajBottomSheetContainer {
                Text("منشور جديد", style = MaterialTheme.typography.titleLarge, color = palette.text)
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("شارك فكرة أو تحديثاً…") },
                    minLines = 3,
                    maxLines = 6,
                    colors = sirajTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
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
                        shape = RoundedCornerShape(99.dp),
                        color = palette.elevated,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (audience == PostAudience.PUBLIC) Icons.Rounded.Public else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = palette.mint,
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
                            if (vm.addCommunityPost(draft, audience)) {
                                draft = ""
                                showPostComposer = false
                            }
                        },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.mint, contentColor = Color(0xFF04201C)),
                    ) {
                        Text("نشر الآن", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Story Composer Sheet
    if (showStoryComposer) {
        val storyPalette = listOf(0xFF0F766EL, 0xFF1E3A8AL, 0xFF7C2D12L, 0xFF581C87L)
        ModalBottomSheet(onDismissRequest = { showStoryComposer = false }, containerColor = palette.surface) {
            SirajBottomSheetContainer {
                Text("قصة جديدة (24 ساعة)", style = MaterialTheme.typography.titleLarge, color = palette.text)
                OutlinedTextField(
                    value = storyDraft,
                    onValueChange = { storyDraft = it.take(300) },
                    placeholder = { Text("اكتب لحظتك اليوم…") },
                    minLines = 3,
                    colors = sirajTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    storyPalette.forEach { hex ->
                        Surface(
                            onClick = { storyColor = hex },
                            shape = CircleShape,
                            color = Color(hex),
                            border = BorderStroke(if (storyColor == hex) 3.dp else 1.dp, palette.mint),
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
                    shape = RoundedCornerShape(99.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.mint, contentColor = Color(0xFF04201C)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("نشر القصة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Story Full-Screen Viewer
    activeStory?.let { story ->
        Dialog(
            onDismissRequest = { activeStory = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(story.bgColorHex), Color(0xFF07090D)),
                        ),
                    )
                    .statusBarsPadding()
                    .padding(24.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AvatarBadge(name = story.authorName, colorHex = story.bgColorHex, size = 38.dp)
                        Column {
                            Text(story.authorName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(story.authorHandle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                        }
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
            SirajBottomSheetContainer {
                Text("التعليقات (${freshPost.comments.size})", style = MaterialTheme.typography.titleLarge, color = palette.text)
                if (freshPost.comments.isEmpty()) {
                    Text("لا توجد تعليقات بعد — كن أول من يعلّق.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                } else {
                    freshPost.comments.forEach { c ->
                        Surface(shape = RoundedCornerShape(14.dp), color = palette.elevated, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${c.authorName} · ${c.createdAtLabel}", style = MaterialTheme.typography.labelMedium, color = palette.mint)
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
                        colors = sirajTextFieldColors(),
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        enabled = commentDraft.trim().isNotEmpty(),
                        onClick = {
                            if (vm.addPostComment(freshPost.id, commentDraft)) commentDraft = ""
                        },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.mint, contentColor = Color(0xFF04201C)),
                    ) {
                        Text("إرسال", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
