package dev.fahim.livescanner.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The split-flap board's arithmetic, kept apart from the drawing so it can be tested on its own.

/**
 * The drum every tile carries, in the order a real split-flap unit turns. A tile only ever turns
 * forward, so going from B to A means riding the drum all the way round — which is why the
 * animation below shows only the last few leaves of a long trip.
 */
private const val DRUM = " ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.-/·"

/** Leaves shown for one change. A full lap would take seconds and read as noise. */
private const val MAX_LEAVES = 5

/** Width of one tile so that [chars] tiles and their gaps fill [available], capped at [max]. */
fun flapCellWidth(available: Dp, chars: Int, max: Dp, gap: Dp = 2.dp): Dp {
    if (chars <= 0) return max
    val fit = (available - gap * (chars - 1)) / chars
    return if (fit < max) fit else max
}

/**
 * The leaves a tile turns through to get from [from] to [to], ending on [to]. Characters off the
 * drum (lower case is folded before this) just drop straight in.
 */
internal fun leavesBetween(from: Char, to: Char): List<Char> {
    if (from == to) return listOf(to)
    val a = DRUM.indexOf(from)
    val b = DRUM.indexOf(to)
    if (a < 0 || b < 0) return listOf(to)
    val steps = ((b - a) % DRUM.length + DRUM.length) % DRUM.length
    val path = (1..steps).map { DRUM[(a + it) % DRUM.length] }
    return path.takeLast(MAX_LEAVES)
}
