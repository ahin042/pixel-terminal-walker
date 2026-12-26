package io.github.ahin042.pixelwalker.panel

import org.junit.Assert.assertEquals
import org.junit.Test
import java.awt.Dimension
import javax.swing.JPanel

class PanelRowsTest {
    private val rows = PanelRows().apply {
        for (height in listOf(300, 70, 18)) add(JPanel().apply { preferredSize = Dimension(50, height) })
    }

    private fun showAt(width: Int) {
        rows.setSize(width, 1000)
        rows.doLayout()
    }

    @Test
    fun `gaps follow the design in both layouts`() {
        showAt(461)
        assertEquals(listOf(0, 316, 402), rows.components.map { it.y })
        assertEquals(420, rows.preferredSize.height)

        showAt(272)
        assertEquals(listOf(0, 314, 398), rows.components.map { it.y })
        assertEquals(416, rows.preferredSize.height)
    }

    @Test
    fun `every row is as wide as the panel`() {
        showAt(333)

        assertEquals(listOf(333, 333, 333), rows.components.map { it.width })
    }
}
