package io.github.ahin042.pixelwalker.panel

import com.intellij.ui.JBColor
import com.intellij.ui.components.ActionLink
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.GraphicsUtil
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import javax.swing.JPanel
import javax.swing.Timer

/** Says for a few seconds what was deleted, and offers to bring it back. */
internal class DeletedNotice : JPanel(BorderLayout(JBUI.scale(16), 0)) {

    private val message = JBLabel()
    private var undo: (() -> Unit)? = null
    private val timer = Timer(DURATION_MS) { close() }.apply { isRepeats = false }

    init {
        isOpaque = false
        isVisible = false
        border = JBUI.Borders.empty(0, 15)
        message.foreground = JBColor(0x000000, 0xDFE1E5)
        add(message, BorderLayout.CENTER)
        add(ActionLink(PixelWalkerBundle.message("characters.deleted.undo")) { undo?.invoke() }, BorderLayout.EAST)
    }

    /** Replaces a notice that is still visible: only the last deletion can be undone. */
    fun show(name: String, undo: () -> Unit) {
        message.text = PixelWalkerBundle.message("characters.deleted", name, ObjectParticle.after(name))
        this.undo = undo
        isVisible = true
        timer.restart()
    }

    fun close() {
        timer.stop()
        undo = null
        isVisible = false
    }

    override fun getPreferredSize(): Dimension = Dimension(super.getPreferredSize().width, JBUI.scale(HEIGHT))

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        try {
            GraphicsUtil.setupAAPainting(g2)
            val arc = JBUI.scale(16)
            g2.color = BORDER
            g2.fillRoundRect(0, 0, width, height, arc, arc)
            g2.color = BACKGROUND
            g2.fillRoundRect(1, 1, width - 2, height - 2, arc - 2, arc - 2)
        }
        finally {
            g2.dispose()
        }
    }

    companion object {
        const val DURATION_MS = 5000
        private const val HEIGHT = 36
        private val BACKGROUND = JBColor(0xFFFFFF, 0x393B40)
        private val BORDER = JBColor(0xC9CCD6, 0x4E5157)
    }
}
