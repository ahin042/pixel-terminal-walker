package io.github.ahin042.pixelwalker.walk

import io.github.ahin042.pixelwalker.model.PixelGrid
import org.junit.Assert.assertEquals
import org.junit.Test
import java.awt.image.BufferedImage

class SpritePainterTest {
    private val red = 0xFFE5484D.toInt()
    private val blue = 0xFF3B6FE0.toInt()

    /** Checkerboard with an empty right half, so that every edge and the direction can be seen. */
    private fun picture(size: Int) = PixelGrid.create(size, size) { x, y ->
        if (x >= size / 2) PixelGrid.TRANSPARENT else if ((x + y) % 2 == 0) red else blue
    }

    private fun paint(grid: PixelGrid, scale: Double, left: Double, flipped: Boolean): BufferedImage {
        val image = BufferedImage((100 * scale).toInt(), (80 * scale).toInt(), BufferedImage.TYPE_INT_ARGB)
        val g = image.createGraphics()
        g.scale(scale, scale)
        SpritePainter.paint(g, grid, left, 80.0, 48, flipped)
        g.dispose()
        return image
    }

    @Test
    fun `every cell is a sharp square of equal size on any display scale`() {
        for (scale in listOf(1.0, 1.25, 1.5, 1.75, 2.0, 3.0)) for (flipped in listOf(false, true)) {
            val grid = picture(16)
            val image = paint(grid, scale, left = 10.3, flipped)
            val cell = SpritePainter.cellSize(grid, 48, scale)
            val left = Math.round(10.3 * scale).toInt()
            val top = image.height - 16 * cell

            for (y in 0 until image.height) for (x in 0 until image.width) {
                val column = Math.floorDiv(x - left, cell)
                val row = Math.floorDiv(y - top, cell)
                val expected =
                    if (column !in 0..15 || row !in 0..15) 0 else grid[if (flipped) 15 - column else column, row]
                assertEquals("scale $scale, flipped $flipped, pixel $x,$y", expected, image.getRGB(x, y))
            }
        }
    }

    @Test
    fun `picture is 48 pixels wide on normal and high resolution displays`() {
        assertEquals(48.0, SpritePainter.width(picture(16), 48, 1.0), 0.0)
        assertEquals(48.0, SpritePainter.width(picture(16), 48, 2.0), 0.0)
        assertEquals(48.0, SpritePainter.width(picture(24), 48, 2.0), 0.0)
        assertEquals(51.2, SpritePainter.width(picture(16), 48, 1.25), 0.001)
    }
}
