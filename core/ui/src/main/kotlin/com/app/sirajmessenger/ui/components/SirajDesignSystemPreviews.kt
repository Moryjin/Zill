package com.app.sirajmessenger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.sirajmessenger.data.model.AppThemeMode
import com.app.sirajmessenger.data.model.ChatMessage
import com.app.sirajmessenger.data.model.MessageDeliveryStatus
import com.app.sirajmessenger.data.model.ReplyReference
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.SirajTheme

private val sampleIncoming = ChatMessage(
    id = "preview-in-1",
    fromMe = false,
    text = "أهلاً! هل وصلتك الرسالة المشفّرة عبر الشبكة المحلية دون اتصال بالإنترنت؟ جربت إرسال نص عربي طويل للتأكد من توازن الفقاعة والهوامش.",
    createdAtLabel = "10:42",
    createdAtMs = 1_700_000_000_000L,
    deliveryStatus = MessageDeliveryStatus.DELIVERED,
)

private val sampleOutgoing = ChatMessage(
    id = "preview-out-1",
    fromMe = true,
    text = "نعم وصلت فوراً وبوضوح تام، والتشفير الطرفي مفعّل مع المؤقت الذاتي.",
    createdAtLabel = "10:43",
    createdAtMs = 1_700_000_060_000L,
    replyTo = ReplyReference(
        id = "preview-in-1",
        text = "هل وصلتك الرسالة المشفّرة عبر الشبكة المحلية دون اتصال بالإنترنت؟",
        fromMe = false,
    ),
    reactions = listOf("👍", "🔒"),
    expiresAtMs = 1_700_086_400_000L,
    deliveryStatus = MessageDeliveryStatus.READ,
)

@Composable
private fun PreviewConversationSample(
    themeMode: AppThemeMode,
    draftText: String,
) {
    SirajTheme(themeMode = themeMode, isRtl = true) {
        val palette = LocalSirajPalette.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.background),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                SirajDateDivider(label = "اليوم")
                SirajMessageBubble(
                    message = sampleIncoming,
                    groupedWithPrev = false,
                    groupedWithNext = false,
                    onLongPress = {},
                    onSwipeReply = {},
                    onReactionTap = {},
                )
                SirajMessageBubble(
                    message = sampleOutgoing,
                    groupedWithPrev = false,
                    groupedWithNext = false,
                    onLongPress = {},
                    onSwipeReply = {},
                    onReactionTap = {},
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SirajTypingDots()
                    Text("يكتب الآن…", color = palette.mint)
                }
            }
            SirajChatComposer(
                text = draftText,
                onTextChange = {},
                replyPreview = null,
                onClearReply = {},
                editingPreview = null,
                onCancelEdit = {},
                onOpenTools = {},
                onStartVoice = {},
                onSend = {},
            )
        }
    }
}

@Preview(name = "Zill Bubbles · Dark", showBackground = true, widthDp = 360)
@Composable
private fun PreviewZillDark() {
    PreviewConversationSample(themeMode = AppThemeMode.DARK, draftText = "")
}

@Preview(name = "Zill Bubbles · Light", showBackground = true, widthDp = 360)
@Composable
private fun PreviewZillLight() {
    PreviewConversationSample(themeMode = AppThemeMode.LIGHT, draftText = "رسالة جاهزة للإرسال")
}

@Preview(name = "Zill Bubbles · AMOLED", showBackground = true, widthDp = 360)
@Composable
private fun PreviewZillAmoled() {
    PreviewConversationSample(themeMode = AppThemeMode.AMOLED, draftText = "")
}

@Preview(name = "Zill Bubbles · 200% Font", showBackground = true, widthDp = 360, fontScale = 2.0f)
@Composable
private fun PreviewZillLargeFont() {
    PreviewConversationSample(themeMode = AppThemeMode.DARK, draftText = "اختبار تكبير الخط")
}

@Preview(name = "Zill Chat List Skeleton · Dark", showBackground = true, widthDp = 360)
@Composable
private fun PreviewZillSkeleton() {
    SirajTheme(themeMode = AppThemeMode.DARK, isRtl = true) {
        val palette = LocalSirajPalette.current
        Column(modifier = Modifier.background(palette.background)) {
            SirajChatListSkeleton(count = 5)
        }
    }
}
