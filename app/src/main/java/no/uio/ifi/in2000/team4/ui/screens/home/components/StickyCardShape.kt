package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection

internal val CardCornerRadius: Dp = 18.dp

/**
 * Card clip shape whose rounded TOP corners follow the visible top edge of a sticky
 * card as it gets pushed up. `topInsetPx` is the amount of the card that has been
 * scrolled above the LazyColumn content area; rounded top corners are placed at that y.
 */
internal class StickyCardShape(
    private val topInsetPx: Float,
    private val cornerRadius: Dp = CardCornerRadius,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val r = with(density) { cornerRadius.toPx() }
        val w = size.width
        val h = size.height
        val topY = topInsetPx.coerceIn(0f, (h - 2f * r).coerceAtLeast(0f))
        val path = Path().apply {
            moveTo(r, topY)
            lineTo(w - r, topY)
            arcTo(
                rect = Rect(w - 2f * r, topY, w, topY + 2f * r),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(w, h - r)
            arcTo(
                rect = Rect(w - 2f * r, h - 2f * r, w, h),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(r, h)
            arcTo(
                rect = Rect(0f, h - 2f * r, 2f * r, h),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(0f, topY + r)
            arcTo(
                rect = Rect(0f, topY, 2f * r, topY + 2f * r),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            close()
        }
        return Outline.Generic(path)
    }
}
