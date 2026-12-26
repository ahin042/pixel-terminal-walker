package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.ui.ScrollPaneFactory
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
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

    private val walkSwitch = WalkSwitch(PixelWalkerBundle.message("walk.switch"))

    init {
        walkSwitch.isSelected = WalkSettings.getInstance().enabled
        walkSwitch.addActionListener { WalkSettings.getInstance().enabled = walkSwitch.isSelected }
        // The switch is shared by all projects, so it can also change in another window.
        ApplicationManager.getApplication().messageBus.connect(this)
            .subscribe(WalkSettingsListener.TOPIC, WalkSettingsListener { walkSwitch.isSelected = it })

        val content = ScrollingContent()
        content.add(JPanel(BorderLayout()).apply {
            isOpaque = false
            add(walkSwitch, BorderLayout.WEST)
        }, BorderLayout.NORTH)

        val scrollPane = ScrollPaneFactory.createScrollPane(content, true)
        scrollPane.horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        add(scrollPane, BorderLayout.CENTER)
    }

    override fun dispose() = Unit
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
