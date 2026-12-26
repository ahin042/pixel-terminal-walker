package io.github.ahin042.pixelwalker.draw

import io.github.ahin042.pixelwalker.model.PixelGrid.Cell
import kotlin.math.abs

/** Fills the gaps between two mouse positions, because a fast mouse skips cells. */
internal object StrokeLine {

    /** All cells on the straight line from [from] to [to], both included, each touching the next one. */
    fun between(from: Cell, to: Cell): List<Cell> {
        val dx = abs(to.x - from.x)
        val dy = -abs(to.y - from.y)
        val stepX = if (from.x < to.x) 1 else -1
        val stepY = if (from.y < to.y) 1 else -1
        val cells = ArrayList<Cell>()
        var x = from.x
        var y = from.y
        var error = dx + dy
        while (true) {
            cells += Cell(x, y)
            if (x == to.x && y == to.y) return cells
            val doubled = 2 * error
            if (doubled >= dy) {
                error += dy
                x += stepX
            }
            if (doubled <= dx) {
                error += dx
                y += stepY
            }
        }
    }
}
