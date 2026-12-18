package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AvatarState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.GateObsidian
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HexagonGateBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "hexGlow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hexAlpha"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(GateObsidian, Color(0xFF16040A), GateObsidian)
                )
            )
    ) {
        val radius = 38.dp.toPx()
        val dx = radius * 1.5f
        val dy = radius * 1.732f
        val cols = (size.width / dx).toInt() + 2
        val rows = (size.height / dy).toInt() + 2

        for (col in 0..cols) {
            for (row in 0..rows) {
                val cx = col * dx
                val cy = row * dy + if (col % 2 == 1) dy / 2f else 0f
                val path = Path()
                for (i in 0..5) {
                    val angle = Math.toRadians((60 * i).toDouble())
                    val px = cx + (radius * 0.92f) * cos(angle).toFloat()
                    val py = cy + (radius * 0.92f) * sin(angle).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                val distRatio = 1f - ((cy / size.height).coerceIn(0f, 1f) * 0.45f)
                drawPath(
                    path = path,
                    color = GateCrimson.copy(alpha = glowAlpha * distRatio),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun AnimatedPriyaAvatar(
    avatarRes: Int,
    avatarState: AvatarState,
    rmsLevel: Float = 0f,
    size: Dp = 200.dp,
    accentPrimary: Color = NeonViolet,
    accentSecondary: Color = NeonCyan,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "priyaRings")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (avatarState) {
                    AvatarState.LISTENING -> 900
                    AvatarState.SPEAKING -> 700
                    AvatarState.THINKING -> 1100
                    AvatarState.STANDBY -> 2400
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000)
        ),
        label = "spin"
    )

    val dynamicBoost = when (avatarState) {
        AvatarState.LISTENING -> 0.08f + (rmsLevel * 0.14f)
        AvatarState.SPEAKING -> 0.06f + (pulse * 0.10f)
        AvatarState.THINKING -> 0.05f
        AvatarState.STANDBY -> 0.02f * pulse
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerR = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Ambient radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentPrimary.copy(alpha = 0.28f + dynamicBoost),
                        NeonPink.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerR
                ),
                radius = outerR
            )

            // Outer rotating multi-color cyber arc
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(accentPrimary, NeonPink, accentSecondary, NeonBlue, accentPrimary)
                ),
                startAngle = rotation,
                sweepAngle = 290f,
                useCenter = false,
                style = Stroke(width = 3.5.dp.toPx()),
                topLeft = Offset(center.x - outerR * 0.88f, center.y - outerR * 0.88f),
                size = androidx.compose.ui.geometry.Size(outerR * 1.76f, outerR * 1.76f)
            )

            // Reactive inner ring
            drawCircle(
                color = when (avatarState) {
                    AvatarState.LISTENING -> NeonCyan.copy(alpha = 0.75f)
                    AvatarState.SPEAKING -> NeonPink.copy(alpha = 0.75f)
                    AvatarState.THINKING -> AmberWarning.copy(alpha = 0.7f)
                    AvatarState.STANDBY -> accentPrimary.copy(alpha = 0.45f)
                },
                radius = outerR * (0.76f + dynamicBoost * 0.25f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Image(
            painter = painterResource(id = avatarRes),
            contentDescription = "Priya AI Avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.72f)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(accentSecondary, NeonPink, accentPrimary)),
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun SampleAiNoticeBanner(
    isLiveGeminiConnected: Boolean,
    modifier: Modifier = Modifier,
    onOpenSettings: (() -> Unit)? = null
) {
    if (isLiveGeminiConnected) return
    Surface(
        onClick = { onOpenSettings?.invoke() },
        enabled = onOpenSettings != null,
        modifier = modifier.fillMaxWidth(),
        color = AmberWarning.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Sample AI mode notice",
                tint = AmberWarning,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.ai_placeholder_notice),
                style = MaterialTheme.typography.bodyMedium,
                color = AmberWarning,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CosmicBorder,
    containerColor: Color = CosmicSurface,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        content()
    }
}
