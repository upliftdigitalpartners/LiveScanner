package dev.fahim.livescanner.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/** Design tokens for the current (day or night) treatment. */
val LocalFlightDeck = staticCompositionLocalOf { DayPalette }

/** Shorthand: `FlightDeck.cyan` inside any composable. */
val FlightDeck: FlightDeckPalette
    @Composable get() = LocalFlightDeck.current

@Composable
fun LiveScannerTheme(
    mode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val palette = animatedPalette(paletteFor(mode))
    // Corners ease between square and round alongside the colour fade; the typeface swaps at once,
    // as there is no in-between of two fonts worth looking at.
    val target = formFor(mode)
    val fade = tween<Dp>(THEME_FADE_MS, easing = FastOutSlowInEasing)
    val chip by animateDpAsState(target.radiusChip, fade, label = "chip")
    val control by animateDpAsState(target.radiusControl, fade, label = "control")
    val row by animateDpAsState(target.radiusRow, fade, label = "row")
    val card by animateDpAsState(target.radiusCard, fade, label = "card")
    val form = FlightDeckForm(target.uiFont, chip, control, row, card)

    // Material 3 still backs a few stock components (dialogs, text fields, sliders); map the
    // tokens onto its scheme so nothing falls back to purple.
    val scheme = if (palette.light) lightColorScheme(
        primary = palette.cyan,
        onPrimary = palette.panel,
        primaryContainer = palette.cyanBg,
        onPrimaryContainer = palette.cyan,
        secondary = palette.green,
        onSecondary = palette.panel,
        tertiary = palette.amber,
        onTertiary = palette.panel,
        background = palette.bg,
        onBackground = palette.text,
        surface = palette.panel,
        onSurface = palette.text,
        surfaceVariant = palette.panelAlt,
        onSurfaceVariant = palette.textDim,
        error = palette.red,
        onError = palette.panel,
        outline = palette.stroke,
        outlineVariant = palette.strokeDim,
    ) else darkColorScheme(
        primary = palette.cyan,
        onPrimary = palette.bg,
        primaryContainer = palette.cyanBg,
        onPrimaryContainer = palette.cyan,
        secondary = palette.green,
        onSecondary = palette.bg,
        tertiary = palette.amber,
        onTertiary = palette.bg,
        background = palette.bg,
        onBackground = palette.text,
        surface = palette.panel,
        onSurface = palette.text,
        surfaceVariant = palette.panelAlt,
        onSurfaceVariant = palette.textDim,
        error = palette.red,
        onError = palette.bg,
        outline = palette.stroke,
        outlineVariant = palette.strokeDim,
    )

    // Every stock Material style is re-pointed at the theme's word face (B612 Mono, or Manrope on
    // the light panel) so dialogs and text fields match without each call site having to say so.
    val base = TextStyle(fontFamily = form.uiFont)
    val typography = Typography(
        displayLarge = base.copy(fontSize = FdType.ident),
        displayMedium = base.copy(fontSize = FdType.frequency),
        displaySmall = base.copy(fontSize = FdType.wordmark),
        headlineLarge = base.copy(fontSize = FdType.wordmark),
        headlineMedium = base.copy(fontSize = FdType.screenTitle),
        headlineSmall = base.copy(fontSize = FdType.screenTitle, letterSpacing = FdTracking.title),
        titleLarge = base.copy(fontSize = FdType.screenTitle),
        titleMedium = base.copy(fontSize = FdType.rowTitle),
        titleSmall = base.copy(fontSize = FdType.rowTitle),
        bodyLarge = base.copy(fontSize = FdType.body),
        bodyMedium = base.copy(fontSize = FdType.body),
        bodySmall = base.copy(fontSize = FdType.control),
        labelLarge = base.copy(fontSize = FdType.control, letterSpacing = FdTracking.control),
        labelMedium = base.copy(fontSize = FdType.control),
        labelSmall = base.copy(fontSize = FdType.sectionLabel),
    )

    CompositionLocalProvider(LocalFlightDeck provides palette, LocalFlightDeckForm provides form) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            content = content,
        )
    }
}

/** A theme change is a dimmer turning, not a cut: every token fades across together. */
private const val THEME_FADE_MS = 420

@Composable
private fun animatedPalette(target: FlightDeckPalette): FlightDeckPalette {
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (target == to) return@LaunchedEffect
        // Start from what is on screen right now, so a second tap mid-fade does not jump.
        from = lerpPalette(from, to, progress.value)
        to = target
        progress.snapTo(0f)
        progress.animateTo(1f, tween(THEME_FADE_MS, easing = FastOutSlowInEasing))
    }
    val t = progress.value
    return if (t >= 1f) to else lerpPalette(from, to, t)
}

internal fun lerpPalette(a: FlightDeckPalette, b: FlightDeckPalette, t: Float): FlightDeckPalette {
    if (t <= 0f) return a
    if (t >= 1f) return b
    fun c(x: Color, y: Color) = lerp(x, y, t)
    return FlightDeckPalette(
        night = b.night,
        light = b.light,
        bg = c(a.bg, b.bg),
        panel = c(a.panel, b.panel),
        panelAlt = c(a.panelAlt, b.panelAlt),
        stroke = c(a.stroke, b.stroke),
        strokeDim = c(a.strokeDim, b.strokeDim),
        strokeInput = c(a.strokeInput, b.strokeInput),
        textHi = c(a.textHi, b.textHi),
        text = c(a.text, b.text),
        textDim = c(a.textDim, b.textDim),
        textFaint = c(a.textFaint, b.textFaint),
        textGhost = c(a.textGhost, b.textGhost),
        cyan = c(a.cyan, b.cyan),
        cyanBorder = c(a.cyanBorder, b.cyanBorder),
        cyanBg = c(a.cyanBg, b.cyanBg),
        green = c(a.green, b.green),
        greenBorder = c(a.greenBorder, b.greenBorder),
        greenBg = c(a.greenBg, b.greenBg),
        amber = c(a.amber, b.amber),
        amberBorder = c(a.amberBorder, b.amberBorder),
        magenta = c(a.magenta, b.magenta),
        magentaBorder = c(a.magentaBorder, b.magentaBorder),
        red = c(a.red, b.red),
        redBorder = c(a.redBorder, b.redBorder),
        cardTop = c(a.cardTop, b.cardTop),
        cardBottom = c(a.cardBottom, b.cardBottom),
        alertBg = c(a.alertBg, b.alertBg),
        decodeBg = c(a.decodeBg, b.decodeBg),
        transcript = c(a.transcript, b.transcript),
        paraphraseRule = c(a.paraphraseRule, b.paraphraseRule),
        emergencyCallsign = c(a.emergencyCallsign, b.emergencyCallsign),
        meterFloor = c(a.meterFloor, b.meterFloor),
        glyphOff = c(a.glyphOff, b.glyphOff),
        flapFace = c(a.flapFace, b.flapFace),
        flapEdge = c(a.flapEdge, b.flapEdge),
        flapSeam = c(a.flapSeam, b.flapSeam),
    )
}
