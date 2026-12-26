package io.github.ahin042.pixelwalker.draw

import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.PixelCharacter
import io.github.ahin042.pixelwalker.model.PixelGrid
import io.github.ahin042.pixelwalker.model.PixelGrid.Cell

internal enum class DrawingTool { PEN, ERASER, EYEDROPPER }

/**
 * What one drawing panel does with the selected character. Every painted cell goes straight into the
 * [CharacterStore], which is why the walking character changes while the mouse is still down.
 *
 * @param toolChanged called when the tool or the color changes; changes of the picture are announced by the store
 */
internal class DrawingSession(
    private val store: CharacterStore,
    private val history: DrawingHistory,
    private val recentColors: RecentColors,
    private val toolChanged: () -> Unit = {},
) {
    /** One press-drag-release. [characterId] is null until something is painted on the empty board. */
    private class Stroke(var characterId: String?, val color: Int, var lastCell: Cell) {
        var recorded = false
    }

    private var stroke: Stroke? = null

    var tool: DrawingTool = DrawingTool.PEN
        set(value) {
            if (field == value) return
            field = value
            toolChanged()
        }

    var color: Int = DEFAULT_COLOR
        private set(value) {
            if (field == value) return
            field = value
            toolChanged()
        }

    /** The selected character's picture, or an empty board if there are no characters. */
    val grid: PixelGrid
        get() = store.roster.selected?.grid ?: BLANK

    val canUndo: Boolean
        get() = history.canUndo(store.roster.selected?.id)

    val canRedo: Boolean
        get() = history.canRedo(store.roster.selected?.id)

    /** Continues with the pen, because the other tools have no use for a color. */
    fun useColor(color: Int) {
        this.color = color or OPAQUE
        tool = DrawingTool.PEN
    }

    /** For a color that is not in the palette yet: also remembers it, so that it can be seen there. */
    fun useCustomColor(color: Int) {
        recentColors.add(color)
        useColor(color)
    }

    fun press(cell: Cell) {
        if (cell !in grid) return
        if (tool == DrawingTool.EYEDROPPER) {
            pick(cell)
            return
        }
        val color = if (tool == DrawingTool.ERASER) PixelGrid.TRANSPARENT else color
        stroke = Stroke(store.roster.selected?.id, color, cell).also { paint(it, listOf(cell)) }
    }

    /** [cell] may be outside of the board; the line still continues correctly when the mouse comes back. */
    fun dragTo(cell: Cell) {
        val stroke = stroke ?: return
        if (cell == stroke.lastCell) return
        paint(stroke, StrokeLine.between(stroke.lastCell, cell))
        stroke.lastCell = cell
    }

    fun release() {
        stroke = null
    }

    fun undo() = replaceFromHistory(history::undo)

    fun redo() = replaceFromHistory(history::redo)

    fun clear() {
        val character = store.roster.selected ?: return
        if (character.grid.isBlank) return
        history.record(character.id, character.grid)
        store.update { it.withGrid(character.id, PixelGrid.blank(character.grid.width, character.grid.height)) }
    }

    /** Takes the color of a cell and goes back to the pen, ready to draw with it. Empty cells have no color. */
    private fun pick(cell: Cell) {
        val picked = grid[cell.x, cell.y]
        if (picked == PixelGrid.TRANSPARENT) return
        if (BasicColor.find(picked) == null) useCustomColor(picked) else useColor(picked)
    }

    private fun paint(stroke: Stroke, cells: List<Cell>) {
        val id = stroke.characterId
        val before = if (id == null) BLANK else store.roster.characters.firstOrNull { it.id == id }?.grid ?: return
        val after = cells.filter { it in before }.fold(before) { grid, cell -> grid.with(cell.x, cell.y, stroke.color) }
        if (after === before) return

        val characterId = id ?: PixelCharacter.newId()
        stroke.characterId = characterId
        if (!stroke.recorded) {
            // Recorded once per stroke: one undo takes back everything from press to release.
            history.record(characterId, before)
            stroke.recorded = true
            if (stroke.color != PixelGrid.TRANSPARENT) recentColors.add(stroke.color)
        }
        store.update { roster ->
            if (id != null) roster.withGrid(id, after)
            else roster.withNewFirst(PixelCharacter(characterId, PixelCharacter.newName(roster.characters), after))
        }
    }

    private fun replaceFromHistory(step: (String, PixelGrid) -> PixelGrid?) {
        if (stroke != null) return
        val character = store.roster.selected ?: return
        val grid = step(character.id, character.grid) ?: return
        store.update { it.withGrid(character.id, grid) }
    }

    companion object {
        /** Yellow, the color that is selected in the design. */
        val DEFAULT_COLOR = BasicColor.YELLOW.color

        private const val OPAQUE = 0xFF shl 24

        private val BLANK = PixelGrid.blank()
    }
}
