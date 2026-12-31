package com.nuvio.tv.ui.theme

import android.graphics.BlendMode
import android.graphics.ComposeShader
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.tv.material3.Border
import com.nuvio.tv.domain.model.SidebarGlass
import com.nuvio.tv.sidebarGlassColor

/*
 * The look shared with Emberpick and Timeline: no boxes around things. What has the focus is lit by
 * a line of light, a solid core with a soft halo. Plain gradients only, no blur: it has to run on
 * a Fire TV Stick.
 */

private val Core = 3.5.dp
private val Halo = 8.dp
private const val HALO_ALPHA = 0.4f

/** Where the light falls for an element of a given size, in pixels. */
private class LightSpot(size: Size, density: Density, rtl: Boolean, asRow: Boolean) {
    private val dp = density.density

    /** Wide and flat is a row: lit at its start. Anything else is lit from below. */
    val row = asRow || (size.width >= 260 * dp && size.width >= size.height * 3.6f)

    /** The middle of the line, on the axis it is thin on. */
    val center = when {
        !row -> size.height + 6 * dp
        rtl -> size.width - Core.value * dp / 2
        else -> Core.value * dp / 2
    }
    private val length = if (row) size.height else size.width
    private val inset = if (row) length * 0.24f else minOf(8 * dp, length * 0.14f)

    /** The line's ends, with the room its halo needs. */
    val from = inset - Halo.value * dp / 2
    val to = length - from
}

/**
 * Stands in for the outline of a focused element, so every card and button that takes a [Border]
 * can be lit without changing how it is laid out.
 */
private data class LightShape(private val rtl: Boolean, private val asRow: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val spot = LightSpot(size, density, rtl, asRow)
        return Outline.Generic(
            Path().apply {
                if (spot.row) {
                    moveTo(spot.center, spot.from)
                    lineTo(spot.center, spot.to)
                } else {
                    moveTo(spot.from, spot.center)
                    lineTo(spot.to, spot.center)
                }
            }
        )
    }
}

private data class LightBrush(
    private val colors: List<Color>,
    private val alpha: Float,
    private val density: Density,
    private val rtl: Boolean,
    private val asRow: Boolean
) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val spot = LightSpot(size, density, rtl, asRow)
        val halo = Halo.value * density.density
        val half = Core.value / Halo.value / 4
        val soft = half * 1.25f
        val stops = floatArrayOf(0f, 0.5f - soft, 0.5f - half, 0.5f + half, 0.5f + soft, 1f)

        // Before Android 9 the GPU cannot combine two linear gradients: the ends are not faded there.
        val combine = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        val tint = if (combine) Color.White else colors[colors.size / 2]
        val clear = tint.copy(alpha = 0f).toArgb()
        val lit = tint.copy(alpha = HALO_ALPHA * alpha).toArgb()
        val core = tint.copy(alpha = alpha).toArgb()
        val across = gradient(
            spot.row, spot.center - halo, spot.center + halo,
            intArrayOf(clear, lit, core, core, lit, clear), stops
        )
        if (!combine) return across

        val fade = (halo * 1.25f / (spot.to - spot.from).coerceAtLeast(1f)).coerceAtMost(0.4f)
        val inner = if (colors.size == 1) colors + colors else colors
        val along = gradient(
            !spot.row, spot.from, spot.to,
            (listOf(inner.first().copy(alpha = 0f)) + inner + inner.last().copy(alpha = 0f))
                .map { it.toArgb() }.toIntArray(),
            floatArrayOf(0f) +
                FloatArray(inner.size) { fade + (1f - 2 * fade) * it / (inner.size - 1) } +
                floatArrayOf(1f)
        )
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ComposeShader(across, along, BlendMode.MODULATE)
        } else {
            ComposeShader(across, along, android.graphics.PorterDuff.Mode.MULTIPLY)
        }
    }

    private fun gradient(horizontal: Boolean, from: Float, to: Float, colors: IntArray, stops: FloatArray) =
        LinearGradient(
            if (horizontal) from else 0f, if (horizontal) 0f else from,
            if (horizontal) to else 0f, if (horizontal) 0f else to,
            colors, stops, Shader.TileMode.CLAMP
        )
}

/** The light of the current theme. */
@Immutable
class NuvioLight internal constructor(
    private val style: NuvioFocusRingStyle,
    private val density: Density,
    private val rtl: Boolean
) {
    /** What a focused card, button or row is lit with. Use it as a `focusedBorder`. */
    val focus: Border = focus(1f)

    /** The same for an item of a menu, where one is right under the other: always lit at its start. */
    val row: Border = lit(1f, asRow = true)

    fun focus(alpha: Float): Border = lit(alpha, asRow = false)

    private fun lit(alpha: Float, asRow: Boolean) = Border(
        border = BorderStroke(
            Halo * 2,
            LightBrush(style.colors, alpha.coerceIn(0f, 1f), density, rtl, asRow)
        ),
        shape = LightShape(rtl, asRow)
    )
}

/** Lights an element that takes no [Border], such as a button of the phone library. */
fun Modifier.lit(on: Boolean, light: NuvioLight): Modifier = if (!on) this else drawWithContent {
    drawContent()
    val border = light.focus
    drawOutline(
        outline = border.shape.createOutline(size, layoutDirection, this),
        brush = border.border.brush,
        style = Stroke(border.border.width.toPx())
    )
}

/**
 * The glass of a menu that floats over the page: a warm sheet that lets it show through, a white
 * wash that fades down, the accent caught in the top corner and a hairline of light on the edge.
 * Plain gradients, like the rest: whoever wants the page blurred puts the blur behind it.
 */
@Composable
fun Modifier.glass(shape: Shape, blurred: Boolean, style: SidebarGlass = SidebarGlass.DARK): Modifier {
    val base = if (NuvioTheme.colors.Background == Color.Black) Color.Black else Color(0xFF1D1917)
    val accent = NuvioTheme.colors.FocusRing
    val sheet = sidebarGlassColor(style, base.copy(alpha = if (blurred) 0.62f else 0.90f))
    return drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val start = if (layoutDirection == LayoutDirection.Rtl) size.width else 0f
        val wash = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.05f),
            0.45f to Color.White.copy(alpha = 0.015f),
            1f to Color.White.copy(alpha = 0f)
        )
        val glow = Brush.radialGradient(
            listOf(accent.copy(alpha = 0.07f), accent.copy(alpha = 0f)),
            center = Offset(start, 0f),
            radius = size.width.coerceAtLeast(1f) * 1.3f
        )
        val edge = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.06f))
        )
        val line = Stroke(1.dp.toPx())
        onDrawBehind {
            drawOutline(outline, sheet)
            drawOutline(outline, wash)
            drawOutline(outline, glow)
            drawOutline(outline, edge, style = line)
        }
    }
}

/**
 * The ground of a screen, or of a panel that sits beside one: the background, lit by the accent
 * unless it is pure black. The light is placed by the whole window, so neighbours join seamlessly.
 */
@Composable
fun Modifier.screenGround(alpha: () -> Float = { 1f }): Modifier {
    val ground = NuvioTheme.colors.Background
    val accent = NuvioTheme.colors.FocusRing
    if (ground == Color.Black) return drawBehind { drawRect(ground, alpha = alpha()) }
    val place = remember { mutableStateOf(IntRect.Zero) }
    val image = remember(ground, accent) { groundImage(ground, accent) }
    return this
        .onPlaced {
            val at = it.positionInRoot().round()
            place.value = IntRect(-at, it.findRootCoordinates().size)
        }
        .drawBehind {
            val window = place.value
            if (window.isEmpty) {
                drawRect(ground, alpha = alpha())
            } else {
                clipRect { alpha().let { if (it > 0f) drawImage(image, dstOffset = window.topLeft, dstSize = window.size, alpha = it) } }
            }
        }
}

private var lastGround: Triple<Color, Color, ImageBitmap>? = null

/**
 * Two gradients over the whole screen are too much for a Fire TV Stick to draw on every frame, so
 * they are drawn once, at half size, and stretched. Any smaller and the dither of the gradient
 * grows into a visible pattern. Used from the main thread only.
 */
private fun groundImage(ground: Color, accent: Color): ImageBitmap {
    lastGround?.let { (g, a, image) -> if (g == ground && a == accent) return image }
    val image = ImageBitmap(GROUND_WIDTH, GROUND_HEIGHT)
    val size = Size(GROUND_WIDTH.toFloat(), GROUND_HEIGHT.toFloat())
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), size) {
        drawRect(ground)
        warmth(accent, Rect(Offset.Zero, size))
    }
    lastGround = Triple(ground, accent, image)
    return image
}

private const val GROUND_WIDTH = 960
private const val GROUND_HEIGHT = 540

private fun DrawScope.warmth(accent: Color, window: Rect) {
    val top = lerp(accent, Color.Black, 0.45f)
    val bottom = lerp(top, Color(0xFF7A2A1C), 0.6f)
    fun glow(color: Color, x: Float, y: Float, radius: Float, strength: Float) = drawRect(
        Brush.radialGradient(
            0f to color.copy(alpha = 0.34f * strength),
            0.45f to color.copy(alpha = 0.13f * strength),
            1f to color.copy(alpha = 0f),
            center = Offset(window.left + window.width * x, window.top + window.height * y),
            radius = window.width * radius
        )
    )
    glow(top, 0.96f, -0.08f, 0.62f, 0.75f)
    glow(bottom, 0f, 1.05f, 0.5f, 0.45f)
}
