package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.Disposable
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.DeletedCharacter
import java.awt.Component
import java.awt.Dimension
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JPanel
import javax.swing.SwingUtilities

/** All characters as tiles that wrap into as many rows as needed, with everything to add and delete them. */
internal class CharacterList(private val store: CharacterStore) : JPanel(null), Disposable {

    private val title = JBLabel(PixelWalkerBundle.message("characters.title")).apply {
        font = JBUI.Fonts.label(12f)
        foreground = JBColor(0x6C707E, 0x9DA0A8)
    }
    private val addTile = AddCharacterTile().apply {
        addActionListener { store.update { it.withNewDraft() } }
    }
    private val deleteButton = DeleteCharacterButton().apply {
        isVisible = false
        addActionListener { hovered?.let { delete(it.characterId) } }
    }
    private val notice = DeletedNotice()
    private var tiles: List<CharacterTile> = emptyList()
    private var hovered: CharacterTile? = null

    /** The delete button reaches out of its tile, so leaving one for the other must not count as leaving. */
    private val hoverListener = object : MouseAdapter() {
        override fun mouseEntered(e: MouseEvent) {
            (e.component as? CharacterTile)?.let(::hover)
        }

        override fun mouseExited(e: MouseEvent) {
            val point = SwingUtilities.convertPoint(e.component, e.point, this@CharacterList)
            val tile = hovered ?: return
            if (!tile.bounds.contains(point) && !deleteButton.bounds.contains(point)) hover(null)
        }
    }

    init {
        isOpaque = false
        deleteButton.addMouseListener(hoverListener)
        addComponentListener(object : ComponentAdapter() {
            // The number of rows depends on the width, so the panel around has to ask for the height again.
            override fun componentResized(e: ComponentEvent) = revalidate()
        })
        refresh()
    }

    fun refresh() {
        val roster = store.roster
        if (tiles.map { it.characterId } != roster.characters.map { it.id }) rebuild()
        tiles.forEachIndexed { index, tile ->
            tile.character = roster.characters[index]
            tile.isSelected = tile.characterId == roster.selected?.id
        }
        // While an empty character is waiting for its first cell, another one would make no sense.
        addTile.isVisible = roster.selected?.grid?.isBlank != true
    }

    private fun rebuild() {
        hover(null)
        val known = tiles.associateBy { it.characterId }
        tiles = store.roster.characters.map { character ->
            known[character.id] ?: CharacterTile(character).also { tile ->
                tile.addActionListener { store.update { it.select(tile.characterId) } }
                tile.addMouseListener(hoverListener)
            }
        }
        removeAll()
        // The first component is drawn on top of the others.
        add(notice)
        add(deleteButton)
        add(title)
        tiles.forEach(::add)
        add(addTile)
        revalidate()
        repaint()
    }

    private fun hover(tile: CharacterTile?) {
        hovered?.isHovered = false
        hovered = tile
        tile?.isHovered = true
        deleteButton.isVisible = tile != null
        if (tile != null) placeDeleteButton(tile)
    }

    private fun delete(id: String) {
        val deleted = DeletedCharacter.from(store.roster, id)
        store.update { it.without(id) }
        if (deleted == null) return
        notice.show(deleted.name) {
            notice.close()
            store.update(deleted::restoreTo)
        }
        revalidate()
    }

    override fun isOptimizedDrawingEnabled(): Boolean = false

    override fun getPreferredSize(): Dimension {
        val width = if (width > 0) width else JBUI.scale(TILE)
        return Dimension(width, firstRow() + (lastRow(columns(width)) + 1) * step() - gap())
    }

    override fun getMinimumSize(): Dimension = Dimension(0, preferredSize.height)

    override fun doLayout() {
        title.setBounds(0, 0, title.preferredSize.width, title.preferredSize.height)
        val columns = columns(width)
        (tiles + addTile).forEachIndexed { index, tile ->
            tile.setBounds(index % columns * step(), firstRow() + index / columns * step(), JBUI.scale(TILE), JBUI.scale(TILE))
        }
        hovered?.let(::placeDeleteButton)

        // Beside the last tiles, where there is usually room.
        val size = notice.preferredSize
        val noticeWidth = minOf(size.width, width)
        notice.setBounds(width - noticeWidth, firstRow() + lastRow(columns) * step(), noticeWidth, size.height)
    }

    private fun placeDeleteButton(tile: Component) {
        val size = deleteButton.preferredSize
        val x = minOf(tile.x + JBUI.scale(37), width - size.width)
        deleteButton.setBounds(x, tile.y - JBUI.scale(7), size.width, size.height)
    }

    private fun lastRow(columns: Int): Int {
        val visible = tiles.size + if (addTile.isVisible) 1 else 0
        return maxOf(0, visible - 1) / columns
    }

    private fun columns(width: Int): Int = maxOf(1, (width + gap()) / step())

    private fun step() = JBUI.scale(TILE) + gap()

    private fun gap() = JBUI.scale(8)

    /** Below the title. */
    private fun firstRow() = JBUI.scale(22)

    override fun dispose() = notice.close()

    private companion object {
        const val TILE = 48
    }
}
