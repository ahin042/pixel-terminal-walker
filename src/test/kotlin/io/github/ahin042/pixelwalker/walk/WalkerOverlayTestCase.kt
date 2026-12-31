package io.github.ahin042.pixelwalker.walk

import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.github.ahin042.pixelwalker.model.DefaultCharacters
import java.awt.Rectangle
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JRootPane

/** A window of 800x600 with an open terminal at the bottom, whose top edge is at 400. */
internal abstract class WalkerOverlayTestCase : BasePlatformTestCase() {

    /** There is no real window in tests, so the terminal says itself whether it is on screen. */
    protected class FakeTerminal : JPanel(null) {
        var onScreen = true
        override fun isShowing(): Boolean = onScreen
    }

    protected val rootPane = JRootPane()
    protected val terminal = FakeTerminal()
    protected var open = true
    protected lateinit var overlay: WalkerOverlay

    override fun setUp() {
        super.setUp()
        rootPane.setSize(800, 600)
        rootPane.layeredPane.setSize(800, 600)
        rootPane.contentPane.layout = null
        rootPane.contentPane.setSize(800, 600)
        // Tool window with a 30 px header above the terminal itself.
        val toolWindow = JPanel(null).apply { bounds = Rectangle(40, 400, 700, 200) }
        terminal.bounds = Rectangle(0, 30, 700, 170)
        toolWindow.add(terminal)
        rootPane.contentPane.add(toolWindow)

        overlay = WalkerOverlay { (terminal as JComponent).takeIf { open } }
        Disposer.register(testRootDisposable, overlay)
    }

    protected val picture = DefaultCharacters.create().first().grid
}
