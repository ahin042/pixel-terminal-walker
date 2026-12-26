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
 */
internal class CharacterRoster private constructor(val characters: List<PixelCharacter>, val selected: PixelCharacter?) {

    /** The same roster with another picture for one character; unchanged if that character is gone. */
    fun withGrid(id: String, grid: PixelGrid): CharacterRoster =
        of(characters.map { if (it.id == id) it.copy(grid = grid) else it }, selected?.id)

    /** Puts a new character at the front of the list and selects it. */
    fun withNewFirst(character: PixelCharacter): CharacterRoster = of(listOf(character) + characters, character.id)

    override fun equals(other: Any?): Boolean =
        this === other || other is CharacterRoster && characters == other.characters && selected == other.selected

    override fun hashCode(): Int = 31 * characters.hashCode() + selected.hashCode()

    override fun toString(): String = "CharacterRoster(${characters.map { it.name }}, selected=${selected?.name})"

    companion object {
        val EMPTY = CharacterRoster(emptyList(), null)

        /** Selects the first character if [selectedId] is missing or unknown. */
        fun of(characters: List<PixelCharacter>, selectedId: String?): CharacterRoster {
            require(characters.distinctBy { it.id }.size == characters.size) { "Duplicate character IDs" }
            return CharacterRoster(
                characters.toList(),
                characters.firstOrNull { it.id == selectedId } ?: characters.firstOrNull(),
            )
        }
    }
}
