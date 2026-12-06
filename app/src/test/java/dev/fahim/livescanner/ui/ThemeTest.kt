package dev.fahim.livescanner.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.fahim.livescanner.ui.theme.AvionicsForm
import dev.fahim.livescanner.ui.theme.DayPalette
import dev.fahim.livescanner.ui.theme.GlassForm
import dev.fahim.livescanner.ui.theme.formFor
import dev.fahim.livescanner.ui.theme.LightPalette
import dev.fahim.livescanner.ui.theme.NightPalette
import dev.fahim.livescanner.ui.theme.ThemeMode
import dev.fahim.livescanner.ui.theme.altitudeRamp
import dev.fahim.livescanner.ui.theme.lerpPalette
import dev.fahim.livescanner.ui.theme.paletteFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {

    private fun contrast(a: Color, b: Color): Float {
        val hi = maxOf(a.luminance(), b.luminance())
        val lo = minOf(a.luminance(), b.luminance())
        return (hi + 0.05f) / (lo + 0.05f)
    }

    @Test
    fun `each mode has its own palette`() {
        assertSame(DayPalette, paletteFor(ThemeMode.DARK))
        assertSame(LightPalette, paletteFor(ThemeMode.LIGHT))
        assertSame(NightPalette, paletteFor(ThemeMode.NIGHT))
        assertTrue(LightPalette.light)
        assertTrue(!DayPalette.light && !NightPalette.light)
    }

    @Test
    fun `light theme text and accents read on both white surfaces`() {
        val p = LightPalette
        val ink = listOf(p.textHi, p.text, p.textDim, p.textFaint, p.cyan, p.green, p.amber, p.magenta, p.red, p.transcript, p.emergencyCallsign)
        for (surface in listOf(p.panel, p.bg)) {
            for (c in ink) {
                val ratio = contrast(c, surface)
                assertTrue("$c on $surface is only $ratio:1", ratio >= 4.5f)
            }
        }
    }

    @Test
    fun `radar targets stay visible on the white scope at every altitude`() {
        for (alt in listOf(null, 0, 5_000, 10_000, 20_000, 30_000, 40_000)) {
            val ratio = contrast(altitudeRamp(alt, light = true), LightPalette.panelAlt)
            assertTrue("altitude $alt only $ratio:1", ratio >= 3f)
        }
    }

    @Test
    fun `the dark ramp is unchanged`() {
        assertEquals(Color(255, 179, 0), altitudeRamp(0))
    }

    @Test
    fun `a fade starts on one palette and ends exactly on the other`() {
        assertSame(DayPalette, lerpPalette(DayPalette, LightPalette, 0f))
        assertSame(LightPalette, lerpPalette(DayPalette, LightPalette, 1f))
    }

    @Test
    fun `dark and light are rounded with pill keys, night stays square`() {
        assertSame(GlassForm, formFor(ThemeMode.LIGHT))
        assertSame(GlassForm, formFor(ThemeMode.DARK))
        assertSame(AvionicsForm, formFor(ThemeMode.NIGHT))
        assertTrue(GlassForm.radiusCard > AvionicsForm.radiusCard)
        assertTrue(GlassForm.radiusControl.value >= 50f)
    }
}
