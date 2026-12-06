package dev.fahim.livescanner.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Which palette the panel wears. Stored by name, so the order here can change freely. */
enum class ThemeMode { DARK, LIGHT, NIGHT }

/**
 * Flight Deck design tokens. Hex values are fixed by the design spec — do not "improve" them.
 *
 * Night is not a filter over Day: it is a second palette that collapses the accent hues onto a
 * red/amber monochrome so the screen stays usable as a red-light cockpit instrument at night.
 * Light is the daytime white panel: the same roles, with every accent darkened until it reads on
 * white.
 */
@Immutable
data class FlightDeckPalette(
    val night: Boolean,
    /** Dark ink on a white panel: glow effects are off and bar icons go dark. */
    val light: Boolean,
    // Surfaces
    val bg: Color,
    val panel: Color,
    val panelAlt: Color,
    // Lines
    val stroke: Color,
    val strokeDim: Color,
    val strokeInput: Color,
    // Type
    val textHi: Color,
    val text: Color,
    val textDim: Color,
    val textFaint: Color,
    val textGhost: Color,
    // Accents
    val cyan: Color,
    val cyanBorder: Color,
    val cyanBg: Color,
    val green: Color,
    val greenBorder: Color,
    val greenBg: Color,
    val amber: Color,
    val amberBorder: Color,
    val magenta: Color,
    val magentaBorder: Color,
    val red: Color,
    val redBorder: Color,
    // Surfaces with one job each
    val cardTop: Color,
    val cardBottom: Color,
    val alertBg: Color,
    val decodeBg: Color,
    val transcript: Color,
    val paraphraseRule: Color,
    val emergencyCallsign: Color,
    val meterFloor: Color,
    val glyphOff: Color,
    // Split-flap tiles
    val flapFace: Color,
    val flapEdge: Color,
    val flapSeam: Color,
)

val DayPalette = FlightDeckPalette(
    night = false,
    light = false,
    bg = Color(0xFF05080C),
    panel = Color(0xFF0A1016),
    panelAlt = Color(0xFF070D13),
    stroke = Color(0xFF22303D),
    strokeDim = Color(0xFF131C25),
    strokeInput = Color(0xFF1A2530),
    textHi = Color(0xFFE8F2FA),
    text = Color(0xFFC9D6E2),
    textDim = Color(0xFF7D8FA0),
    textFaint = Color(0xFF5A6B7A),
    textGhost = Color(0xFF42536A),
    cyan = Color(0xFF00E5FF),
    cyanBorder = Color(0xFF114D59),
    cyanBg = Color(0xFF071A1F),
    green = Color(0xFF00E676),
    greenBorder = Color(0xFF2C5B46),
    greenBg = Color(0xFF0A1A13),
    amber = Color(0xFFFFB300),
    amberBorder = Color(0xFF3D3322),
    magenta = Color(0xFFFF4FD8),
    magentaBorder = Color(0xFF5C1D4C),
    red = Color(0xFFFF3B30),
    redBorder = Color(0xFF6B1D1D),
    cardTop = Color(0xFF0B1219),
    cardBottom = Color(0xFF080E14),
    alertBg = Color(0xF51E0707),
    decodeBg = Color(0xE60F0814),
    transcript = Color(0xFFE8D9F2),
    paraphraseRule = Color(0xFF2A1A3D),
    emergencyCallsign = Color(0xFFFF6B60),
    meterFloor = Color(0xFF1A2B1F),
    glyphOff = Color(0xFF3A4A5A),
    flapFace = Color(0xFF0E151C),
    flapEdge = Color(0xFF1C2732),
    flapSeam = Color(0xFF020406),
)

/**
 * Red-light treatment. Background stays near-black; every accent folds into red/amber so nothing
 * on screen emits the blue-green light that wrecks night vision.
 */
val NightPalette = FlightDeckPalette(
    night = true,
    light = false,
    bg = Color(0xFF05080C),
    panel = Color(0xFF0F0809),
    panelAlt = Color(0xFF0B0506),
    stroke = Color(0xFF3D2222),
    strokeDim = Color(0xFF251313),
    strokeInput = Color(0xFF301A1A),
    textHi = Color(0xFFFFC9A0),
    text = Color(0xFFE0A070),
    textDim = Color(0xFFA06844),
    textFaint = Color(0xFF7A4E33),
    textGhost = Color(0xFF573828),
    cyan = Color(0xFFFF8A3D),
    cyanBorder = Color(0xFF5C2E14),
    cyanBg = Color(0xFF1A0C05),
    green = Color(0xFFFFB300),
    greenBorder = Color(0xFF5B4326),
    greenBg = Color(0xFF1A1105),
    amber = Color(0xFFFFB300),
    amberBorder = Color(0xFF3D3322),
    magenta = Color(0xFFFF6B4A),
    magentaBorder = Color(0xFF5C2A1D),
    red = Color(0xFFFF3B30),
    redBorder = Color(0xFF6B1D1D),
    cardTop = Color(0xFF120A0A),
    cardBottom = Color(0xFF0C0607),
    alertBg = Color(0xF51E0707),
    decodeBg = Color(0xE60F0814),
    transcript = Color(0xFFFFC9A0),
    paraphraseRule = Color(0xFF3D2218),
    emergencyCallsign = Color(0xFFFF6B60),
    meterFloor = Color(0xFF2B1A12),
    glyphOff = Color(0xFF5A3A2A),
    flapFace = Color(0xFF140B08),
    flapEdge = Color(0xFF2E1C12),
    flapSeam = Color(0xFF050202),
)

/**
 * Daytime white panel: Tower Glass surfaces carrying the Flight Deck roles. Every accent keeps its
 * meaning but is darkened until it holds at least 4.5:1 on white; the neon originals vanish there.
 */
val LightPalette = FlightDeckPalette(
    night = false,
    light = true,
    bg = Color(0xFFF3F5F7),
    panel = Color(0xFFFFFFFF),
    panelAlt = Color(0xFFF7F9FB),
    stroke = Color(0xFFD5DCE3),
    strokeDim = Color(0xFFE6EBF0),
    strokeInput = Color(0xFFC9D2DB),
    textHi = Color(0xFF0B1620),
    text = Color(0xFF2B3B4B),
    textDim = Color(0xFF52626F),
    textFaint = Color(0xFF5F6E7C),
    textGhost = Color(0xFF8E9BA8),
    cyan = Color(0xFF0A5BD8),
    cyanBorder = Color(0xFFA9C3EE),
    cyanBg = Color(0xFFE8F0FC),
    green = Color(0xFF0A7F45),
    greenBorder = Color(0xFFA6D8BD),
    greenBg = Color(0xFFE7F5EE),
    amber = Color(0xFF965A00),
    amberBorder = Color(0xFFE6CFA6),
    magenta = Color(0xFFB8228F),
    magentaBorder = Color(0xFFE8B5DA),
    red = Color(0xFFC8231B),
    redBorder = Color(0xFFF0B4B0),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFF7F9FB),
    alertBg = Color(0xFAFDECEA),
    decodeBg = Color(0xF2F8F0FA),
    transcript = Color(0xFF2A1F38),
    paraphraseRule = Color(0xFFE3D5EE),
    emergencyCallsign = Color(0xFFC8231B),
    meterFloor = Color(0xFFE1E8E4),
    glyphOff = Color(0xFFB4C0CC),
    flapFace = Color(0xFFFBFCFD),
    flapEdge = Color(0xFFD5DCE3),
    flapSeam = Color(0xFFDDE3E9),
)

fun paletteFor(mode: ThemeMode): FlightDeckPalette = when (mode) {
    ThemeMode.DARK -> DayPalette
    ThemeMode.LIGHT -> LightPalette
    ThemeMode.NIGHT -> NightPalette
}

/**
 * Radar target color by altitude. The spec gives both a pair of endpoints and an explicit formula;
 * they disagree at the top end, and the formula is what the shipping scope already used, so the
 * formula wins: rgb(255-182t, 179+31t, 0+255t) for t = alt/40000 clamped.
 */
fun altitudeRamp(altitudeFt: Int?, light: Boolean = false): Color {
    if (altitudeFt == null) return if (light) Color(0xFF6B7681) else Color(0xFF9AA0A6)
    val t = (altitudeFt.coerceIn(0, 40_000)) / 40_000f
    // On white the ramp keeps its hues but loses brightness, or the low end (amber-yellow) and
    // the mid band (pale green) disappear into the panel.
    val k = if (light) LIGHT_RAMP_SHADE else 1f
    return Color(
        red = (255f - 182f * t) * k / 255f,
        green = (179f + 31f * t) * k / 255f,
        blue = (255f * t) * k / 255f,
    )
}

private const val LIGHT_RAMP_SHADE = 0.6f
