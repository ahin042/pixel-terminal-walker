package io.github.ahin042.pixelwalker.draw

import com.intellij.ui.ColorUtil
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.model.PixelGrid
import io.github.ahin042.pixelwalker.model.PixelGrid.Cell
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.accessibility.AccessibleContext
import javax.accessibility.AccessibleRole
import javax.swing.JComponent
import javax.swing.SwingUtilities

/** The drawing board: the selected character, enlarged, with lines between the cells. */
internal class PixelCanvas(private val session: DrawingSession) : JComponent() {

    init {
        val mouse = object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) {
                if (SwingUtilities.isLeftMouseButton(e)) session.press(cellAt(e))
            }

            override fun mouseDragged(e: MouseEvent) {
                if (SwingUtilities.isLeftMouseButton(e)) session.dragTo(cellAt(e))
            }

            override fun mouseReleased(e: MouseEvent) {
                if (SwingUtilities.isLeftMouseButton(e)) session.release()
            }
        }
        addMouseListener(mouse)
        addMouseMotionListener(mouse)
    }

    override fun getPreferredSize(): Dimension = JBUI.size(SIZE)

    override fun getMinimumSize(): Dimension = preferredSize

    override fun getMaximumSize(): Dimension = preferredSize

    override fun getAccessibleContext(): AccessibleContext {
        if (accessibleContext == null) {
            accessibleContext = object : AccessibleJComponent() {
                override fun getAccessibleRole(): AccessibleRole = AccessibleRole.CANVAS
            }.apply { accessibleName = PixelWalkerBundle.message("canvas.name") }
        }
        return accessibleContext
    }

    /** The side of the largest board with whole cells that fits into [available], up to the full size. */
    fun sideFor(available: Int): Int {
        val cells = maxOf(session.grid.width, session.grid.height)
        return maxOf(1, minOf(available, preferredSize.width) / cells) * cells
    }

    private fun cellSize(grid: PixelGrid): Int = maxOf(1, minOf(width / grid.width, height / grid.height))

    private fun cellAt(e: MouseEvent): Cell {
        val size = cellSize(session.grid)
        return Cell(Math.floorDiv(e.x, size), Math.floorDiv(e.y, size))
    }

    override fun paintComponent(g: Graphics) {
        val grid = session.grid
        val cell = cellSize(grid)
        val boardWidth = grid.width * cell
        val boardHeight = grid.height * cell
        val background = TerminalBackground.color()
        g.color = background
        g.fillRect(0, 0, boardWidth, boardHeight)

        for (y in 0 until grid.height) {
            for (x in 0 until grid.width) {
                val color = grid[x, y]
                if (color == PixelGrid.TRANSPARENT) continue
                g.color = Color(color)
                g.fillRect(x * cell, y * cell, cell, cell)
            }
        }

        g.color = if (ColorUtil.isDark(background)) LINES_ON_DARK else LINES_ON_LIGHT
        for (x in 1 until grid.width) g.fillRect(x * cell, 0, 1, boardHeight)
        for (y in 1 until grid.height) g.fillRect(0, y * cell, boardWidth, 1)

        g.color = BORDER
        // Filled, not drawn: on high resolution screens drawRect would leave half a pixel outside of the border.
        g.fillRect(0, 0, boardWidth, 1)
        g.fillRect(0, boardHeight - 1, boardWidth, 1)
        g.fillRect(0, 0, 1, boardHeight)
        g.fillRect(boardWidth - 1, 0, 1, boardHeight)
    }

    private companion object {
        /** 16 cells of 18 px. */
        const val SIZE = 288

        /** 55% opaque, as in the design, so that the lines stay visible on painted cells. */
        val LINES_ON_DARK = Color(0x30, 0x32, 0x37, 140)
        val LINES_ON_LIGHT = Color(0xB4, 0xB8, 0xBF, 140)
        val BORDER = JBColor(0xC9CCD6, 0x4E5157)
    }
}
