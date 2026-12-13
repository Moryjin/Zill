package com.app.sirajmessenger.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.app.sirajmessenger.data.media.VoicePlaybackState
import com.app.sirajmessenger.data.media.VoiceRecordingState
import com.app.sirajmessenger.data.model.MediaAttachment
import com.app.sirajmessenger.data.model.MediaAttachmentType
import com.app.sirajmessenger.data.model.SirajMediaWireCodec
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import com.app.sirajmessenger.ui.theme.tabular
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import java.util.Locale

private fun formatDurationSec(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

private fun formatPlaybackSpeed(speed: Float): String = when {
    speed >= 1.9f -> "2x"
    speed >= 1.4f -> "1.5x"
    else -> "1x"
}

/**
 * Inline Media / Interactive Voice Note / File attachment card rendered alongside message bubbles.
 */
@Composable
fun MessageAttachmentCard(
    messageId: String,
    attachment: MediaAttachment,
    fromMe: Boolean,
    playbackState: VoicePlaybackState,
    onToggleVoice: (String, String) -> Unit,
    onOpenImage: (MediaAttachment) -> Unit,
    onSeekVoice: (String, Float) -> Unit = { _, _ -> },
    onCycleSpeed: () -> Unit = {},
) {
    val palette = LocalSirajPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isThisActive = playbackState.activeMessageId == messageId
    val isThisPlaying = isThisActive && playbackState.isPlaying

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = if (fromMe) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (fromMe) palette.myBubble else palette.theirBubble,
            border = BorderStroke(1.dp, if (fromMe) palette.myBubbleBorder else palette.border),
            modifier = Modifier.fillMaxWidth(0.75f),
        ) {
            when (attachment.type) {
                MediaAttachmentType.IMAGE -> {
                    var bmp by remember(attachment.localPath, attachment.remoteUrl) { mutableStateOf<Bitmap?>(null) }
                    LaunchedEffect(attachment.localPath, attachment.remoteUrl) {
                        bmp = loadAttachmentBitmap(attachment, maxDim = 640)
                    }
                    Column(
                        modifier = Modifier
                            .clickable { onOpenImage(attachment) }
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val imageBitmap = bmp
                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap.asImageBitmap(),
                                contentDescription = attachment.fileName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                                    .clip(RoundedCornerShape(13.dp)),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(palette.surface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Image, contentDescription = null, tint = palette.primary)
                                    Text(
                                        attachment.fileName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        Text(
                            "${attachment.fileName} · ${SirajMediaWireCodec.formatBytes(attachment.sizeBytes)}",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = if (fromMe) palette.myBubbleText.copy(alpha = 0.8f) else palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                MediaAttachmentType.AUDIO -> {
                    val playableSource = attachment.localPath ?: attachment.remoteUrl
                    val bars = remember(attachment.waveform) {
                        attachment.waveform.ifEmpty {
                            listOf(24, 48, 72, 36, 84, 58, 42, 68, 32, 54, 78, 40, 62, 46, 30, 52)
                        }
                    }
                    val activeProgress = if (isThisActive) playbackState.progress.coerceIn(0f, 1f) else 0f
                    val elapsedSec = (attachment.durationSec * activeProgress).toInt()

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                onClick = {
                                    if (!playableSource.isNullOrBlank()) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleVoice(messageId, playableSource)
                                    }
                                },
                                shape = CircleShape,
                                color = if (fromMe) palette.mint else palette.primary,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isThisPlaying) "إيقاف الصوت" else "تشغيل الصوت",
                                        tint = if (fromMe) Color(0xFF04201C) else palette.primaryInk,
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                // Interactive LTR waveform supporting tap-to-seek and horizontal scrubbing
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp)
                                        .pointerInput(messageId, isThisActive, playableSource) {
                                            detectTapGestures { offset ->
                                                val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                if (isThisActive) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onSeekVoice(messageId, fraction)
                                                } else if (!playableSource.isNullOrBlank()) {
                                                    onToggleVoice(messageId, playableSource)
                                                }
                                            }
                                        }
                                        .pointerInput(messageId, isThisActive) {
                                            detectHorizontalDragGestures { change, _ ->
                                                if (isThisActive) {
                                                    change.consume()
                                                    val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    onSeekVoice(messageId, fraction)
                                                }
                                            }
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    bars.forEachIndexed { idx, amp ->
                                        val barFraction = (idx + 1).toFloat() / bars.size.toFloat()
                                        val filled = isThisActive && barFraction <= activeProgress
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(((amp.coerceIn(16, 100) / 100f) * 24f).dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(
                                                    when {
                                                        filled -> palette.mint
                                                        fromMe -> palette.myBubbleText.copy(alpha = 0.45f)
                                                        else -> palette.muted.copy(alpha = 0.45f)
                                                    },
                                                ),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isThisActive) {
                                            "${formatDurationSec(elapsedSec)} / ${formatDurationSec(attachment.durationSec)}"
                                        } else {
                                            formatDurationSec(attachment.durationSec)
                                        },
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = if (fromMe) palette.myBubbleText.copy(alpha = 0.78f) else palette.muted,
                                    )
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onCycleSpeed()
                                        },
                                        shape = RoundedCornerShape(99.dp),
                                        color = if (isThisActive && playbackState.speed > 1.0f) {
                                            palette.mintSoft
                                        } else {
                                            palette.background.copy(alpha = 0.4f)
                                        },
                                        border = BorderStroke(
                                            0.5.dp,
                                            if (isThisActive && playbackState.speed > 1.0f) palette.mint.copy(alpha = 0.5f) else palette.border,
                                        ),
                                    ) {
                                        Text(
                                            text = formatPlaybackSpeed(playbackState.speed),
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isThisActive && playbackState.speed > 1.0f) {
                                                palette.mint
                                            } else if (fromMe) {
                                                palette.myBubbleText
                                            } else {
                                                palette.text
                                            },
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                MediaAttachmentType.FILE, MediaAttachmentType.VIDEO -> {
                    Row(
                        modifier = Modifier
                            .clickable { openLocalAttachmentExternally(context, attachment) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.InsertDriveFile,
                            contentDescription = null,
                            tint = if (fromMe) palette.myBubbleText else palette.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                attachment.fileName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (fromMe) palette.myBubbleText else palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "${attachment.mimeType} · ${SirajMediaWireCodec.formatBytes(attachment.sizeBytes)}",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = if (fromMe) palette.myBubbleText.copy(alpha = 0.75f) else palette.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "فتح الملف",
                            tint = if (fromMe) palette.mint else palette.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean matte Voice Recording Bar replacing the composer in the thumb zone while capturing M4A audio.
 */
@Composable
fun VoiceRecordingLiveBar(
    recording: VoiceRecordingState,
    onCancel: () -> Unit,
    onSendVoice: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Surface(
        color = palette.surface,
        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconButton(onClick = onCancel, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.Delete, contentDescription = "إلغاء التسجيل", tint = palette.danger)
            }
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(palette.danger),
            )
            Text(
                text = formatDurationSec(recording.elapsedSeconds),
                style = MaterialTheme.typography.labelLarge.tabular(),
                fontWeight = FontWeight.SemiBold,
                color = palette.text,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val live = recording.liveWaveform.takeLast(20)
                    if (live.isEmpty()) {
                        repeat(12) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(palette.danger.copy(alpha = 0.5f)),
                            )
                        }
                    } else {
                        live.forEach { amp ->
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(((amp.coerceIn(15, 100) / 100f) * 18f).dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(palette.danger),
                            )
                        }
                    }
                }
            }
            Surface(
                onClick = onSendVoice,
                shape = CircleShape,
                color = palette.mint,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "إرسال الرسالة الصوتية",
                        tint = Color(0xFF04201C),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/**
 * Full-Screen Image Viewer Dialog.
 */
@Composable
fun FullScreenImageViewerDialog(
    attachment: MediaAttachment,
    onDismiss: () -> Unit,
) {
    var bmp by remember(attachment) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(attachment) {
        bmp = loadAttachmentBitmap(attachment, maxDim = 1600)
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f)),
        ) {
            val loaded = bmp
            if (loaded != null) {
                Image(
                    bitmap = loaded.asImageBitmap(),
                    contentDescription = attachment.fileName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                )
            } else {
                Text(
                    attachment.fileName,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.16f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                }
            }
            Text(
                "${attachment.fileName} · ${SirajMediaWireCodec.formatBytes(attachment.sizeBytes)}",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall.tabular(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(20.dp),
            )
        }
    }
}

private suspend fun loadAttachmentBitmap(attachment: MediaAttachment, maxDim: Int): Bitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            val local = attachment.localPath?.let { File(it) }
            if (local != null && local.exists()) {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(local.absolutePath, opts)
                var sample = 1
                val largest = maxOf(opts.outWidth, opts.outHeight).coerceAtLeast(1)
                while (largest / sample > maxDim) sample *= 2
                BitmapFactory.decodeFile(local.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
            } else if (!attachment.remoteUrl.isNullOrBlank()) {
                URL(attachment.remoteUrl).openStream().use { BitmapFactory.decodeStream(it) }
            } else null
        }.getOrNull()
    }

private fun openLocalAttachmentExternally(context: Context, attachment: MediaAttachment) {
    val file = attachment.localPath?.let { File(it) } ?: return
    if (!file.exists()) return
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, attachment.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, attachment.fileName))
    }
}
