package io.github.ahin042.pixelwalker.panel

import com.intellij.util.ui.JBUI
import java.awt.Dimension
import javax.swing.JPanel

/** The parts of the panel below each other, each as wide as the panel. A narrow panel has smaller gaps. */
internal class PanelRows : JPanel(null) {

    init {
        isOpaque = false
    }

    override fun getPreferredSize(): Dimension =
        Dimension(components.maxOfOrNull { it.preferredSize.width } ?: 0, stack { _, _, _ -> })

    override fun doLayout() {
        stack { index, y, height -> getComponent(index).setBounds(0, y, width, height) }
    }

    /** Passes the place of every row to [place] and returns the height of all of them. */
    private fun stack(place: (index: Int, y: Int, height: Int) -> Unit): Int {
        val gap = JBUI.scale(if (DrawingArea.isWide(width)) 16 else 14)
        var bottom = -gap
        components.forEachIndexed { index, row ->
            val height = row.preferredSize.height
            place(index, bottom + gap, height)
            bottom += gap + height
        }
        return maxOf(0, bottom)
    }
}
