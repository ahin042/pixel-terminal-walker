package io.github.ahin042.pixelwalker.draw

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.model.CharacterRoster
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.PixelCharacter
import io.github.ahin042.pixelwalker.model.PixelGrid
import io.github.ahin042.pixelwalker.model.PixelGrid.Cell

class DrawingSessionTest : BasePlatformTestCase() {
    private val red = 0xFFE5484D.toInt()
    private val yellow = DrawingSession.DEFAULT_COLOR
    private val store = CharacterStore()
    private val history = DrawingHistory()
    private val recentColors = RecentColors()
    private val session = DrawingSession(store, history, recentColors)

    override fun setUp() {
        super.setUp()
        store.update { CharacterRoster.of(listOf(blank("a"), blank("b")), "a") }
    }

    private fun blank(id: String) = PixelCharacter(id, id, PixelGrid.blank())

    private fun stroke(vararg cells: Cell) {
        session.press(cells.first())
        cells.drop(1).forEach(session::dragTo)
        session.release()
    }

    private fun painted(grid: PixelGrid = session.grid): Set<Cell> =
        (0 until grid.height).flatMap { y -> (0 until grid.width).map { Cell(it, y) } }
            .filterTo(HashSet()) { grid[it.x, it.y] != PixelGrid.TRANSPARENT }

    fun `test every painted cell reaches the store before the mouse is released`() {
        session.press(Cell(1, 1))
        assertEquals(yellow, store.roster.selected!!.grid[1, 1])

        session.dragTo(Cell(2, 1))
        assertEquals(yellow, store.roster.selected!!.grid[2, 1])
        assertTrue(store.roster.characters.last().grid.isBlank)
    }

    fun `test a fast drag leaves no holes`() {
        stroke(Cell(0, 0), Cell(15, 15))

        assertEquals((0..15).mapTo(HashSet()) { Cell(it, it) }, painted())
    }

    fun `test one drag is one undo`() {
        stroke(Cell(0, 0), Cell(5, 0), Cell(5, 5))
        val drawn = session.grid
        stroke(Cell(9, 9))

        session.undo()
        assertEquals(drawn, session.grid)
        session.undo()
        assertTrue(session.grid.isBlank)
        assertFalse(session.canUndo)

        session.redo()
        assertEquals(drawn, session.grid)
        assertTrue(session.canRedo)
    }

    fun `test drawing after an undo drops the redo steps`() {
        stroke(Cell(0, 0))
        session.undo()
        stroke(Cell(1, 1))

        assertFalse(session.canRedo)
    }

    fun `test a stroke that changes nothing is not an undo step`() {
        stroke(Cell(0, 0))
        stroke(Cell(0, 0))
        session.undo()

        assertFalse(session.canUndo)
        session.tool = DrawingTool.ERASER
        stroke(Cell(8, 8))
        assertFalse(session.canUndo)
        assertTrue(session.canRedo)
    }

    fun `test the line continues when the mouse leaves the board and comes back`() {
        stroke(Cell(14, 3), Cell(20, 3), Cell(20, 6), Cell(14, 6))

        assertEquals(setOf(Cell(14, 3), Cell(15, 3), Cell(15, 6), Cell(14, 6)), painted())
    }

    fun `test pressing outside of the board does nothing`() {
        stroke(Cell(16, 0), Cell(3, 0))

        assertTrue(session.grid.isBlank)
    }

    fun `test the eraser makes cells transparent`() {
        stroke(Cell(0, 0), Cell(3, 0))
        session.tool = DrawingTool.ERASER
        stroke(Cell(1, 0), Cell(2, 0))

        assertEquals(setOf(Cell(0, 0), Cell(3, 0)), painted())
    }

    fun `test the eyedropper takes the color and returns to the pen`() {
        session.useColor(red)
        stroke(Cell(4, 4))
        session.useColor(yellow)
        session.tool = DrawingTool.EYEDROPPER
        val before = session.grid

        stroke(Cell(0, 0))
        assertEquals(yellow, session.color)
        assertEquals(DrawingTool.EYEDROPPER, session.tool)

        stroke(Cell(4, 4), Cell(9, 4))
        assertEquals(red, session.color)
        assertEquals(DrawingTool.PEN, session.tool)
        assertEquals(before, session.grid)
    }

    fun `test the eyedropper shows an unknown color among the recent ones`() {
        val mint = 0xFF7ED6C1.toInt()
        store.update { it.withGrid("a", PixelGrid.blank().with(4, 4, mint).with(5, 5, red)) }

        session.tool = DrawingTool.EYEDROPPER
        stroke(Cell(5, 5))
        assertFalse("red is in the palette anyway", red in recentColors.colors)

        session.tool = DrawingTool.EYEDROPPER
        stroke(Cell(4, 4))
        assertEquals(mint, recentColors.colors.first())
    }

    fun `test a color becomes recent when something is painted with it`() {
        session.useColor(red)
        assertFalse(red in recentColors.colors)

        stroke(Cell(0, 0))
        assertEquals(red, recentColors.colors.first())
        val before = recentColors.colors

        session.tool = DrawingTool.ERASER
        stroke(Cell(0, 0))
        assertEquals(before, recentColors.colors)
    }

    fun `test clearing can be undone and an empty board has nothing to clear`() {
        session.clear()
        assertFalse(session.canUndo)

        stroke(Cell(0, 0), Cell(3, 3))
        val drawn = session.grid
        session.clear()
        assertTrue(session.grid.isBlank)

        session.undo()
        assertEquals(drawn, session.grid)
    }

    fun `test undo steps belong to one character`() {
        stroke(Cell(0, 0))
        store.update { CharacterRoster.of(it.characters, "b") }
        assertFalse(session.canUndo)

        session.undo()
        store.update { CharacterRoster.of(it.characters, "a") }
        assertEquals(setOf(Cell(0, 0)), painted())
        assertTrue(session.canUndo)
    }

    fun `test drawing without any character creates one with the first cell`() {
        store.update { CharacterRoster.EMPTY }
        stroke(Cell(2, 2), Cell(4, 2))

        val created = store.roster.characters.single()
        assertEquals(PixelWalkerBundle.message("character.auto.name", "1"), created.name)
        assertEquals(created, store.roster.selected)
        assertEquals(setOf(Cell(2, 2), Cell(3, 2), Cell(4, 2)), painted(created.grid))

        session.undo()
        assertTrue(session.grid.isBlank)
        assertEquals(1, store.roster.characters.size)
    }

    fun `test erasing without any character creates none`() {
        store.update { CharacterRoster.EMPTY }
        session.tool = DrawingTool.ERASER
        stroke(Cell(2, 2), Cell(4, 2))

        assertEquals(CharacterRoster.EMPTY, store.roster)
    }

    fun `test a character deleted during a stroke does not come back`() {
        session.press(Cell(0, 0))
        store.update { roster -> CharacterRoster.of(roster.characters.filter { it.id != "a" }, null) }
        session.dragTo(Cell(5, 0))
        session.release()

        assertEquals(listOf(blank("b")), store.roster.characters)
    }

    fun `test only the latest steps are kept`() {
        repeat(DrawingHistory.MAX_STEPS + 5) { history.record("a", PixelGrid.blank().with(it % 16, 0, red)) }

        var steps = 0
        while (history.undo("a", PixelGrid.blank()) != null) steps++
        assertEquals(DrawingHistory.MAX_STEPS, steps)
    }

    fun `test new names use the lowest free number`() {
        fun name(number: Int) = PixelWalkerBundle.message("character.auto.name", number.toString())
        val existing = listOf(name(1), name(3), "Sprout").map { PixelCharacter(it, it, PixelGrid.blank()) }

        assertEquals(name(2), PixelCharacter.newName(existing))
    }
}
