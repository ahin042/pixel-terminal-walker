package io.github.ahin042.pixelwalker.model

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.github.ahin042.pixelwalker.PixelWalkerBundle

class CharacterRosterTest : BasePlatformTestCase() {
    private val red = 0xFFE5484D.toInt()
    private val drawn = PixelGrid.blank().with(0, 0, red)

    private fun character(id: String) = PixelCharacter(id, id, drawn)

    private fun roster(vararg ids: String, selected: String?) = CharacterRoster.of(ids.map(::character), selected)

    private val CharacterRoster.ids get() = characters.map { it.id }

    fun `test a new character comes first, is selected and gets a name`() {
        val roster = roster("a", "b", selected = "b").withNewDraft()

        assertEquals(PixelWalkerBundle.message("character.auto.name", "1"), roster.characters.first().name)
        assertEquals(roster.characters.first(), roster.selected)
        assertEquals(listOf("a", "b"), roster.ids.drop(1))
        assertEquals("only one at a time", roster, roster.withNewDraft())
    }

    fun `test an unpainted character disappears when another one is selected`() {
        val before = roster("a", "b", selected = "a")

        assertEquals(before.select("b"), before.withNewDraft().select("b"))
    }

    fun `test a painted character stays first when another one is selected`() {
        val draft = roster("a", selected = "a").withNewDraft()
        val id = draft.selected!!.id
        val painted = draft.withGrid(id, drawn)

        assertFalse(painted.isDraft(id))
        assertEquals(listOf(id, "a"), painted.select("a").ids)
    }

    fun `test a character that was painted and emptied again stays`() {
        val draft = roster("a", selected = "a").withNewDraft()
        val id = draft.selected!!.id
        val emptied = draft.withGrid(id, drawn).withGrid(id, PixelGrid.blank())

        assertEquals(listOf(id, "a"), emptied.select("a").ids)
        assertEquals(emptied, emptied.withoutDraft())
    }

    fun `test the saved form has no draft and the previous selection`() {
        val before = roster("a", "b", selected = "b")

        assertEquals(before, before.withNewDraft().withoutDraft())
        assertEquals(CharacterRoster.EMPTY, CharacterRoster.EMPTY.withNewDraft().withoutDraft())
    }

    fun `test deleting the selected character selects the next, then the previous one`() {
        val roster = roster("a", "b", "c", selected = "b")

        assertEquals("c", roster.without("b").selected?.id)
        assertEquals("a", roster.without("b").without("c").selected?.id)
        assertEquals(CharacterRoster.EMPTY, roster.without("b").without("c").without("a"))
    }

    fun `test deleting another character keeps the selection`() {
        assertEquals(roster("b", selected = "b"), roster("a", "b", selected = "b").without("a"))
        assertEquals(roster("a", selected = "a"), roster("a", selected = "a").without("unknown"))
    }

    private fun deleteAndRestore(roster: CharacterRoster, id: String, meanwhile: (CharacterRoster) -> CharacterRoster = { it }) =
        DeletedCharacter.from(roster, id)!!.restoreTo(meanwhile(roster.without(id)))

    fun `test a deleted character returns to its place and is selected again`() {
        for (id in listOf("a", "b", "c")) for (selected in listOf("a", "b", "c")) {
            val roster = roster("a", "b", "c", selected = selected)
            assertEquals("$id of $roster", roster, deleteAndRestore(roster, id))
        }
        val only = roster("a", selected = "a")
        assertEquals(only, deleteAndRestore(only, "a"))
    }

    fun `test restoring does not take the selection away from the user`() {
        val restored = deleteAndRestore(roster("a", "b", "c", selected = "a"), "a") { it.select("c") }

        assertEquals(roster("a", "b", "c", selected = "c"), restored)
    }

    fun `test restoring keeps a new character that was added meanwhile`() {
        val restored = deleteAndRestore(roster("a", "b", selected = "a"), "a") { it.withNewDraft() }

        assertTrue(restored.isDraft(restored.selected!!.id))
        assertEquals(listOf("a", "b"), restored.ids.drop(1))
    }

    fun `test restoring works when the neighbor is gone and never doubles`() {
        val roster = roster("a", "b", "c", selected = "c")

        assertEquals(listOf("c", "a"), deleteAndRestore(roster, "a") { it.without("b") }.ids)
        val deleted = DeletedCharacter.from(roster, "a")!!
        val once = deleted.restoreTo(roster.without("a"))
        assertEquals(once, deleted.restoreTo(once))
    }

    fun `test there is nothing to restore after deleting an unpainted character`() {
        val roster = roster("a", selected = "a").withNewDraft()

        assertNull(DeletedCharacter.from(roster, roster.selected!!.id))
        assertEquals(roster("a", selected = "a"), roster.without(roster.selected.id))
    }

    fun `test default characters are added at the end with new IDs`() {
        val defaults = DefaultCharacters.create()
        val roster = CharacterRoster.of(defaults, defaults[1].id).withAdded(DefaultCharacters.create())

        val names = defaults.map { it.name }
        assertEquals(names + names, roster.characters.map { it.name })
        assertEquals(defaults, roster.characters.take(3))
        assertEquals(defaults[1], roster.selected)
        assertEquals(names.first(), CharacterRoster.EMPTY.withAdded(DefaultCharacters.create()).selected?.name)
    }
}
