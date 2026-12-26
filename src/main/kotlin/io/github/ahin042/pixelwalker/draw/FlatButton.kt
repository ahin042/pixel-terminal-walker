package io.github.ahin042.pixelwalker.draw

import com.intellij.util.ui.GraphicsUtil
import com.intellij.util.ui.JBUI
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.geom.RoundRectangle2D
import javax.swing.Icon
import javax.swing.JButton
import javax.swing.plaf.basic.BasicButtonUI

/** A button without the look of the current theme: a rounded square that draws itself, below an optional icon. */
internal abstract class FlatButton(icon: Icon? = null, private val radius: Int = 6) : JButton(icon) {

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

    /** The frame of a button that adds something. */
    protected fun paintDashedFrame(g: Graphics2D, color: Color) {
        if (model.isRollover) {
            g.color = JBUI.CurrentTheme.ActionButton.hoverBackground()
            g.fill(shape())
        }
        val dash = JBUI.scale(3).toFloat()
        g.color = color
        g.stroke = BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, floatArrayOf(dash, dash), 0f)
        g.draw(shape(0.5))
    }

    /** The rounded square, made smaller by [inset] on every side. */
    protected fun shape(inset: Double = 0.0): RoundRectangle2D {
        val arc = maxOf(0.0, 2.0 * JBUI.scale(radius) - 2 * inset)
        return RoundRectangle2D.Double(inset, inset, width - 2 * inset, height - 2 * inset, arc, arc)
    }
}
