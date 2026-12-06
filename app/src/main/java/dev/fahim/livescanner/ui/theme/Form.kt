package dev.fahim.livescanner.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The panel's shape language, as opposed to its colours: corner radii and the typeface for words.
 * Every theme shares one form — round cards, pill keys and Manrope — and differs only in palette.
 */
@Immutable
data class FlightDeckForm(
    val uiFont: FontFamily,
    val radiusChip: Dp,
    val radiusControl: Dp,
    val radiusRow: Dp,
    val radiusCard: Dp,
)

/** A radius past half any control's height, which clamps to a semicircle: a pill. */
private val PILL = 100.dp

/**
 * Tower Glass: chips and keys are full pills (a radius past half the height clamps to a semicircle),
 * rows and cards round off like the light mockups.
 */
val GlassForm = FlightDeckForm(
    uiFont = Manrope,
    radiusChip = PILL,
    radiusControl = PILL,
    radiusRow = 16.dp,
    radiusCard = 22.dp,
)

val LocalFlightDeckForm = staticCompositionLocalOf { GlassForm }
