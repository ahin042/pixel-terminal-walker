package io.github.ahin042.pixelwalker.panel

import com.intellij.ui.JBColor
import com.intellij.util.ui.GraphicsUtil
import com.intellij.util.ui.JBUI
import java.awt.Color
import java.awt.Component
import java.awt.Graphics
import java.awt.Graphics2D
import javax.swing.Icon
import javax.swing.JToggleButton
import javax.swing.plaf.basic.BasicButtonUI

/** A labelled on/off switch. Works like a checkbox: click it or press Space while it has the focus. */
internal class WalkSwitch(label: String) : JToggleButton(label) {

    init {
        icon = SwitchIcon(this)
        iconTextGap = JBUI.scale(8)
        border = JBUI.Borders.empty()
        margin = JBUI.emptyInsets()
        isOpaque = false
        isContentAreaFilled = false
        isBorderPainted = false
        isRolloverEnabled = false
    }

    /**
     * The IDE's own look for toggle buttons is a framed button, which this is not. BasicToggleButtonUI does not
     * fit either: it measures the text one way for the size and another way for painting, and cuts it off.
     */
    override fun updateUI() {
        setUI(BasicButtonUI())
        font = JBUI.Fonts.label()
        foreground = JBUI.CurrentTheme.Label.foreground()
    }

    private class SwitchIcon(private val owner: JToggleButton) : Icon {
        override fun getIconWidth(): Int = JBUI.scale(32)

        override fun getIconHeight(): Int = JBUI.scale(18)

        override fun paintIcon(c: Component, g: Graphics, x: Int, y: Int) {
            val g2 = g.create() as Graphics2D
            try {
                GraphicsUtil.setupAAPainting(g2)
                g2.color = if (owner.isSelected) ON else OFF
                g2.fillRoundRect(x, y, iconWidth, iconHeight, iconHeight, iconHeight)
                if (owner.isFocusOwner) {
                    g2.color = JBUI.CurrentTheme.Focus.focusColor()
                    g2.drawRoundRect(x, y, iconWidth - 1, iconHeight - 1, iconHeight, iconHeight)
                }
                val gap = JBUI.scale(2)
                val knob = iconHeight - 2 * gap
                g2.color = Color.WHITE
                g2.fillOval(if (owner.isSelected) x + iconWidth - gap - knob else x + gap, y + gap, knob, knob)
            }
            finally {
                g2.dispose()
            }
        }
    }

    private companion object {
        val ON = JBColor(0x3574F0, 0x3574F0)
        val OFF = JBColor(0xC9CCD6, 0x4E5157)
    }
}
