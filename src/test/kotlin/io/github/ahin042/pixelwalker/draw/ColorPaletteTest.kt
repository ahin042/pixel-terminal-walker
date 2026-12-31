package io.github.ahin042.pixelwalker.draw

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ui.JBColor
import com.intellij.util.ui.UIUtil
import io.github.ahin042.pixelwalker.model.CharacterStore
import java.awt.Color
import java.awt.Dimension
import java.awt.Rectangle
import java.awt.image.BufferedImage
import kotlin.math.abs

class ColorPaletteTest : BasePlatformTestCase() {
    private val mint = 0xFF7ED6C1.toInt()
    private val recentColors = RecentColors()
    private val session = DrawingSession(CharacterStore(), DrawingHistory(), recentColors)
    private var chosen: Color? = null
    private val palette = ColorPalette(session, recentColors) { _, _ -> chosen }

    private val swatches get() = UIUtil.findComponentsOfType(palette, Swatch::class.java)
    private val basic get() = swatches.take(16)
    private val recent get() = swatches.drop(16)

    private fun pickCustom(color: Color?) {
        chosen = color
        UIUtil.findComponentOfType(palette, CustomColorButton::class.java)!!.doClick()
        palette.refresh()
    }

    fun `test clicking a color selects it and returns to the pen`() {
        session.tool = DrawingTool.ERASER
        basic.single { it.toolTipText == BasicColor.RED.displayName }.doClick()
        palette.refresh()

        assertEquals(BasicColor.RED.color, session.color)
        assertEquals(DrawingTool.PEN, session.tool)
        assertEquals(BasicColor.RED.displayName, swatches.single { it.isSelected }.toolTipText)
        assertEquals("only used colors are recent", BasicColor.YELLOW.color, recentColors.colors.first())
    }

    fun `test a fixed color is marked once although it is also recent`() {
        val marked = swatches.filter { it.isSelected }

        assertEquals(listOf(basic[9]), marked)
        assertEquals(BasicColor.YELLOW.color, recent[0].color)
    }

    fun `test a custom color becomes the current and the first recent color`() {
        pickCustom(Color(0x7ED6C1))

        assertEquals(mint, session.color)
        assertEquals(listOf(recent[0]), swatches.filter { it.isSelected })
        assertEquals(mint, recent[0].color)
        assertEquals("#7ED6C1", recent[0].toolTipText)
    }

    fun `test canceling the color dialog changes nothing`() {
        val before = recentColors.colors
        pickCustom(null)

        assertEquals(DrawingSession.DEFAULT_COLOR, session.color)
        assertEquals(before, recentColors.colors)
    }

    fun `test a half transparent custom color becomes opaque`() {
        pickCustom(Color(0x7E, 0xD6, 0xC1, 100))

        assertEquals(mint, session.color)
    }

    fun `test clicking a recent color uses what is shown there now`() {
        pickCustom(Color(0x7ED6C1))
        recent[2].doClick()

        assertEquals(BasicColor.ORANGE.color, session.color)
    }

    fun `test a mouse click does not take the focus but Tab can`() {
        assertTrue(swatches.none { it.isRequestFocusEnabled })
        assertTrue(swatches.all { it.isFocusable })
    }

    fun `test the selected frame can be told apart from every color in both themes`() {
        val wasDark = !JBColor.isBright()
        try {
            for (dark in listOf(false, true)) {
                JBColor.setDark(dark)
                for (color in BasicColor.entries) {
                    val swatch = Swatch().apply { show(color.color, ""); setSize(29, 29); isSelected = true }
                    val image = BufferedImage(29, 29, BufferedImage.TYPE_INT_RGB)
                    val g = image.createGraphics()
                    swatch.paint(g)
                    g.dispose()

                    val frame = image.getRGB(0, 14)
                    assertEquals("$color", color.color, image.getRGB(14, 14))
                    val inside = (1..14).map { Color(image.getRGB(it, 14)) }
                    assertTrue("$color, dark=$dark", inside.any { distance(it, Color(frame)) > 60 })
                }
            }
        }
        finally {
            JBColor.setDark(wasDark)
        }
    }

    private fun distance(a: Color, b: Color) = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)

    fun `test sizes follow the design`() {
        palette.arrangeBesideBoard()
        palette.size = palette.preferredSize
        palette.doLayout()
        assertEquals(Dimension(140, 227), palette.size)
        assertEquals(Rectangle(111, 135, 29, 29), basic[15].bounds)
        assertEquals(Rectangle(74, 198, 29, 29), recent[2].bounds)

        palette.arrangeBelowBoard(272)
        palette.size = palette.preferredSize
        palette.doLayout()
        assertEquals(Dimension(272, 147), palette.size)
        assertEquals(Rectangle(245, 59, 27, 27), basic[15].bounds)
        assertEquals(Rectangle(70, 120, 27, 27), recent[2].bounds)
    }
}
