package com.example.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay

/**
 * GSAP-inspired Choreography Engine for Jetpack Compose.
 * Translates signature GSAP easing curves (Power3.out, Back.out, Elastic, Expo.out)
 * and staggered timeline reveals into smooth Compose motion while honoring Reduce Motion.
 */
object GsapEase {
    val Power3Out: Easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)
    val Power4Out: Easing = CubicBezierEasing(0.165f, 0.84f, 0.44f, 1.0f)
    val ExpoOut: Easing = CubicBezierEasing(0.16f, 1.0f, 0.3f, 1.0f)
    val BackOut: Easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1.0f)
    val SmoothInOut: Easing = CubicBezierEasing(0.65f, 0.0f, 0.35f, 1.0f)
}

/**
 * Staggered entrance reveal akin to `gsap.from(..., { y: 28, opacity: 0, stagger: 0.06, ease: "power3.out" })`.
 */
fun Modifier.gsapStaggerReveal(
    index: Int,
    staggerDelayMs: Int = 55,
    durationMs: Int = 420,
    initialOffsetY: Float = 44f
): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) return@composed this

    val progress = remember(index) { Animatable(0f) }
    LaunchedEffect(index) {
        val cappedDelay = (index.coerceAtMost(8) * staggerDelayMs).toLong()
        delay(cappedDelay)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = GsapEase.Power3Out)
        )
    }

    this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * initialOffsetY
        scaleX = 0.96f + (0.04f * p)
        scaleY = 0.96f + (0.04f * p)
    }
}

/**
 * Tactile spring press micro-interaction akin to GSAP scale bounce on pointer down/up.
 */
fun Modifier.gsapBouncePress(): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "gsapBouncePress"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                }
            )
        }
}

/**
 * Gentle floating levitation loop akin to `gsap.to(el, { y: -6, repeat: -1, yoyo: true })`.
 */
@Composable
fun rememberGsapFloatOffset(amplitudeDp: Float = 5f, durationMs: Int = 2200): Float {
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) return 0f

    val infinite = rememberInfiniteTransition(label = "gsapFloat")
    val value by infinite.animateFloat(
        initialValue = -amplitudeDp,
        targetValue = amplitudeDp,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    return value
}
