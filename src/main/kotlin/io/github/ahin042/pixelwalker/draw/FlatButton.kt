package io.github.ahin042.pixelwalker.draw

import com.intellij.util.ui.GraphicsUtil
import com.intellij.util.ui.JBUI
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.geom.RoundRectangle2D
import javax.swing.Icon
import javax.swing.JButton
import javax.swing.plaf.basic.BasicButtonUI

/** A button without the look of the current theme: a rounded square that draws itself, below an optional icon. */
internal abstract class FlatButton(icon: Icon? = null) : JButton(icon) {

    init {
        border = JBUI.Borders.empty()
        margin = JBUI.emptyInsets()
        isOpaque = false
        isContentAreaFilled = false
        isBorderPainted = false
        isRolloverEnabled = true
        // Reachable with Tab, but a mouse click leaves no focus frame behind.
        isRequestFocusEnabled = false
    }

    /** Shown as a tooltip and read aloud by screen readers. */
    protected fun describe(text: String) {
        toolTipText = text
        getAccessibleContext().accessibleName = text
    }

    override fun updateUI() = setUI(BasicButtonUI())

    final override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        try {
            GraphicsUtil.setupAAPainting(g2)
            paintShape(g2)
            if (isFocusOwner) {
                g2.color = JBUI.CurrentTheme.Focus.focusColor()
                g2.draw(shape(0.5))
            }
        }
        finally {
            g2.dispose()
        }
        super.paintComponent(g)
    }

    protected abstract fun paintShape(g: Graphics2D)

    /** The rounded square, made smaller by [inset] on every side. */
    protected fun shape(inset: Double = 0.0): RoundRectangle2D {
        val arc = maxOf(0.0, JBUI.scale(12) - 2 * inset)
        return RoundRectangle2D.Double(inset, inset, width - 2 * inset, height - 2 * inset, arc, arc)
    }
}
