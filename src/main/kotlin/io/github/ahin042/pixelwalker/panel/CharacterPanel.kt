package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.colors.EditorColorsListener
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.ui.JBColor
import com.intellij.ui.ScrollPaneFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.panels.VerticalLayout
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.draw.DrawingHistory
import io.github.ahin042.pixelwalker.draw.DrawingSession
import io.github.ahin042.pixelwalker.draw.DrawingToolbar
import io.github.ahin042.pixelwalker.draw.PixelCanvas
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.CharacterStoreListener
import io.github.ahin042.pixelwalker.walk.WalkSettings
import io.github.ahin042.pixelwalker.walk.WalkSettingsListener
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.Rectangle
import javax.swing.JPanel
import javax.swing.ScrollPaneConstants
import javax.swing.Scrollable
import javax.swing.SwingConstants

/**
 * The whole "my character" panel. Everything sits in one vertically scrolling area, so nothing at the
 * bottom gets cut off when the tool window is short.
 */
internal class CharacterPanel : JPanel(BorderLayout()), Disposable {

    private val session = DrawingSession(CharacterStore.getInstance(), DrawingHistory.getInstance(), ::refresh)
    private val canvas = PixelCanvas(session)
    private val toolbar = DrawingToolbar(session)
    private val walkSwitch = WalkSwitch(PixelWalkerBundle.message("walk.switch"))
    private val status = JBLabel().apply {
        font = JBUI.Fonts.label(12f)
        foreground = SECONDARY_TEXT
    }

    init {
        walkSwitch.addActionListener {
            // An empty board only shows the switch as off. The setting itself stays as the user left it.
            if (!session.grid.isBlank) WalkSettings.getInstance().enabled = walkSwitch.isSelected
            refresh()
        }

        // Characters and settings are shared by all projects, so they can also change in another window.
        ApplicationManager.getApplication().messageBus.connect(this).apply {
            subscribe(CharacterStoreListener.TOPIC, CharacterStoreListener { refresh() })
            subscribe(WalkSettingsListener.TOPIC, WalkSettingsListener { refresh() })
            subscribe(EditorColorsManager.TOPIC, EditorColorsListener { canvas.repaint() })
        }

        val rows = JPanel(VerticalLayout(JBUI.scale(16))).apply {
            isOpaque = false
            add(drawingArea())
            add(JPanel(BorderLayout()).apply {
                isOpaque = false
                add(walkSwitch, BorderLayout.WEST)
                add(status, BorderLayout.EAST)
            })
        }
        val scrollPane = ScrollPaneFactory.createScrollPane(ScrollingContent().apply { add(rows, BorderLayout.NORTH) }, true)
        scrollPane.horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        add(scrollPane, BorderLayout.CENTER)
        refresh()
    }

    private fun drawingArea() = JPanel(VerticalLayout(JBUI.scale(10), SwingConstants.LEFT)).apply {
        isOpaque = false
        add(canvas)
        add(toolbar)
    }

    private fun refresh() {
        val blank = session.grid.isBlank
        walkSwitch.isSelected = WalkSettings.getInstance().enabled && !blank
        status.text = PixelWalkerBundle.message(if (blank) "status.blank" else "status.saved")
        toolbar.refresh()
        canvas.repaint()
    }

    override fun dispose() = Unit

    private companion object {
        val SECONDARY_TEXT = JBColor(0x6C707E, 0x9DA0A8)
    }
}

/** As wide as the visible area (so it never scrolls sideways) and as tall as its content needs. */
internal class ScrollingContent : JPanel(BorderLayout()), Scrollable {

    init {
        border = JBUI.Borders.empty(4, 16, 14, 16)
    }

    override fun getPreferredScrollableViewportSize(): Dimension = preferredSize

    override fun getScrollableTracksViewportWidth(): Boolean = true

    override fun getScrollableTracksViewportHeight(): Boolean = false

    override fun getScrollableUnitIncrement(visibleRect: Rectangle, orientation: Int, direction: Int): Int =
        JBUI.scale(UNIT_INCREMENT)

    override fun getScrollableBlockIncrement(visibleRect: Rectangle, orientation: Int, direction: Int): Int =
        if (orientation == SwingConstants.VERTICAL) visibleRect.height else visibleRect.width

    private companion object {
        const val UNIT_INCREMENT = 16
    }
}
