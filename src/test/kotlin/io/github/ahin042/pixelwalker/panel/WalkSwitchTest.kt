package io.github.ahin042.pixelwalker.panel

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ui.Graphics2DDelegate
import java.awt.Font
import java.awt.FontMetrics
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.image.BufferedImage

class WalkSwitchTest : BasePlatformTestCase() {

    /** In the IDE's windows a text measured with the Graphics can be wider than measured with the component. */
    private class WideTextGraphics(g: Graphics2D) : Graphics2DDelegate(g) {
        override fun getFontMetrics(): FontMetrics = getFontMetrics(font)

        override fun getFontMetrics(f: Font): FontMetrics = super.getFontMetrics(f.deriveFont(f.size2D + 1))

        override fun create(): Graphics = WideTextGraphics(myDelegate.create() as Graphics2D)
    }

    private fun paint(switch: WalkSwitch, wideText: Boolean): BufferedImage {
        switch.size = switch.preferredSize
        val image = BufferedImage(switch.width, switch.height, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        switch.paint(if (wideText) WideTextGraphics(g) else g)
        g.dispose()
        return image
    }

    fun `test the text is not cut off when the window measures it wider`() {
        for (text in listOf("Walk on the terminal", "터미널 위에서 걷기")) {
            val switch = WalkSwitch(text)
            val expected = paint(switch, wideText = false)
            val actual = paint(switch, wideText = true)
            for (x in 0 until expected.width) for (y in 0 until expected.height) {
                assertEquals("$text: $x, $y", expected.getRGB(x, y), actual.getRGB(x, y))
            }
        }
    }
}
