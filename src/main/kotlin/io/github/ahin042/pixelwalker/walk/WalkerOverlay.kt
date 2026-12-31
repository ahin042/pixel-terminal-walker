package io.github.ahin042.pixelwalker.walk

import com.intellij.openapi.Disposable
import com.intellij.openapi.diagnostic.logger
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.model.PixelGrid
import java.awt.Component
import java.awt.Cursor
import java.awt.Frame
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Rectangle
import java.awt.Window
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.HierarchyEvent
import java.awt.event.HierarchyListener
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.event.WindowStateListener
import javax.swing.JComponent
import javax.swing.JLayeredPane
import javax.swing.JRootPane
import javax.swing.SwingUtilities
import javax.swing.Timer
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * A transparent layer in the IDE window's [JLayeredPane] in which the character walks along the top edge
 * of the "ground" component (the Terminal tool window). A click on the character makes it jump; everything
 * else goes to whatever is underneath.
 *
 * Everything here runs on the EDT. The timer only runs while the character can really be seen; the
 * listeners below bring it back when the terminal shows up again.
 *
 * @param groundProvider the component to walk on, or null while the terminal is closed
 */
internal class WalkerOverlay(private val groundProvider: () -> JComponent?) : JComponent(), Disposable {

    /** The character to show, or null if nothing should walk. */
    var picture: PixelGrid? = null
        set(value) {
            if (field == value) return
            field = value
            repaint()
            sync()
        }

    val isWalking: Boolean
        get() = timer.isRunning

    private val motion = WalkerMotion()
    private val jump = WalkerJump()
    private val timer = Timer(TICK_MS) { tick() }.apply { isCoalesce = true }
    private var lastTickNanos = 0L
    private var disposed = false

    /** Y of the terminal's top edge inside this overlay. */
    private var groundY = 0

    private var ground: JComponent? = null
    private var window: Window? = null

    private val groundShowingListener = HierarchyListener { e ->
        if (e.changeFlags and HierarchyEvent.SHOWING_CHANGED.toLong() != 0L) syncLater()
    }
    private val groundSizeListener = object : ComponentAdapter() {
        override fun componentResized(e: ComponentEvent) = syncLater()
    }
    private val windowStateListener = WindowStateListener { syncLater() }

    init {
        isOpaque = false
        isVisible = false
        isFocusable = false
        cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        addMouseListener(object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) {
                if (SwingUtilities.isLeftMouseButton(e)) jump.jump()
            }
        })
    }

    /** Clicks, hovering and the mouse cursor belong to whatever is underneath, except on the character itself. */
    override fun contains(x: Int, y: Int): Boolean = picture?.let { spriteBounds(it).contains(x, y) } ?: false

    /** Shows, moves or hides the character so that it matches the terminal's current state. */
    fun sync() {
        if (disposed) return
        val current = groundProvider() ?: ground
        observe(current)

        val placement = if (picture != null && current != null && canBeSeen(current)) placementOver(current) else null
        if (placement == null) {
            timer.stop()
            detach()
            return
        }

        val (layeredPane, newBounds, newGroundY) = placement
        if (parent !== layeredPane) {
            detach()
            layeredPane.setLayer(this, JLayeredPane.PALETTE_LAYER)
            layeredPane.add(this)
        }
        if (bounds != newBounds || groundY != newGroundY) {
            bounds = newBounds
            groundY = newGroundY
            repaint()
        }
        isVisible = true
        if (!timer.isRunning) {
            lastTickNanos = System.nanoTime()
            timer.start()
        }
    }

    override fun dispose() {
        disposed = true
        timer.stop()
        observe(null)
        detach()
    }

    private fun syncLater() {
        // Don't change the component tree from inside its own notification.
        SwingUtilities.invokeLater { sync() }
    }

    private fun canBeSeen(component: JComponent): Boolean {
        val frame = window as? Frame
        return component.isShowing && (frame == null || frame.extendedState and Frame.ICONIFIED == 0)
    }

    private data class Placement(val layeredPane: JLayeredPane, val bounds: Rectangle, val groundY: Int)

    private fun placementOver(groundComponent: JComponent): Placement? {
        val layeredPane = SwingUtilities.getRootPane(groundComponent)?.layeredPane ?: return null
        val area = toolWindowArea(groundComponent, layeredPane)
        if (area.width <= 0 || area.height <= 0) return null
        // If there is no room above the terminal (it fills the window), walk on its first rows instead.
        val groundLine = maxOf(area.y, JBUI.scale(SIZE + ROUNDING_MARGIN))
        // Room to jump is only a bonus: it must not push the ground down.
        val top = maxOf(0, groundLine - JBUI.scale(SIZE + ROUNDING_MARGIN + WalkerJump.MAX_HEIGHT))
        val height = groundLine - top
        return Placement(layeredPane, Rectangle(area.x, top, area.width, height), height)
    }

    /**
     * The visible area of the whole tool window. Its content component sits below its header, so climb to
     * the panel that includes the header (same width, at most a header's height taller). The feet then
     * touch the window's top edge.
     */
    private fun toolWindowArea(content: JComponent, target: Component): Rectangle {
        var panel: Component = content
        var candidate = content.parent
        while (candidate != null && candidate !is JRootPane && candidate !is JLayeredPane &&
               candidate.height <= content.height + JBUI.scale(MAX_HEADER_HEIGHT) &&
               candidate.width <= content.width + JBUI.scale(MAX_SIDE_INSETS)
        ) {
            panel = candidate
            val gap = candidate.insets
            if (gap.top > 0 && gap.left > 0 && gap.right > 0) {
                // Themes with rounded "islands" keep an empty gap around every tool window: the edge is inside.
                val inner = Rectangle(
                    gap.left, gap.top, panel.width - gap.left - gap.right, panel.height - gap.top - gap.bottom,
                )
                return SwingUtilities.convertRectangle(panel, inner, target)
            }
            candidate = candidate.parent
        }
        return SwingUtilities.convertRectangle(panel, Rectangle(0, 0, panel.width, panel.height), target)
    }

    private fun observe(component: JComponent?) {
        if (ground !== component) {
            ground?.removeHierarchyListener(groundShowingListener)
            ground?.removeComponentListener(groundSizeListener)
            ground = component
            component?.addHierarchyListener(groundShowingListener)
            component?.addComponentListener(groundSizeListener)
        }
        val newWindow = component?.let(SwingUtilities::getWindowAncestor)
        if (window !== newWindow) {
            window?.removeWindowStateListener(windowStateListener)
            window = newWindow
            newWindow?.addWindowStateListener(windowStateListener)
        }
    }

    private fun detach() {
        val layeredPane = parent ?: return
        val area = bounds
        layeredPane.remove(this)
        layeredPane.repaint(area.x, area.y, area.width, area.height)
        isVisible = false
    }

    private fun tick() {
        try {
            sync()
            val grid = picture
            if (!timer.isRunning || grid == null) return

            val before = spriteArea(grid)
            val now = System.nanoTime()
            val elapsedMs = (now - lastTickNanos) / 1_000_000.0
            lastTickNanos = now
            jump.advance(elapsedMs)
            motion.advance(elapsedMs, width - SpritePainter.width(grid, JBUI.scale(SIZE), displayScale()))
            // Only repaint where the character was and is: the overlay spans the whole terminal width.
            repaint(before.union(spriteArea(grid)))
        }
        catch (e: Exception) {
            LOG.warn("Pixel Walker: animation failed; hiding the character", e)
            timer.stop()
            detach()
        }
    }

    private fun displayScale(): Double = graphicsConfiguration?.defaultTransform?.scaleX ?: 1.0

    /** Y of the feet inside this overlay. */
    private fun feetY(): Int = groundY - JBUI.scale(jump.height.roundToInt())

    /** The part to repaint, a little larger than the character. */
    private fun spriteArea(grid: PixelGrid): Rectangle = spriteBounds(grid).apply { grow(1, 1) }

    private fun spriteBounds(grid: PixelGrid): Rectangle {
        val scale = displayScale()
        val size = JBUI.scale(SIZE)
        val left = floor(motion.x).toInt()
        val height = ceil(SpritePainter.height(grid, size, scale)).toInt()
        return Rectangle(left, feetY() - height, ceil(SpritePainter.width(grid, size, scale)).toInt() + 1, height)
    }

    override fun paintComponent(g: Graphics) {
        val grid = picture ?: return
        SpritePainter.paint(
            g as Graphics2D, grid, motion.x, feetY().toDouble(), JBUI.scale(SIZE), flipped = !motion.facingRight,
        )
    }

    companion object {
        private val LOG = logger<WalkerOverlay>()

        const val SIZE = 48

        /** Position update period (~60 fps). */
        private const val TICK_MS = 16

        /** On fractional display scales the picture may be a little larger than [SIZE]. */
        private const val ROUNDING_MARGIN = 16
        private const val MAX_HEADER_HEIGHT = 80
        private const val MAX_SIDE_INSETS = 40
    }
}
