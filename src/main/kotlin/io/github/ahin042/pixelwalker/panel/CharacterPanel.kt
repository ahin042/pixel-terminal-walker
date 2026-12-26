package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.colors.EditorColorsListener
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.ui.ColorChooserService
import com.intellij.ui.ColorPickerListener
import com.intellij.ui.JBColor
import com.intellij.ui.ScrollPaneFactory
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.draw.ColorPalette
import io.github.ahin042.pixelwalker.draw.DrawingHistory
import io.github.ahin042.pixelwalker.draw.DrawingSession
import io.github.ahin042.pixelwalker.draw.DrawingToolbar
import io.github.ahin042.pixelwalker.draw.PixelCanvas
import io.github.ahin042.pixelwalker.draw.RecentColors
import io.github.ahin042.pixelwalker.draw.RecentColorsListener
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.CharacterStoreListener
import io.github.ahin042.pixelwalker.walk.WalkSettings
import io.github.ahin042.pixelwalker.walk.WalkSettingsListener
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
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
internal class CharacterPanel(private val project: Project) : JPanel(BorderLayout()), Disposable {

    private val recentColors = RecentColors.getInstance()
    private val session =
        DrawingSession(CharacterStore.getInstance(), DrawingHistory.getInstance(), recentColors, ::refresh)
    private val canvas = PixelCanvas(session)
    private val toolbar = DrawingToolbar(session)
    private val palette = ColorPalette(session, recentColors, ::chooseColor)
    private val characters = CharacterList(CharacterStore.getInstance())
    private val walkSwitch = WalkSwitch(PixelWalkerBundle.message("walk.switch"))
    private val status = JBLabel("", SwingConstants.RIGHT).apply {
        font = JBUI.Fonts.label(12f)
        foreground = SECONDARY_TEXT
    }

    init {
        Disposer.register(this, characters)
        walkSwitch.addActionListener {
            // An empty board only shows the switch as off. The setting itself stays as the user left it.
            if (!session.grid.isBlank) WalkSettings.getInstance().enabled = walkSwitch.isSelected
            refresh()
        }

        // Characters and settings are shared by all projects, so they can also change in another window.
        ApplicationManager.getApplication().messageBus.connect(this).apply {
            subscribe(CharacterStoreListener.TOPIC, CharacterStoreListener { refresh() })
            subscribe(WalkSettingsListener.TOPIC, WalkSettingsListener { refresh() })
            subscribe(RecentColorsListener.TOPIC, RecentColorsListener { refresh() })
            subscribe(EditorColorsManager.TOPIC, EditorColorsListener { canvas.repaint() })
        }

        val rows = PanelRows().apply {
            add(DrawingArea(canvas, toolbar, palette))
            add(characters)
            add(JPanel(BorderLayout(JBUI.scale(8), 0)).apply {
                isOpaque = false
                add(walkSwitch, BorderLayout.WEST)
                // In the center, so that it gets shortened instead of covering the switch.
                add(status, BorderLayout.CENTER)
            })
        }
        val scrollPane = ScrollPaneFactory.createScrollPane(ScrollingContent().apply { add(rows, BorderLayout.NORTH) }, true)
        scrollPane.horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        add(scrollPane, BorderLayout.CENTER)
        refresh()
    }

    private fun chooseColor(parent: Component, current: Color): Color? = ColorChooserService.instance.showDialog(
        project, parent, PixelWalkerBundle.message("palette.custom"), current, listeners = listOf(ChoosingListener),
    )

    private fun refresh() {
        val blank = session.grid.isBlank
        walkSwitch.isSelected = WalkSettings.getInstance().enabled && !blank
        status.text = PixelWalkerBundle.message(if (blank) "status.blank" else "status.saved")
        toolbar.refresh()
        palette.refresh()
        characters.refresh()
        canvas.repaint()
    }

    override fun dispose() = Unit

    /**
     * Does nothing, but has to be there: without any listener the IDE's dialog is meant for copying colors,
     * so its button says "Copy" and overwrites the clipboard.
     */
    private object ChoosingListener : ColorPickerListener {
        override fun colorChanged(color: Color?) = Unit

        override fun closed(color: Color?) = Unit
    }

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
