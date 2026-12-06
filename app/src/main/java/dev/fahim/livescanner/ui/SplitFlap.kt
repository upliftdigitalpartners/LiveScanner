package dev.fahim.livescanner.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import dev.fahim.livescanner.ui.theme.B612Mono
import dev.fahim.livescanner.ui.theme.FlightDeck
import kotlinx.coroutines.delay
import kotlin.math.sin

/** Intermediate leaves go by fast; the last one, the one that matters, falls at full weight. */
private const val LEAF_MS = 70
private const val LAST_LEAF_MS = 150

/** Tiles start one after another, left to right, like a board updating a row. */
private const val STAGGER_MS = 38L

/** Glyph size and tile height, both as a share of the tile's width. */
private const val GLYPH_SCALE = 1.18f
private const val HEIGHT_SCALE = 1.5f

/** A leaf falls under gravity: it starts slowly at the top and is fastest as it lands. */
private val Fall = CubicBezierEasing(0.55f, 0f, 0.85f, 0.6f)

/**
 * A row of split-flap tiles spelling [text]. Whenever the text changes, each tile that differs
 * turns its drum forward to the new character: the top leaf falls away on its hinge, the next
 * leaf drops into place underneath, and the last one lands with a small bounce.
 *
 * Size is set by [cellWidth] alone. Glyphs are sized in dp rather than sp, because a tile is a
 * fixed physical window: a larger system font would overflow it instead of growing the board.
 */
@Composable
fun SplitFlapText(
    text: String,
    color: Color,
    cellWidth: Dp,
    modifier: Modifier = Modifier,
    gap: Dp = 2.dp,
) {
    val label = text
    Row(
        modifier.clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        text.uppercase().forEachIndexed { i, ch ->
            FlapCell(target = ch, color = color, width = cellWidth, delayMs = i * STAGGER_MS)
        }
    }
}

@Composable
private fun FlapCell(target: Char, color: Color, width: Dp, delayMs: Long) {
    val p = FlightDeck
    val height = width * HEIGHT_SCALE
    val radius = (width.value * 0.12f).dp

    // `shown` is the leaf at rest; `next` is the one coming down over it.
    var shown by remember { mutableStateOf(target) }
    var next by remember { mutableStateOf(target) }
    val fall = remember { Animatable(1f) }
    val bounce = remember { Animatable(0f) }

    LaunchedEffect(target) {
        if (target == shown && fall.value >= 1f) return@LaunchedEffect
        delay(delayMs)
        val leaves = leavesBetween(shown, target)
        leaves.forEachIndexed { i, leaf ->
            val last = i == leaves.lastIndex
            next = leaf
            fall.snapTo(0f)
            fall.animateTo(1f, tween(if (last) LAST_LEAF_MS else LEAF_MS, easing = Fall))
            shown = leaf
            if (last) {
                // The leaf hits the stop and rebounds a few degrees before it settles.
                bounce.snapTo(1f)
                bounce.animateTo(
                    0f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 900f),
                )
            }
        }
    }

    val t = fall.value
    val flipping = t < 1f
    val glyph = with(LocalDensity.current) { (width * GLYPH_SCALE).toSp() }
    val upperFace = p.flapFace
    val lowerFace = lerp(p.flapFace, p.flapSeam, if (p.light) 0.05f else 0.12f)
    val shade = if (p.light) Color(0xFF0B1620) else Color.Black

    Box(
        Modifier
            .size(width, height)
            .clip(RoundedCornerShape(radius))
            .background(lowerFace)
            .border(1.dp, p.flapEdge, RoundedCornerShape(radius)),
    ) {
        Column {
            // Upper window: the leaf behind is the next character's top half.
            Leaf(if (flipping) next else shown, top = true, width, height, upperFace, color, glyph)
            // Lower window: the old character's bottom half until the new leaf covers it.
            Box {
                Leaf(shown, top = false, width, height, lowerFace, color, glyph)
                // The falling leaf casts a shadow that deepens as it comes down.
                if (flipping && t > 0.5f) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(height / 2)
                            .background(shade.copy(alpha = 0.22f * (1f - t) * 2f)),
                    )
                }
            }
        }

        if (flipping && t < 0.5f) {
            // First half of the fall: the old top leaf swings down on the hinge, turning away.
            val angle = -180f * t
            Leaf(
                shown,
                top = true,
                width,
                height,
                upperFace,
                color,
                glyph,
                Modifier.graphicsLayer {
                    rotationX = angle
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    cameraDistance = 9f * density
                },
                dim = 0.45f * sin(Math.toRadians(-angle.toDouble())).toFloat(),
                shade = shade,
            )
        } else if (flipping || bounce.value > 0f) {
            // Second half: the new leaf's lower face comes over the hinge and lands.
            val angle = if (flipping) 180f * (1f - t) else 0f
            val rebound = -9f * bounce.value
            Leaf(
                next,
                top = false,
                width,
                height,
                lowerFace,
                color,
                glyph,
                Modifier
                    .offset(y = height / 2)
                    .graphicsLayer {
                        rotationX = angle + rebound
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        cameraDistance = 9f * density
                    },
                dim = 0.3f * sin(Math.toRadians(angle.toDouble())).toFloat(),
                shade = shade,
            )
        }

        // The seam between the leaves, and the two hinge pins at its ends.
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(1.dp)
                .background(p.flapSeam),
        )
        Row(
            Modifier.align(Alignment.Center).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(Modifier.size(2.dp, 5.dp).background(p.flapEdge))
            Box(Modifier.size(2.dp, 5.dp).background(p.flapEdge))
        }
    }
}

/** One half of a tile: the full glyph laid out at tile height, cut to its top or bottom half. */
@Composable
private fun Leaf(
    ch: Char,
    top: Boolean,
    width: Dp,
    height: Dp,
    face: Color,
    color: Color,
    glyph: TextUnit,
    modifier: Modifier = Modifier,
    dim: Float = 0f,
    shade: Color = Color.Black,
) {
    Box(
        modifier
            .width(width)
            .height(height / 2)
            .clipToBounds()
            .background(face),
    ) {
        Box(
            Modifier.layout { measurable, constraints ->
                val full = height.roundToPx()
                val placeable = measurable.measure(Constraints.fixed(constraints.maxWidth, full))
                layout(constraints.maxWidth, full / 2) {
                    placeable.place(0, if (top) 0 else -full / 2)
                }
            },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                ch.toString(),
                fontFamily = B612Mono,
                fontWeight = FontWeight.Bold,
                fontSize = glyph,
                color = color,
                maxLines = 1,
                softWrap = false,
            )
        }
        if (dim > 0f) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(shade.copy(alpha = dim.coerceIn(0f, 1f))),
            )
        }
    }
}
