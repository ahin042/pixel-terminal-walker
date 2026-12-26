package io.github.ahin042.pixelwalker.panel

import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.draw.ColorPalette
import io.github.ahin042.pixelwalker.draw.DrawingToolbar
import io.github.ahin042.pixelwalker.draw.PixelCanvas
import java.awt.Component
import java.awt.Dimension
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import javax.swing.JPanel

/** The board with its tools, and the colors beside it. The colors move below the tools if there is no room. */
internal class DrawingArea(
    private val canvas: PixelCanvas,
    private val toolbar: DrawingToolbar,
    private val palette: ColorPalette,
) : JPanel(null) {

    init {
        isOpaque = false
        add(canvas)
        add(toolbar)
        add(palette)
        addComponentListener(object : ComponentAdapter() {
            // The height depends on the width, so the panel around has to ask for it again.
            override fun componentResized(e: ComponentEvent) = revalidate()
        })
    }

    override fun getPreferredSize(): Dimension {
        val width = if (width > 0) width else JBUI.scale(WIDE)
        return Dimension(width, arrange(width) { _, _, _, _, _ -> })
    }

    override fun getMinimumSize(): Dimension = Dimension(0, preferredSize.height)

    override fun doLayout() {
        arrange(width) { component, x, y, width, height -> component.setBounds(x, y, width, height) }
    }

    /** Passes the place of every part to [place] and returns the height of all of them. */
    private fun arrange(width: Int, place: (Component, Int, Int, Int, Int) -> Unit): Int {
        val side = canvas.sideFor(width)
        place(canvas, 0, 0, side, side)
        val tools = toolbar.preferredSize
        val toolsTop = side + JBUI.scale(10)
        place(toolbar, 0, toolsTop, tools.width, tools.height)
        val toolsBottom = toolsTop + tools.height

        val wide = isWide(width)
        if (wide) palette.arrangeBesideBoard() else palette.arrangeBelowBoard(side)
        val colors = palette.preferredSize
        val colorsTop = if (wide) 0 else toolsBottom + JBUI.scale(12)
        place(palette, if (wide) side + JBUI.scale(20) else 0, colorsTop, colors.width, colors.height)
        return maxOf(toolsBottom, colorsTop + colors.height)
    }

    companion object {
        /** Board 288, gap 20, palette 140. */
        private const val WIDE = 448

        /** Whether the colors fit beside the board. */
        fun isWide(width: Int): Boolean = width >= JBUI.scale(WIDE)
    }
}
