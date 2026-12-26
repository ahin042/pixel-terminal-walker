package io.github.ahin042.pixelwalker.model

/** Everything that is needed to bring a deleted character back to where it was. */
internal class DeletedCharacter private constructor(
    private val character: PixelCharacter,
    private val nextId: String?,
    private val wasSelected: Boolean,
    private val selectedAfterwards: String?,
) {
    val name: String
        get() = character.name

    /** Selects the character again only if the user has not selected anything else in the meantime. */
    fun restoreTo(roster: CharacterRoster): CharacterRoster {
        val restored = roster.withInserted(character, nextId)
        return if (wasSelected && roster.selected?.id == selectedAfterwards) restored.select(character.id) else restored
    }

    companion object {
        /** Null if there is nothing worth restoring: an unknown character, or one that was never painted. */
        fun from(roster: CharacterRoster, id: String): DeletedCharacter? {
            val index = roster.characters.indexOfFirst { it.id == id }
            if (index < 0 || roster.isDraft(id)) return null
            return DeletedCharacter(
                character = roster.characters[index],
                nextId = roster.characters.getOrNull(index + 1)?.id,
                wasSelected = roster.selected?.id == id,
                selectedAfterwards = roster.without(id).selected?.id,
            )
        }
    }
}
