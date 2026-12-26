package io.github.ahin042.pixelwalker.draw

import com.intellij.ui.JBColor
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.PixelWalkerIcons
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.Graphics2D
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * The 16 fixed colors, the recent ones and the button for any other color.
 *
 * @param chooseColor asks the user for a color, starting from the given one; null if they cancel
 */
internal class ColorPalette(
    private val session: DrawingSession,
    private val recentColors: RecentColors,
    private val chooseColor: (parent: Component, current: Color) -> Color?,
) : JPanel(null) {

    private val basicTitle = title("palette.basic")
    private val basic = BasicColor.entries.map { basic ->
        Swatch().apply {
            show(basic.color, basic.displayName)
            addActionListener { session.useColor(basic.color) }
        }
    }
    private val recentTitle = title("palette.recent")
    private val recent = List(RecentColors.COUNT) { index ->
        Swatch().apply { addActionListener { session.useColor(recentColors.colors[index]) } }
    }
    private val custom = CustomColorButton().apply { addActionListener { pickCustomColor() } }

    private var columns = WIDE_COLUMNS
    private var swatchSize = JBUI.scale(WIDE_SWATCH)

    init {
        isOpaque = false
        add(basicTitle)
        basic.forEach(::add)
        add(recentTitle)
        recent.forEach(::add)
        add(custom)
        refresh()
    }

    fun refresh() {
        val current = session.color
        basic.forEachIndexed { index, swatch -> swatch.isSelected = BasicColor.entries[index].color == current }
        recent.forEachIndexed { index, swatch ->
            val color = recentColors.colors[index]
            val basicColor = BasicColor.find(color)
            swatch.show(color, basicColor?.displayName ?: "#%06X".format(color and 0xFFFFFF))
            // Only one swatch is marked: a fixed color is marked among the fixed ones.
            swatch.isSelected = basicColor == null && color == current
        }
    }

    /** Four columns, for the place next to the board. */
    fun arrangeBesideBoard() = arrange(WIDE_COLUMNS, JBUI.scale(WIDE_SWATCH))

    /** Eight columns that are together exactly as wide as the board above. */
    fun arrangeBelowBoard(boardWidth: Int) =
        arrange(NARROW_COLUMNS, (boardWidth - (NARROW_COLUMNS - 1) * gap()) / NARROW_COLUMNS)

    private fun arrange(columns: Int, swatchSize: Int) {
        if (this.columns == columns && this.swatchSize == swatchSize) return
        this.columns = columns
        this.swatchSize = swatchSize
        invalidate()
    }

    override fun getPreferredSize(): Dimension =
        Dimension(columns * (swatchSize + gap()) - gap(), recentTop() + titleHeight() + swatchSize)

    override fun getMinimumSize(): Dimension = preferredSize

    override fun doLayout() {
        place(basicTitle, 0)
        placeSwatches(basic, titleHeight())
        place(recentTitle, recentTop())
        placeSwatches(recent + custom, recentTop() + titleHeight())
    }

    private fun place(title: JComponent, y: Int) {
        val size = title.preferredSize
        title.setBounds(0, maxOf(0, y + (JBUI.scale(TITLE_TEXT_HEIGHT) - size.height) / 2), size.width, size.height)
    }

    private fun placeSwatches(swatches: List<JComponent>, top: Int) = swatches.forEachIndexed { index, swatch ->
        val step = swatchSize + gap()
        swatch.setBounds(index % columns * step, top + index / columns * step, swatchSize, swatchSize)
    }

    private fun recentTop(): Int {
        val rows = (basic.size + columns - 1) / columns
        return titleHeight() + rows * (swatchSize + gap()) - gap() + JBUI.scale(10)
    }

    private fun gap() = JBUI.scale(8)

    /** From the top of a title to the swatches below it. */
    private fun titleHeight() = JBUI.scale(TITLE_TEXT_HEIGHT + 10)

    private fun title(textKey: String) = JBLabel(PixelWalkerBundle.message(textKey)).apply {
        font = JBUI.Fonts.label(12f)
        foreground = TITLE
    }

    private fun pickCustomColor() {
        val chosen = chooseColor(this, Color(session.color)) ?: return
        session.useCustomColor(chosen.rgb)
    }

    private companion object {
        const val WIDE_COLUMNS = 4
        const val WIDE_SWATCH = 29
        const val NARROW_COLUMNS = 8
        const val TITLE_TEXT_HEIGHT = 14
        val TITLE = JBColor(0x6C707E, 0x9DA0A8)
    }
}

private val BORDER = JBColor(0xC9CCD6, 0x4E5157)

/** One color, with a thick frame while it is the current one. */
internal class Swatch : FlatButton() {
    var color: Int = 0
        private set

    fun show(color: Int, name: String) {
        this.color = color
        describe(name)
        repaint()
    }

    override fun paintShape(g: Graphics2D) {
        val frame = JBUI.scale(if (isSelected) 2 else 1).toDouble()
        g.color = if (isSelected) SELECTED else BORDER
        g.fill(shape())
        g.color = Color(color)
        g.fill(shape(frame))
    }

    private companion object {
        val SELECTED = JBColor(0x3574F0, 0xFFFFFF)
    }
}

internal class CustomColorButton : FlatButton(PixelWalkerIcons.ADD_COLOR) {
    init {
        describe(PixelWalkerBundle.message("palette.custom"))
    }

    override fun paintShape(g: Graphics2D) {
        if (model.isRollover) {
            g.color = JBUI.CurrentTheme.ActionButton.hoverBackground()
            g.fill(shape())
        }
        val dash = JBUI.scale(3).toFloat()
        g.color = BORDER
        g.stroke = BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, floatArrayOf(dash, dash), 0f)
        g.draw(shape(0.5))
    }
}
