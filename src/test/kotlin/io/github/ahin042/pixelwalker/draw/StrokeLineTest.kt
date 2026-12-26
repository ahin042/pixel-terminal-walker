package io.github.ahin042.pixelwalker.draw

import io.github.ahin042.pixelwalker.model.PixelGrid.Cell
import junit.framework.TestCase
import kotlin.math.abs

class StrokeLineTest : TestCase() {

    fun `test a line never leaves a gap in any direction`() {
        val from = Cell(7, 7)
        for (x in -3..18) for (y in -3..18) {
            val to = Cell(x, y)
            val line = StrokeLine.between(from, to)

            assertEquals(from, line.first())
            assertEquals(to, line.last())
            assertEquals(maxOf(abs(x - 7), abs(y - 7)) + 1, line.size)
            line.zipWithNext { a, b -> assertTrue("$a to $b", abs(a.x - b.x) <= 1 && abs(a.y - b.y) <= 1) }
        }
    }

    fun `test a line to the same cell is that cell`() {
        assertEquals(listOf(Cell(3, 4)), StrokeLine.between(Cell(3, 4), Cell(3, 4)))
    }
}
