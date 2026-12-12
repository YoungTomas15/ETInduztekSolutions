package duoc.induzteksolutions.view.utils

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import kotlin.math.roundToInt

private const val DURACION_ENTRADA_MS = 500
private const val DURACION_NAVEGACION_MS = 400

/** El formulario aparece con fundido y deslizamiento. Al girar el teléfono no se repite. */
@Composable
fun AnimacionEntradaFormulario(content: @Composable AnimatedVisibilityScope.() -> Unit) {
    var visible by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(DURACION_ENTRADA_MS)) + slideInVertically(tween(DURACION_ENTRADA_MS)) { altura -> altura / 2 },
        content = content
    )
}

/** Animación infinita para el logo: pulso de escala más una rotación suave. */
@Composable
fun Modifier.pulsoYRotacion(): Modifier {
    val transicion = rememberInfiniteTransition(label = "pulsoYRotacion")
    val escala by transicion.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "escala"
    )
    val rotacion by transicion.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "rotacion"
    )
    return this.graphicsLayer {
        scaleX = escala
        scaleY = escala
        rotationZ = rotacion
    }
}

val navEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(DURACION_NAVEGACION_MS)) +
        fadeIn(tween(DURACION_NAVEGACION_MS))
}

val navExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(DURACION_NAVEGACION_MS)) +
        fadeOut(tween(DURACION_NAVEGACION_MS))
}

val navPopEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(DURACION_NAVEGACION_MS)) +
        fadeIn(tween(DURACION_NAVEGACION_MS))
}

val navPopExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(DURACION_NAVEGACION_MS)) +
        fadeOut(tween(DURACION_NAVEGACION_MS))
}

/** Sacude el formulario y vibra cada vez que aumenta el número de intentos fallidos. */
@Composable
fun Modifier.sacudirAlFallar(intentosFallidos: Int): Modifier {
    val desplazamiento = remember { Animatable(0f) }
    val vibracion = LocalHapticFeedback.current
    LaunchedEffect(intentosFallidos) {
        if (intentosFallidos > 0) {
            vibracion.performHapticFeedback(HapticFeedbackType.LongPress)
            listOf(18f, -18f, 12f, -12f, 6f, 0f).forEach { posicionX ->
                desplazamiento.animateTo(posicionX, animationSpec = tween(durationMillis = 40))
            }
        }
    }
    return this.offset { IntOffset(desplazamiento.value.roundToInt(), 0) }
}
