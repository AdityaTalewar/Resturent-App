package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GsapEase
import com.example.ui.theme.LocalReduceMotion

/**
 * Interactive Pan & Zoom Compose Canvas Map showing real-time kitchen-to-home route
 * and animated courier scooter beacon.
 */
@Composable
fun InteractiveDeliveryMap(
    kitchenName: String,
    kitchenX: Float,
    kitchenY: Float,
    routeProgress: Float,
    etaMinutes: Int,
    driverName: String,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val animatedProgress by animateFloatAsState(
        targetValue = routeProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 850, easing = GsapEase.Power3Out),
        label = "driverProgress"
    )

    val infinite = rememberInfiniteTransition(label = "courierPulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (reduceMotion) 1f else 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val mapBg = MaterialTheme.colorScheme.surfaceVariant
    val blockColor = MaterialTheme.colorScheme.surface
    val roadColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val riverColor = Color(0xFF4CA6D8).copy(alpha = 0.25f)
    val parkColor = secondaryColor.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(mapBg)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    zoom = (zoom * gestureZoom).coerceIn(1f, 2.4f)
                    panX = (panX + pan.x).coerceIn(-180f, 180f)
                    panY = (panY + pan.y).coerceIn(-140f, 140f)
                }
            }
            .testTag("interactive_delivery_map")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = panX
                    translationY = panY
                }
        ) {
            val w = size.width
            val h = size.height

            // Park zones
            drawRoundRect(
                color = parkColor,
                topLeft = Offset(w * 0.08f, h * 0.55f),
                size = Size(w * 0.24f, h * 0.30f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = parkColor,
                topLeft = Offset(w * 0.68f, h * 0.12f),
                size = Size(w * 0.22f, h * 0.25f),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // Stylized river ribbon
            val river = Path().apply {
                moveTo(0f, h * 0.85f)
                cubicTo(w * 0.32f, h * 0.72f, w * 0.55f, h * 0.96f, w, h * 0.78f)
            }
            drawPath(
                path = river,
                color = riverColor,
                style = Stroke(width = 28f, cap = StrokeCap.Round)
            )

            // City blocks
            val blocks = listOf(
                Offset(w * 0.10f, h * 0.14f) to Size(w * 0.18f, h * 0.18f),
                Offset(w * 0.34f, h * 0.14f) to Size(w * 0.22f, h * 0.22f),
                Offset(w * 0.42f, h * 0.48f) to Size(w * 0.20f, h * 0.22f),
                Offset(w * 0.72f, h * 0.46f) to Size(w * 0.18f, h * 0.24f)
            )
            blocks.forEach { (topLeft, sz) ->
                drawRoundRect(
                    color = blockColor,
                    topLeft = topLeft,
                    size = sz,
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            // Road grid
            for (i in 1..4) {
                val y = h * (i * 0.2f)
                drawLine(roadColor, Offset(0f, y), Offset(w, y), strokeWidth = 5f)
            }
            for (i in 1..4) {
                val x = w * (i * 0.2f)
                drawLine(roadColor, Offset(x, 0f), Offset(x, h), strokeWidth = 5f)
            }

            // Route endpoints
            val start = Offset(w * kitchenX, h * kitchenY)
            val end = Offset(w * 0.82f, h * 0.68f)
            val control = Offset(w * 0.52f, h * 0.18f)

            // Dashed full route path
            val fullRoute = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(control.x, control.y, end.x, end.y)
            }
            drawPath(
                path = fullRoute,
                color = primaryColor.copy(alpha = 0.28f),
                style = Stroke(
                    width = 9f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )
            )

            // Active traveled route path sampled along quadratic bezier
            val steps = 32
            val activeSteps = (steps * animatedProgress).toInt().coerceAtLeast(1)
            val activePath = Path().apply {
                moveTo(start.x, start.y)
                for (i in 1..activeSteps) {
                    val t = i.toFloat() / steps.toFloat()
                    val oneMinus = 1f - t
                    val px = oneMinus * oneMinus * start.x + 2 * oneMinus * t * control.x + t * t * end.x
                    val py = oneMinus * oneMinus * start.y + 2 * oneMinus * t * control.y + t * t * end.y
                    lineTo(px, py)
                }
            }
            drawPath(
                path = activePath,
                color = primaryColor,
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )

            // Kitchen Pin
            drawCircle(color = secondaryColor, radius = 16f, center = start)
            drawCircle(color = Color.White, radius = 7f, center = start)

            // Home Destination Pin
            drawCircle(color = Color(0xFF1F2937), radius = 16f, center = end)
            drawCircle(color = Color(0xFFFBBF24), radius = 7f, center = end)

            // Animated Driver Position on quadratic curve
            val t = animatedProgress
            val omt = 1f - t
            val driverPos = Offset(
                x = omt * omt * start.x + 2 * omt * t * control.x + t * t * end.x,
                y = omt * omt * start.y + 2 * omt * t * control.y + t * t * end.y
            )

            // Pulsing halo
            drawCircle(
                color = primaryColor.copy(alpha = (2.0f - pulseScale).coerceIn(0f, 0.35f)),
                radius = 22f * pulseScale,
                center = driverPos
            )
            drawCircle(color = Color.White, radius = 18f, center = driverPos)
            drawCircle(color = primaryColor, radius = 13f, center = driverPos)
        }

        // Top-left live kitchen -> home badge
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                )
                Column {
                    Text(
                        text = kitchenName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (etaMinutes > 0) "$driverName • ETA $etaMinutes min (Pinch/Drag)" else "Arrived at Door",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Bottom-left driver beacon legend
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TwoWheeler,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${(animatedProgress * 100).toInt()}% En Route",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        // Reset Pan/Zoom button
        FilledTonalIconButton(
            onClick = {
                zoom = 1f
                panX = 0f
                panY = 0f
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .size(48.dp)
                .testTag("map_reset_button")
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "Recenter Map"
            )
        }
    }
}
