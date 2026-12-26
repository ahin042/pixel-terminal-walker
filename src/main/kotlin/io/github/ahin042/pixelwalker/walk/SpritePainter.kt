package io.github.ahin042.pixelwalker.walk

import io.github.ahin042.pixelwalker.model.PixelGrid
import java.awt.Color
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.AffineTransform
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Draws a [PixelGrid] directly in screen pixels. Every cell covers the same whole number of screen
 * pixels, so nothing is blurred or uneven on any display scale. The price: on fractional scales such as
 * 125% the picture is a few pixels larger or smaller than asked for.
 */
internal object SpritePainter {

    /** Side of one cell in screen pixels when the longer side of the picture should be [size] wide. */
    fun cellSize(grid: PixelGrid, size: Int, scale: Double): Int =
        max(1, (size * scale / max(grid.width, grid.height)).roundToInt())

    /** The real width of the picture in the component's own coordinates. */
    fun width(grid: PixelGrid, size: Int, scale: Double): Double = grid.width * cellSize(grid, size, scale) / scale

    fun height(grid: PixelGrid, size: Int, scale: Double): Double = grid.height * cellSize(grid, size, scale) / scale

    /** Draws the picture with its lower left corner at ([left], [bottom]), mirrored if [flipped]. */
    fun paint(g: Graphics2D, grid: PixelGrid, left: Double, bottom: Double, size: Int, flipped: Boolean) {
        val transform = g.transform
        val cell = cellSize(grid, size, transform.scaleX)
        val x0 = (transform.translateX + left * transform.scaleX).roundToInt()
        val y0 = (transform.translateY + bottom * transform.scaleY).roundToInt() - grid.height * cell

        val screen = g.create() as Graphics2D
        try {
            screen.transform = AffineTransform()
            screen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF)
            for (y in 0 until grid.height) {
                for (x in 0 until grid.width) {
                    val color = grid[if (flipped) grid.width - 1 - x else x, y]
                    if (color == PixelGrid.TRANSPARENT) continue
                    screen.color = Color(color)
                    screen.fillRect(x0 + x * cell, y0 + y * cell, cell, cell)
                }
            }
        }
        finally {
            screen.dispose()
        }
    }
}
