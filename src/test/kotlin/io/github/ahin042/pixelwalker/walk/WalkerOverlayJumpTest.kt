package io.github.ahin042.pixelwalker.walk

import com.intellij.testFramework.PlatformTestUtil
import java.awt.Cursor
import java.awt.Rectangle
import java.awt.event.MouseEvent

internal class WalkerOverlayJumpTest : WalkerOverlayTestCase() {

    /** Y of the ground inside the overlay. */
    private val ground get() = overlay.height

    private fun press(button: Int) =
        overlay.dispatchEvent(MouseEvent(overlay, MouseEvent.MOUSE_PRESSED, 0, 0, 20, ground - 20, 1, false, button))

    /** Lets the timer run for a moment; returns whether the character has left the ground. */
    private fun leavesTheGround(): Boolean {
        val end = System.nanoTime() + 300_000_000
        while (System.nanoTime() < end) {
            PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
            if (!overlay.contains(20, ground - 2)) return true
            Thread.sleep(5)
        }
        return false
    }

    fun `test only the character itself takes the mouse`() {
        overlay.picture = picture

        assertTrue(overlay.contains(20, ground - 20))
        assertFalse("beside it", overlay.contains(60, ground - 20))
        assertFalse("above it", overlay.contains(20, ground - 60))
        assertEquals(Cursor.HAND_CURSOR, overlay.cursor.type)
    }

    fun `test a left click makes it jump`() {
        overlay.picture = picture
        press(MouseEvent.BUTTON1)

        assertTrue(leavesTheGround())
    }

    fun `test other mouse buttons do nothing`() {
        overlay.picture = picture
        press(MouseEvent.BUTTON3)

        assertFalse(leavesTheGround())
    }

    fun `test the highest jump fits above the terminal`() {
        overlay.picture = picture

        assertTrue(overlay.height >= WalkerOverlay.SIZE + WalkerJump.MAX_HEIGHT)
    }

    fun `test room to jump does not push the ground down`() {
        for ((top, expected) in listOf(400 to 400, 100 to 100, 64 to 64, 30 to 64, 0 to 64)) {
            terminal.parent.bounds = Rectangle(0, top, 800, 600 - top)
            terminal.bounds = Rectangle(0, 30, 800, 570 - top)
            overlay.picture = picture
            overlay.sync()

            assertEquals("terminal at $top", expected, overlay.y + overlay.height)
            assertTrue(overlay.y >= 0)
        }
    }
}
