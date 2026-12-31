package io.github.ahin042.pixelwalker.walk

import com.intellij.openapi.util.Disposer
import java.awt.Rectangle
import javax.swing.BorderFactory
import javax.swing.JPanel

internal class WalkerOverlayTest : WalkerOverlayTestCase() {

    fun `test walks along the top edge of the whole tool window`() {
        overlay.picture = picture

        assertTrue(overlay.isWalking)
        assertSame(rootPane.layeredPane, overlay.parent)
        assertEquals(40, overlay.x)
        assertEquals(700, overlay.width)
        assertEquals("feet are on the top edge", 400, overlay.y + overlay.height)
    }

    fun `test touches the visible edge when the theme leaves a gap around tool windows`() {
        (terminal.parent as JPanel).border = BorderFactory.createEmptyBorder(3, 3, 3, 3)
        terminal.bounds = Rectangle(3, 33, 694, 164)
        overlay.picture = picture

        assertEquals(43, overlay.x)
        assertEquals(694, overlay.width)
        assertEquals(403, overlay.y + overlay.height)
    }

    fun `test lets clicks beside the character through`() {
        overlay.picture = picture

        // It starts at the left edge.
        for (x in 60 until overlay.width step 7) for (y in 0 until overlay.height step 7) {
            assertFalse(overlay.contains(x, y))
        }
        assertFalse(overlay.isFocusable)
    }

    fun `test closing the terminal hides the character and stops the timer`() {
        overlay.picture = picture
        open = false
        terminal.onScreen = false
        overlay.sync()

        assertFalse(overlay.isWalking)
        assertNull(overlay.parent)

        open = true
        terminal.onScreen = true
        overlay.sync()

        assertTrue(overlay.isWalking)
    }

    fun `test nothing to show means no timer`() {
        overlay.sync()
        assertFalse(overlay.isWalking)

        overlay.picture = picture
        overlay.picture = null

        assertFalse(overlay.isWalking)
        assertNull(overlay.parent)
    }

    fun `test follows the terminal when it is resized`() {
        overlay.picture = picture
        terminal.parent.bounds = Rectangle(40, 300, 500, 300)
        terminal.bounds = Rectangle(0, 30, 500, 270)
        overlay.sync()

        assertEquals(500, overlay.width)
        assertEquals(300, overlay.y + overlay.height)
    }

    fun `test stands inside a terminal that fills the window`() {
        terminal.parent.bounds = Rectangle(0, 0, 800, 600)
        terminal.bounds = Rectangle(0, 30, 800, 570)
        overlay.picture = picture

        assertEquals(0, overlay.y)
        assertTrue(overlay.height >= WalkerOverlay.SIZE)
    }

    fun `test dispose removes everything for good`() {
        overlay.picture = picture
        val listeners = terminal.hierarchyListeners.size
        Disposer.dispose(overlay)

        assertFalse(overlay.isWalking)
        assertNull(overlay.parent)
        assertEquals(listeners - 1, terminal.hierarchyListeners.size)
        assertEmpty(terminal.componentListeners)

        overlay.sync()
        assertFalse(overlay.isWalking)
    }
}
