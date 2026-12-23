package nl.rijksoverheid.mgo.sample.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.PathEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.sign

// The values of Android's own activity transitions: see activity_open_enter.xml and the like in the Android SDK.

/** How far the screens slide. */
val ActivitySlideDistance = 96.dp

private const val FADE_MILLIS = 83
private val slide = tween<IntOffset>(
    durationMillis = 450,
    // The interpolator fast_out_extra_slow_in.
    easing = PathEasing(
        PathParser().parsePathString("M 0,0 C 0.05,0 0.133333,0.06 0.166666,0.4 C 0.208333,0.82 0.25,1 1,1").toPath(),
    ),
)

/** Slides like an activity that opens: the new screen moves in from the side and fades in. */
fun AnimatedContentTransitionScope<*>.activityOpenTransition(distance: Int): ContentTransform {
    val enter = slideIntoContainer(SlideDirection.Start, slide) { it.sign * distance } +
        fadeIn(tween(FADE_MILLIS, delayMillis = 50, easing = LinearEasing))
    return enter togetherWith slideOutOfContainer(SlideDirection.Start, slide) { it.sign * distance }
}

/** Slides like an activity that closes: the old screen moves away to the side and fades out. */
fun AnimatedContentTransitionScope<*>.activityCloseTransition(distance: Int): ContentTransform {
    val exit = slideOutOfContainer(SlideDirection.End, slide) { it.sign * distance } +
        fadeOut(tween(FADE_MILLIS, delayMillis = 35, easing = LinearEasing))
    return slideIntoContainer(SlideDirection.End, slide) { it.sign * distance } togetherWith exit
}
