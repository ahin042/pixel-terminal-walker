package io.github.ahin042.pixelwalker.model

import io.github.ahin042.pixelwalker.PixelWalkerBundle
import java.util.UUID

internal data class PixelCharacter(val id: String, val name: String, val grid: PixelGrid) {
    companion object {
        fun newId(): String = UUID.randomUUID().toString()

        /** The lowest "Character N" that is not in use yet. */
        fun newName(existing: List<PixelCharacter>): String {
            val used = existing.mapTo(HashSet()) { it.name }
            return generateSequence(1) { it + 1 }
                .map { PixelWalkerBundle.message("character.auto.name", it.toString()) }
                .first { it !in used }
        }
    }
}

/**
 * All characters in list order plus the selected one. Immutable. The selection always points to an
 * existing character, and is null only when there are no characters.
 *
 * A character that was just added and never painted is a draft. It is always the selected one: selecting
 * another character removes it, and it is not saved.
 */
internal class CharacterRoster private constructor(
    val characters: List<PixelCharacter>,
    val selected: PixelCharacter?,
    private val draft: Draft?,
) {
    /** [previousId] is what was selected before the draft was added. */
    private data class Draft(val id: String, val previousId: String?)

    fun isDraft(id: String): Boolean = draft?.id == id

    fun select(id: String): CharacterRoster =
        if (id == selected?.id || characters.none { it.id == id }) this else of(charactersWithoutDraft(), id)

    /** Adds an empty character at the front and selects it. There is never more than one draft. */
    fun withNewDraft(): CharacterRoster {
        if (draft != null) return this
        val character = PixelCharacter(PixelCharacter.newId(), PixelCharacter.newName(characters), PixelGrid.blank())
        return create(listOf(character) + characters, character.id, Draft(character.id, selected?.id))
    }

    /** What to save: without the draft, and with the character selected that was selected before it. */
    fun withoutDraft(): CharacterRoster = if (draft == null) this else of(charactersWithoutDraft(), draft.previousId)

    /** The same roster with another picture for one character; unchanged if that character is gone. */
    fun withGrid(id: String, grid: PixelGrid): CharacterRoster = create(
        characters.map { if (it.id == id) it.copy(grid = grid) else it },
        selected?.id,
        draft.takeUnless { isDraft(id) && !grid.isBlank },
    )

    /** Puts a new character at the front of the list and selects it. */
    fun withNewFirst(character: PixelCharacter): CharacterRoster =
        of(listOf(character) + charactersWithoutDraft(), character.id)

    /** Adds characters at the end and keeps the selection. */
    fun withAdded(added: List<PixelCharacter>): CharacterRoster = create(characters + added, selected?.id, draft)

    /** If the selected character is removed, the next one is selected, or the previous one if there is none. */
    fun without(id: String): CharacterRoster {
        val index = characters.indexOfFirst { it.id == id }
        if (index < 0) return this
        val neighbor = characters.getOrNull(index + 1) ?: characters.getOrNull(index - 1)
        return create(
            characters.filter { it.id != id },
            if (selected?.id == id) neighbor?.id else selected?.id,
            draft.takeUnless { isDraft(id) },
        )
    }

    /** Puts a character in front of the one with the ID [nextId], or at the end if that is gone. */
    fun withInserted(character: PixelCharacter, nextId: String?): CharacterRoster {
        if (characters.any { it.id == character.id }) return this
        val index = characters.indexOfFirst { it.id == nextId }.takeIf { it >= 0 } ?: characters.size
        return create(characters.take(index) + character + characters.drop(index), selected?.id, draft)
    }

    private fun charactersWithoutDraft() = characters.filter { it.id != draft?.id }

    override fun equals(other: Any?): Boolean =
        this === other ||
            other is CharacterRoster && characters == other.characters && selected == other.selected && draft == other.draft

    override fun hashCode(): Int = 31 * characters.hashCode() + selected.hashCode()

    override fun toString(): String = "CharacterRoster(${characters.map { it.name }}, selected=${selected?.name})"

    companion object {
        val EMPTY = CharacterRoster(emptyList(), null, null)

        /** Selects the first character if [selectedId] is missing or unknown. */
        fun of(characters: List<PixelCharacter>, selectedId: String?): CharacterRoster =
            create(characters, selectedId, draft = null)

        private fun create(characters: List<PixelCharacter>, selectedId: String?, draft: Draft?): CharacterRoster {
            require(characters.distinctBy { it.id }.size == characters.size) { "Duplicate character IDs" }
            return CharacterRoster(
                characters.toList(),
                characters.firstOrNull { it.id == selectedId } ?: characters.firstOrNull(),
                draft,
            )
        }
    }
}
