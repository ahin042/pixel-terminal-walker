package io.github.ahin042.pixelwalker.panel

import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.PixelWalkerIcons
import io.github.ahin042.pixelwalker.draw.FlatButton
import io.github.ahin042.pixelwalker.model.PixelCharacter
import io.github.ahin042.pixelwalker.walk.SpritePainter
import java.awt.Dimension
import java.awt.Graphics2D

private const val RADIUS = 8
private val BORDER = JBColor(0xC9CCD6, 0x393B40)

/** One character in the list. */
internal class CharacterTile(character: PixelCharacter) : FlatButton(radius = RADIUS) {

    val characterId: String = character.id

    var character: PixelCharacter = character
        set(value) {
            if (field == value) return
            field = value
            describe(value.name)
            repaint()
        }

    /** Also true while the mouse is on the delete button of this tile. */
    var isHovered: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            repaint()
        }

    init {
        describe(character.name)
    }

    override fun paintShape(g: Graphics2D) {
        g.color = if (isSelected) SELECTED else BORDER
        g.fill(shape())
        g.color = if (isHovered) HOVERED else BACKGROUND
        g.fill(shape(JBUI.scale(if (isSelected) 2 else 1).toDouble()))

        val grid = character.grid
        val size = JBUI.scale(PICTURE)
        val scale = g.transform.scaleX
        val left = (width - SpritePainter.width(grid, size, scale)) / 2
        val bottom = (height + SpritePainter.height(grid, size, scale)) / 2
        SpritePainter.paint(g, grid, left, bottom, size, flipped = false)
    }

    private companion object {
        const val PICTURE = 32
        val SELECTED = JBColor(0x3574F0, 0x3574F0)

        /** In light themes gray enough to show white characters. */
        val BACKGROUND = JBColor(0xDFE1E5, 0x2B2D30)
        val HOVERED = JBColor(0xD3D5DB, 0x393B40)
    }
}

/** The last tile in the list, which adds an empty character. */
internal class AddCharacterTile : FlatButton(PixelWalkerIcons.ADD_CHARACTER, RADIUS) {
    init {
        describe(PixelWalkerBundle.message("characters.add"))
    }

    override fun paintShape(g: Graphics2D) = paintDashedFrame(g, BORDER)
}

/** The round button at the corner of the tile under the mouse. */
internal class DeleteCharacterButton : FlatButton(PixelWalkerIcons.DELETE_CHARACTER, SIZE / 2) {
    init {
        describe(PixelWalkerBundle.message("characters.delete"))
        isFocusable = false
    }

    override fun getPreferredSize(): Dimension = JBUI.size(SIZE)

    override fun paintShape(g: Graphics2D) {
        g.color = if (model.isRollover) HOVERED else BACKGROUND
        g.fill(shape())
    }

    private companion object {
        const val SIZE = 18
        val BACKGROUND = JBColor(0xE5484D, 0xE5484D)
        val HOVERED = JBColor(0xD13B40, 0xF0595E)
    }
}
