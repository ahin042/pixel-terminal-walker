package io.github.ahin042.pixelwalker.draw

import com.intellij.openapi.util.IconLoader
import com.intellij.ui.JBColor
import com.intellij.util.ui.GraphicsUtil
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.PixelWalkerIcons
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.Icon
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.plaf.basic.BasicButtonUI

/** Pen, eraser and eyedropper, of which one is active, followed by undo, redo and clear. */
internal class DrawingToolbar(private val session: DrawingSession) : JPanel() {

    private val tools = mapOf(
        DrawingTool.PEN to ToolButton("tool.pen", PixelWalkerIcons.PEN, PixelWalkerIcons.PEN_SELECTED),
        DrawingTool.ERASER to ToolButton("tool.eraser", PixelWalkerIcons.ERASER, PixelWalkerIcons.ERASER_SELECTED),
        DrawingTool.EYEDROPPER to
            ToolButton("tool.eyedropper", PixelWalkerIcons.EYEDROPPER, PixelWalkerIcons.EYEDROPPER_SELECTED),
    )
    private val undo = ToolButton("tool.undo", PixelWalkerIcons.UNDO)
    private val redo = ToolButton("tool.redo", PixelWalkerIcons.REDO)
    private val clear = ToolButton("tool.clear", PixelWalkerIcons.CLEAR)

    init {
        layout = BoxLayout(this, BoxLayout.X_AXIS)
        isOpaque = false
        for ((tool, button) in tools) {
            button.addActionListener { session.tool = tool }
            addWithGap(button)
        }
        addWithGap(Separator())
        undo.addActionListener { session.undo() }
        redo.addActionListener { session.redo() }
        clear.addActionListener { session.clear() }
        addWithGap(undo)
        addWithGap(redo)
        add(clear)
        refresh()
    }

    fun refresh() {
        for ((tool, button) in tools) button.isSelected = tool == session.tool
        undo.isEnabled = session.canUndo
        redo.isEnabled = session.canRedo
        clear.isEnabled = !session.grid.isBlank
    }

    private fun addWithGap(component: JComponent) {
        add(component)
        add(Box.createHorizontalStrut(JBUI.scale(4)))
    }

    private class Separator : JComponent() {
        init {
            alignmentY = CENTER_ALIGNMENT
        }

        override fun getPreferredSize(): Dimension = Dimension(1, JBUI.scale(18))

        override fun getMaximumSize(): Dimension = preferredSize

        override fun paintComponent(g: Graphics) {
            g.color = COLOR
            g.fillRect(0, 0, width, height)
        }

        private companion object {
            val COLOR = JBColor(0xEBECF0, 0x393B40)
        }
    }
}

/** A 28 px square icon button that is filled with the accent color while it is selected. */
internal class ToolButton(textKey: String, icon: Icon, selectedIcon: Icon = icon) : JButton(icon) {

    init {
        val text = PixelWalkerBundle.message(textKey)
        toolTipText = text
        getAccessibleContext().accessibleName = text
        this.selectedIcon = selectedIcon
        disabledIcon = IconLoader.getDisabledIcon(icon)
        border = JBUI.Borders.empty()
        margin = JBUI.emptyInsets()
        isOpaque = false
        isContentAreaFilled = false
        isBorderPainted = false
        isRolloverEnabled = true
        alignmentY = CENTER_ALIGNMENT
    }

    override fun updateUI() = setUI(BasicButtonUI())

    override fun getPreferredSize(): Dimension = JBUI.size(28)

    override fun getMinimumSize(): Dimension = preferredSize

    override fun getMaximumSize(): Dimension = preferredSize

    override fun paintComponent(g: Graphics) {
        val background = when {
            isSelected -> SELECTED
            isEnabled && model.isPressed -> JBUI.CurrentTheme.ActionButton.pressedBackground()
            isEnabled && model.isRollover -> JBUI.CurrentTheme.ActionButton.hoverBackground()
            else -> null
        }
        val g2 = g.create() as Graphics2D
        try {
            GraphicsUtil.setupAAPainting(g2)
            val arc = JBUI.scale(12)
            if (background != null) {
                g2.color = background
                g2.fillRoundRect(0, 0, width, height, arc, arc)
            }
            if (isFocusOwner) {
                g2.color = JBUI.CurrentTheme.Focus.focusColor()
                g2.drawRoundRect(0, 0, width - 1, height - 1, arc, arc)
            }
        }
        finally {
            g2.dispose()
        }
        super.paintComponent(g)
    }

    private companion object {
        val SELECTED = JBColor(0x3574F0, 0x3574F0)
    }
}
