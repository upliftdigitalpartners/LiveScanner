package dev.fahim.livescanner.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.fahim.livescanner.R

/** B612 Mono — the ESA cockpit typeface, bundled as TTFs (never fetched at runtime). */
val B612Mono = FontFamily(
    Font(R.font.b612_mono_regular, FontWeight.Normal),
    Font(R.font.b612_mono_bold, FontWeight.Bold),
)

/**
 * Manrope — the dark and light themes' voice for headings, labels and prose. Bundled as four static weights
 * cut from the variable font, so every API level renders the same glyphs. OFL; see
 * licenses/Manrope-OFL.txt. B612 Mono stays on everything that is data.
 */
val Manrope = FontFamily(
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

/**
 * Which family a piece of text uses. `ui` is words — titles, labels, keys, prose — and follows the
 * theme. Data (idents, frequencies, flight levels, tiles, radar tags) is always B612 Mono, written
 * out at the call site.
 */
object FdFont {
    val ui: FontFamily
        @Composable @ReadOnlyComposable get() = LocalFlightDeckForm.current.uiFont
}

/**
 * Type scale. The spec's px values come from a browser prototype and are relative, not dp —
 * every one is raised by 1.3x here, keeping the proportions intact.
 */
object FdType {
    val ident = 39.sp          // 30px — now-playing ident
    val frequency = 33.8.sp    // 26px — now-playing frequency
    val wordmark = 19.5.sp     // 15px — app wordmark
    val screenTitle = 16.9.sp  // 13px
    val rowTitle = 15.6.sp     // 12px
    val body = 14.3.sp         // 11px
    val control = 13.sp        // 10px
    val sectionLabel = 11.7.sp // 9px
    val dataTag = 11.05.sp     // 8.5px — radar tags
    val paraphrase = 12.35.sp  // 9.5px — plain-English line in history
}

/** Tracking (letter spacing) — everything in this UI is uppercase and widely tracked. */
object FdTracking {
    val ident = 1.3.sp
    val wordmark = 2.6.sp
    val title = 1.3.sp
    val control = 1.3.sp
    val section = 2.6.sp
}

/** Spacing and radii, also scaled 1.3x off the prototype. */
object FdDim {
    val gutter = 18.dp          // 14px screen gutter
    val cardPadding = 18.dp     // 14px
    val cardPaddingTight = 16.dp // 12px
    val rowPadding = 13.dp      // 10px
    val controlPaddingV = 11.dp // 7-10px

    // Radii follow the theme: rounded glass on dark and light, square avionics at night.
    val radiusChip: Dp
        @Composable @ReadOnlyComposable get() = LocalFlightDeckForm.current.radiusChip
    val radiusControl: Dp
        @Composable @ReadOnlyComposable get() = LocalFlightDeckForm.current.radiusControl
    val radiusRow: Dp
        @Composable @ReadOnlyComposable get() = LocalFlightDeckForm.current.radiusRow
    val radiusCard: Dp
        @Composable @ReadOnlyComposable get() = LocalFlightDeckForm.current.radiusCard
}
