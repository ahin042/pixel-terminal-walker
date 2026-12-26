package io.github.ahin042.pixelwalker.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelGridTest {
    private val red = 0xFFE5484D.toInt()

    @Test
    fun `new grid is 16 by 16 and transparent`() {
        val grid = PixelGrid.blank()

        assertEquals(16, grid.width)
        assertEquals(16, grid.height)
        assertTrue(grid.isBlank)
    }

    @Test
    fun `changing a cell leaves the original untouched`() {
        val blank = PixelGrid.blank()
        val painted = blank.with(3, 5, red)

        assertEquals(red, painted[3, 5])
        assertEquals(PixelGrid.TRANSPARENT, painted[5, 3])
        assertTrue(blank.isBlank)
        assertFalse(painted.isBlank)
        assertNotEquals(blank, painted)
        assertEquals(blank, painted.with(3, 5, PixelGrid.TRANSPARENT))
    }

    @Test
    fun `painting the same color again changes nothing`() {
        val painted = PixelGrid.blank().with(0, 0, red)

        assertSame(painted, painted.with(0, 0, red))
    }

    @Test
    fun `cells are either opaque or transparent`() {
        val grid = PixelGrid.blank().with(0, 0, 0x80E5484D.toInt()).with(1, 0, 0x00E5484D)

        assertEquals(red, grid[0, 0])
        assertEquals(PixelGrid.TRANSPARENT, grid[1, 0])
    }

    @Test
    fun `cells outside of the grid are rejected`() {
        assertThrows(IndexOutOfBoundsException::class.java) { PixelGrid.blank()[16, 0] }
        assertThrows(IndexOutOfBoundsException::class.java) { PixelGrid.blank().with(-1, 0, red) }
    }
}
