package com.app.sirajmessenger.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.app.sirajmessenger.SirajViewModel
import com.app.sirajmessenger.data.calls.CallPhase
import com.app.sirajmessenger.data.calls.IncomingCallOffer
import com.app.sirajmessenger.data.calls.SirajCallEngine
import com.app.sirajmessenger.data.model.CallType
import com.app.sirajmessenger.data.model.SirajPipSnapMath
import com.app.sirajmessenger.data.security.ScreenshotRoastEvent
import com.app.sirajmessenger.ui.components.AvatarBadge
import com.app.sirajmessenger.ui.components.CallVoiceHaloCanvas
import com.app.sirajmessenger.ui.components.StatusChip
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import org.webrtc.RendererCommon
import org.webrtc.SurfaceViewRenderer
import kotlin.math.roundToInt

/**
 * Full-bleed Matte Stealth WebRTC Audio/Video Call Screen with one-handed translucent control dock.
 */
@Composable
fun CallScreen(
    vm: SirajViewModel,
    onCallEnded: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val call by vm.activeCallState.collectAsState()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF080A0E), Color(0xFF0E141E), Color(0xFF080A0E)),
                ),
            ),
    ) {
        val containerW = with(density) { maxWidth.toPx() }
        val containerH = with(density) { maxHeight.toPx() }
        val pipW = with(density) { 108.dp.toPx() }
        val pipH = with(density) { 148.dp.toPx() }
        val marginX = with(density) { 16.dp.toPx() }
        val topSafeY = with(density) { 88.dp.toPx() }
        val bottomSafeY = with(density) { 196.dp.toPx() }

        var pipX by remember(containerW) { mutableFloatStateOf((containerW - pipW - marginX).coerceAtLeast(marginX)) }
        var pipY by remember { mutableFloatStateOf(topSafeY) }
        val animPipOffset by animateIntOffsetAsState(
            targetValue = IntOffset(pipX.roundToInt(), pipY.roundToInt()),
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f),
            label = "magneticPipSnap",
        )

        if (call.callType == CallType.VIDEO && call.remoteVideoActive) {
            SirajVideoSurfaceView(
                engine = vm.callEngine,
                isLocal = false,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f)),
            )
        }

        if (call.callType == CallType.VIDEO && call.cameraEnabled) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, palette.mint.copy(alpha = 0.65f)),
                modifier = Modifier
                    .offset { animPipOffset }
                    .size(width = 108.dp, height = 148.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .pointerInput(containerW, containerH) {
                        detectDragGestures(
                            onDragEnd = {
                                val snapped = SirajPipSnapMath.snapToNearestCorner(
                                    x = pipX, y = pipY,
                                    containerWidth = containerW, containerHeight = containerH,
                                    pipWidth = pipW, pipHeight = pipH,
                                    marginX = marginX, topSafeY = topSafeY, bottomSafeY = bottomSafeY,
                                )
                                pipX = snapped.x
                                pipY = snapped.y
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val clamped = SirajPipSnapMath.clamp(
                                    x = pipX + dragAmount.x, y = pipY + dragAmount.y,
                                    containerWidth = containerW, containerHeight = containerH,
                                    pipWidth = pipW, pipHeight = pipH,
                                    marginX = marginX, topSafeY = topSafeY, bottomSafeY = bottomSafeY,
                                )
                                pipX = clamped.x
                                pipY = clamped.y
                            },
                        )
                    },
            ) {
                SirajVideoSurfaceView(
                    engine = vm.callEngine,
                    isLocal = true,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusChip(
                    text = if (call.callType == CallType.VIDEO) "مكالمة فيديو مشفّرة · E2EE" else "مكالمة صوتية مشفّرة · E2EE",
                    mint = true,
                )
                Text(
                    text = when (call.phase) {
                        CallPhase.DIALING -> "جارٍ الاتصال…"
                        CallPhase.NEGOTIATING -> "جارٍ تأمين المكالمة…"
                        CallPhase.CONNECTED -> "متصل الآن"
                        CallPhase.RECONNECTING -> "جارٍ إعادة الاتصال…"
                        CallPhase.ENDED -> "انتهت المكالمة"
                        CallPhase.IDLE -> "جاهز"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.nightMuted,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CallVoiceHaloCanvas(
                    active = call.phase == CallPhase.CONNECTED || call.phase == CallPhase.DIALING || call.phase == CallPhase.NEGOTIATING,
                ) {
                    AvatarBadge(
                        name = call.peerName.ifBlank { "ظل" },
                        colorHex = 0xFF1E293BL,
                        size = 104.dp,
                        ringColor = palette.mint.copy(alpha = 0.65f),
                    )
                }
                Text(
                    text = call.peerName.ifBlank { "مكالمة ظل" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.nightText,
                )
                if (call.peerHandle.isNotBlank()) {
                    Text(call.peerHandle, style = MaterialTheme.typography.bodyMedium, color = palette.nightMuted)
                }
                Text(
                    text = SirajCallEngine.formatCallDuration(call.elapsedSeconds),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Monospace,
                    color = palette.mint,
                )
                if (call.statusNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xCC10141C),
                        border = BorderStroke(1.dp, Color(0x18FFFFFF)),
                    ) {
                        Text(
                            text = call.statusNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.nightMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                call.error?.let { err ->
                    Text(err, color = palette.danger, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }
            }

            // Translucent one-handed stealth control dock
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xDC10141C),
                border = BorderStroke(1.dp, Color(0x18FFFFFF)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        CallControlTile(
                            icon = if (call.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            label = if (call.muted) "مكتوم" else "الميكروفون",
                            active = call.muted,
                            onClick = { vm.callEngine.toggleMute() },
                        )
                        CallControlTile(
                            icon = if (call.speakerOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            label = if (call.speakerOn) "مكبّر الصوت" else "سماعة الأذن",
                            active = call.speakerOn,
                            onClick = { vm.callEngine.toggleSpeaker() },
                        )
                        if (call.callType == CallType.VIDEO) {
                            CallControlTile(
                                icon = if (call.cameraEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                                label = if (call.cameraEnabled) "الكاميرا" else "مغلقة",
                                active = !call.cameraEnabled,
                                onClick = { vm.callEngine.toggleCamera() },
                            )
                            if (call.cameraEnabled) {
                                CallControlTile(
                                    icon = Icons.Rounded.Cameraswitch,
                                    label = "تبديل",
                                    active = false,
                                    onClick = { vm.callEngine.switchCamera() },
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            vm.endActiveCall()
                            onCallEnded()
                        },
                        shape = CircleShape,
                        color = palette.danger,
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = "إنهاء المكالمة", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SirajVideoSurfaceView(
    engine: SirajCallEngine,
    isLocal: Boolean,
    modifier: Modifier = Modifier,
) {
    DisposableEffect(isLocal) {
        onDispose {
            if (isLocal) engine.attachLocalVideoSink(null) else engine.attachRemoteVideoSink(null)
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            SurfaceViewRenderer(ctx).apply {
                val egl = engine.eglContext()
                if (egl != null) {
                    runCatching {
                        init(egl, null)
                        setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                        setEnableHardwareScaler(true)
                        setMirror(isLocal)
                        setZOrderMediaOverlay(isLocal)
                    }
                }
                if (isLocal) engine.attachLocalVideoSink(this) else engine.attachRemoteVideoSink(this)
            }
        },
        onRelease = { view ->
            if (isLocal) engine.attachLocalVideoSink(null) else engine.attachRemoteVideoSink(null)
            runCatching { view.release() }
        },
    )
}

@Composable
private fun CallControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (active) Color(0xFFE2E8F0) else Color(0xFF171D28),
            border = BorderStroke(1.dp, Color(0x1FFFFFFF)),
            modifier = Modifier.size(54.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) Color(0xFF080A0E) else palette.nightText,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.nightMuted)
    }
}

/**
 * Full-screen incoming call ringing overlay shown over any active screen when a peer calls.
 */
@Composable
fun IncomingCallOverlay(
    offer: IncomingCallOffer,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF080A0E))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip(
                    text = if (offer.callType == CallType.VIDEO) "مكالمة فيديو واردة" else "مكالمة صوتية واردة",
                    mint = true,
                )
                Text("يرنّ الآن…", style = MaterialTheme.typography.bodyMedium, color = palette.nightMuted)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CallVoiceHaloCanvas(active = true) {
                    AvatarBadge(
                        name = offer.callerName,
                        colorHex = 0xFF0D9488L,
                        size = 104.dp,
                        ringColor = palette.mint,
                    )
                }
                Text(offer.callerName, style = MaterialTheme.typography.headlineMedium, color = palette.nightText)
                if (offer.callerHandle.isNotBlank()) {
                    Text(offer.callerHandle, style = MaterialTheme.typography.bodyMedium, color = palette.nightMuted)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onDecline,
                        shape = CircleShape,
                        color = palette.danger,
                        modifier = Modifier.size(66.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = "رفض", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    Text("رفض", style = MaterialTheme.typography.labelLarge, color = palette.nightText)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onAccept,
                        shape = CircleShape,
                        color = palette.mint,
                        modifier = Modifier.size(66.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (offer.callType == CallType.VIDEO) Icons.Rounded.Videocam else Icons.Rounded.Call,
                                contentDescription = "رد",
                                tint = Color(0xFF04201C),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Text("رد الآن", style = MaterialTheme.typography.labelLarge, color = palette.nightText)
                }
            }
        }
    }
}

/**
 * Sharp floating Matte Stealth card for SirajScreenshotRoastEngine notifications.
 */
@Composable
fun ScreenshotRoastDialog(
    event: ScreenshotRoastEvent,
    onDismiss: () -> Unit,
) {
    val palette = LocalSirajPalette.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.mint.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.mintSoft)
                            .border(1.dp, palette.mint.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.mint, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "حماية لقطة الشاشة · #${event.attemptNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mint,
                        )
                        Text(
                            text = "كشفناك! 😏",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.text,
                        )
                    }
                }
                Text(
                    text = event.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.text,
                )
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.primaryInk,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                ) {
                    Text("خلاص بطّلت 😅", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
