package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ui.components.ActionLink
import com.intellij.util.ui.UIUtil
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.model.CharacterRoster
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.CharacterStoreListener
import io.github.ahin042.pixelwalker.model.PixelCharacter
import io.github.ahin042.pixelwalker.model.PixelGrid
import java.awt.Component
import java.awt.Point
import java.awt.Rectangle
import java.awt.event.MouseEvent
import javax.swing.JLabel

class CharacterListTest : BasePlatformTestCase() {
    private val drawn = PixelGrid.blank().with(0, 0, 0xFFE5484D.toInt())
    private val store = CharacterStore()
    private lateinit var list: CharacterList

    override fun setUp() {
        super.setUp()
        fill(3)
        list = CharacterList(store)
        Disposer.register(testRootDisposable, list)
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
            .subscribe(CharacterStoreListener.TOPIC, CharacterStoreListener { list.refresh(); layoutAt(list.width) })
        layoutAt(461)
    }

    private fun fill(count: Int) =
        store.update { CharacterRoster.of((1..count).map { PixelCharacter("$it", PixelWalkerBundle.message("character.auto.name", "$it"), drawn) }, "1") }

    private fun layoutAt(width: Int) {
        list.setSize(width, 1)
        list.setSize(width, list.preferredSize.height)
        list.doLayout()
    }

    private val tiles get() = list.components.filterIsInstance<CharacterTile>()
    private val addTile get() = list.components.filterIsInstance<AddCharacterTile>().single()
    private val deleteButton get() = list.components.filterIsInstance<DeleteCharacterButton>().single()
    private val notice get() = list.components.filterIsInstance<DeletedNotice>().single()

    private fun mouse(component: Component, id: Int, inList: Point) =
        component.dispatchEvent(MouseEvent(component, id, 0, 0, inList.x - component.x, inList.y - component.y, 0, false))

    private fun hover(tile: CharacterTile) = mouse(tile, MouseEvent.MOUSE_ENTERED, Point(tile.x + 5, tile.y + 5))

    private fun delete(index: Int) {
        hover(tiles[index])
        deleteButton.doClick()
    }

    fun `test tiles are placed as in the design`() {
        assertEquals(listOf(0, 56, 112), tiles.map { it.x })
        assertEquals(Rectangle(168, 22, 48, 48), addTile.bounds)
        assertEquals(70, list.preferredSize.height)
        assertEquals(listOf(true, false, false), tiles.map { it.isSelected })
    }

    fun `test tiles wrap and stay inside at any width`() {
        fill(12)
        for (width in 60..600 step 7) {
            layoutAt(width)
            for (tile in tiles + addTile) {
                assertTrue("$width: ${tile.bounds}", tile.x + tile.width <= width && tile.y + tile.height <= list.height)
            }
            assertEquals(13, (tiles + addTile).map { it.location }.distinct().size)
        }
    }

    fun `test clicking a tile selects its character`() {
        tiles[1].doClick()

        assertEquals("2", store.roster.selected?.id)
        assertEquals(listOf(false, true, false), tiles.map { it.isSelected })
    }

    fun `test the add button is hidden until the new character is painted`() {
        addTile.doClick()
        assertEquals(4, tiles.size)
        assertTrue(tiles[0].isSelected)
        assertFalse(addTile.isVisible)

        store.update { it.withGrid(it.selected!!.id, drawn) }
        assertTrue(addTile.isVisible)
        assertEquals(PixelWalkerBundle.message("character.auto.name", "4"), tiles[0].character.name)
        assertEquals(drawn, tiles[0].character.grid)
    }

    fun `test an unpainted character leaves the list when another one is clicked`() {
        addTile.doClick()
        tiles[2].doClick()

        assertEquals(listOf("1", "2", "3"), tiles.map { it.characterId })
        assertTrue(tiles[1].isSelected && addTile.isVisible)
    }

    fun `test the delete button appears on the tile under the mouse only`() {
        assertFalse(deleteButton.isVisible)
        hover(tiles[1])
        assertTrue(deleteButton.isVisible && tiles[1].isHovered)
        assertEquals(Rectangle(56 + 37, 22 - 7, 18, 18), deleteButton.bounds)

        val outsideOfTile = Point(56 + 50, 17)
        mouse(tiles[1], MouseEvent.MOUSE_EXITED, outsideOfTile)
        assertTrue("still on the button", deleteButton.isVisible)

        mouse(deleteButton, MouseEvent.MOUSE_EXITED, Point(300, 5))
        assertFalse(deleteButton.isVisible || tiles[1].isHovered)
    }

    fun `test the delete button is not cut off at the right edge`() {
        layoutAt(160)
        hover(tiles[2])

        assertEquals(160, deleteButton.x + deleteButton.width)
    }

    fun `test deleting shows a notice that brings the character back`() {
        val before = store.roster
        val name = tiles[0].character.name
        delete(0)

        assertEquals("2", store.roster.selected?.id)
        assertTrue(notice.isVisible)
        assertFalse(deleteButton.isVisible)
        val text = PixelWalkerBundle.message("characters.deleted", name, ObjectParticle.after(name))
        assertEquals(text, UIUtil.findComponentOfType(notice, JLabel::class.java)!!.text)
        assertEquals(461, notice.x + notice.width)
        assertEquals(22, notice.y)

        UIUtil.findComponentOfType(notice, ActionLink::class.java)!!.doClick()
        assertEquals(before, store.roster)
        assertFalse(notice.isVisible)
    }

    fun `test deleting an unpainted character needs no notice`() {
        addTile.doClick()
        delete(0)

        assertEquals(listOf("1", "2", "3"), tiles.map { it.characterId })
        assertFalse(notice.isVisible)
    }

    fun `test everything can be deleted`() {
        repeat(3) { delete(0) }

        assertEquals(CharacterRoster.EMPTY, store.roster)
        assertTrue(tiles.isEmpty() && addTile.isVisible)
        assertEquals(0, addTile.x)
    }

    fun `test the particle follows the pronunciation of the name`() {
        val expected = mapOf(
            "새싹" to true, "고양이" to false, "머그컵" to true,
            "캐릭터 1" to true, "캐릭터 2" to false, "캐릭터 3" to true, "캐릭터 4" to false, "캐릭터 5" to false,
            "캐릭터 6" to true, "캐릭터 7" to true, "캐릭터 8" to true, "캐릭터 9" to false, "캐릭터 10" to true,
            "Cat" to null, "" to null,
        )
        assertEquals(expected, expected.keys.associateWith(ObjectParticle::endsWithConsonant))
    }
}
