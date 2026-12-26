package io.github.ahin042.pixelwalker.panel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.JPanel
import javax.swing.JScrollPane

class ScrollingContentTest {

    private val content = ScrollingContent().apply {
        add(JPanel().apply { preferredSize = Dimension(300, 600) }, BorderLayout.CENTER)
    }

    private fun showIn(width: Int, height: Int) = JScrollPane(content).apply {
        setSize(width, height)
        doLayout()
        viewport.doLayout()
    }

    @Test
    fun `short panel scrolls down to the last pixel`() {
        val pane = showIn(400, 200)

        assertEquals(content.preferredSize.height, content.height)
        assertTrue(content.height > pane.viewport.height)
    }

    @Test
    fun `narrow panel shrinks the content instead of cutting its right side`() {
        val pane = showIn(200, 200)

        assertEquals(pane.viewport.width, content.width)
    }
}
