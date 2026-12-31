package io.github.ahin042.pixelwalker.draw

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.ui.UIUtil
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.model.CharacterRoster
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.PixelCharacter
import io.github.ahin042.pixelwalker.model.PixelGrid
import java.awt.Color
import java.awt.event.InputEvent
import java.awt.event.MouseEvent
import java.awt.image.BufferedImage

class DrawingViewTest : BasePlatformTestCase() {
    private val store = CharacterStore()
    private lateinit var toolbar: DrawingToolbar
    private val session = DrawingSession(store, DrawingHistory(), RecentColors()) { toolbar.refresh() }

    override fun setUp() {
        super.setUp()
        toolbar = DrawingToolbar(session)
        store.update { CharacterRoster.of(listOf(PixelCharacter("a", "a", PixelGrid.blank())), null) }
    }

    private fun canvas(size: Int) = PixelCanvas(session).apply { setSize(size, size) }

    private fun PixelCanvas.mouse(id: Int, x: Int, y: Int, button: Int = MouseEvent.BUTTON1) {
        val mask = InputEvent.getMaskForButton(button)
        dispatchEvent(MouseEvent(this, id, 0, if (id == MouseEvent.MOUSE_RELEASED) 0 else mask, x, y, 1, false, button))
    }

    private fun button(textKey: String) =
        UIUtil.findComponentsOfType(toolbar, ToolButton::class.java)
            .single { it.toolTipText == PixelWalkerBundle.message(textKey) }

    fun `test the mouse paints the cell under it`() {
        val canvas = canvas(288)
        canvas.mouse(MouseEvent.MOUSE_PRESSED, 17, 18)
        canvas.mouse(MouseEvent.MOUSE_DRAGGED, 287, 18)
        canvas.mouse(MouseEvent.MOUSE_RELEASED, 287, 18)
        canvas.mouse(MouseEvent.MOUSE_DRAGGED, 100, 200)

        val expected = PixelGrid.create(16, 16) { _, y -> if (y == 1) DrawingSession.DEFAULT_COLOR else 0 }
        assertEquals(expected, session.grid)
    }

    fun `test the right mouse button does not paint`() {
        val canvas = canvas(288)
        canvas.mouse(MouseEvent.MOUSE_PRESSED, 20, 20, MouseEvent.BUTTON3)
        canvas.mouse(MouseEvent.MOUSE_DRAGGED, 90, 20, MouseEvent.BUTTON3)

        assertTrue(session.grid.isBlank)
    }

    fun `test the board shows painted cells on the terminal background`() {
        val canvas = canvas(288)
        canvas.mouse(MouseEvent.MOUSE_PRESSED, 0, 0)
        val image = BufferedImage(288, 288, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        canvas.paint(g)
        g.dispose()

        assertEquals(Color(DrawingSession.DEFAULT_COLOR), Color(image.getRGB(9, 9)))
        assertEquals(Color(TerminalBackground.color().rgb), Color(image.getRGB(27, 27)))
    }

    fun `test painted cells do not stick out of the border on a high resolution screen`() {
        val canvas = canvas(288)
        canvas.mouse(MouseEvent.MOUSE_PRESSED, 287, 287)
        val image = BufferedImage(576, 576, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        g.scale(2.0, 2.0)
        canvas.paint(g)
        g.dispose()

        val border = image.getRGB(0, 100)
        for (i in 0 until 576) for (edge in listOf(0, 1, 574, 575)) {
            assertEquals(border, image.getRGB(edge, i))
            assertEquals(border, image.getRGB(i, edge))
        }
    }

    fun `test buttons select tools and are enabled only when they can do something`() {
        toolbar.refresh()
        assertTrue(button("tool.pen").isSelected)
        assertFalse(button("tool.undo").isEnabled || button("tool.redo").isEnabled || button("tool.clear").isEnabled)

        button("tool.eraser").doClick()
        assertEquals(DrawingTool.ERASER, session.tool)
        assertTrue(button("tool.eraser").isSelected)
        assertFalse(button("tool.pen").isSelected)

        button("tool.pen").doClick()
        canvas(288).mouse(MouseEvent.MOUSE_PRESSED, 0, 0)
        session.release()
        toolbar.refresh()
        assertTrue(button("tool.undo").isEnabled && button("tool.clear").isEnabled)

        button("tool.undo").doClick()
        toolbar.refresh()
        assertTrue(session.grid.isBlank)
        assertTrue(button("tool.redo").isEnabled)
    }

    fun `test every tool icon is bundled for both themes`() {
        for (name in listOf("pen", "eraser", "eyedropper", "undo", "redo", "clear")) for (suffix in listOf("", "_dark")) {
            assertNotNull(name + suffix, javaClass.getResource("/icons/$name$suffix.svg"))
        }
        for (name in listOf("pen", "eraser", "eyedropper")) {
            assertNotNull(name, javaClass.getResource("/icons/${name}Selected.svg"))
        }
    }
}
