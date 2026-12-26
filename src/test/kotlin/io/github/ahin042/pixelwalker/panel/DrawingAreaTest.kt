package io.github.ahin042.pixelwalker.panel

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.github.ahin042.pixelwalker.draw.ColorPalette
import io.github.ahin042.pixelwalker.draw.DrawingHistory
import io.github.ahin042.pixelwalker.draw.DrawingSession
import io.github.ahin042.pixelwalker.draw.DrawingToolbar
import io.github.ahin042.pixelwalker.draw.PixelCanvas
import io.github.ahin042.pixelwalker.draw.RecentColors
import io.github.ahin042.pixelwalker.model.CharacterStore
import java.awt.Dimension
import java.awt.Point

class DrawingAreaTest : BasePlatformTestCase() {
    private val recentColors = RecentColors()
    private val session = DrawingSession(CharacterStore(), DrawingHistory(), recentColors)
    private val canvas = PixelCanvas(session)
    private val toolbar = DrawingToolbar(session)
    private val palette = ColorPalette(session, recentColors) { _, _ -> null }
    private val area = DrawingArea(canvas, toolbar, palette)

    private fun showAt(width: Int) {
        area.setSize(width, 1000)
        area.setSize(width, area.preferredSize.height)
        area.doLayout()
    }

    fun `test colors are beside the board if there is room`() {
        showAt(461)

        assertEquals(Dimension(288, 288), canvas.size)
        assertEquals(298, toolbar.y)
        assertEquals(Point(308, 0), palette.location)
        assertEquals(326, area.height)
    }

    fun `test colors are below the tools in a narrow window`() {
        showAt(272)

        assertEquals(Dimension(272, 272), canvas.size)
        assertEquals(282, toolbar.y)
        assertEquals(Point(0, 322), palette.location)
        assertEquals(469, area.height)
    }

    fun `test nothing is cut off at any width`() {
        for (width in 200..600) {
            showAt(width)
            for (part in area.components) {
                assertTrue("$width: $part", part.x + part.width <= width && part.y + part.height <= area.height)
            }
            assertEquals("whole cells at $width", 0, canvas.width % 16)
        }
    }
}
