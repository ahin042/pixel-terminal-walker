package io.github.ahin042.pixelwalker.model

import com.intellij.openapi.diagnostic.logger
import com.intellij.util.xmlb.annotations.Attribute
import com.intellij.util.xmlb.annotations.Tag
import com.intellij.util.xmlb.annotations.XCollection
import io.github.ahin042.pixelwalker.PixelWalkerBundle

/** What ends up in the settings file. Everything is text, so that one damaged number cannot break the rest. */
@Tag("characters")
internal class SavedRoster {
    @Attribute("selected")
    var selectedId: String? = null

    /** The platform puts null into the list for an element it does not know. */
    @XCollection(style = XCollection.Style.v2)
    var characters: MutableList<SavedCharacter?> = ArrayList()
}

@Tag("character")
internal class SavedCharacter {
    @Attribute
    var id: String? = null

    @Attribute
    var name: String? = null

    @Attribute
    var width: String? = null

    @Attribute
    var height: String? = null

    /** Rows separated by `;`, cells by `,`. A cell is `RRGGBB`, or empty if it is transparent. */
    @Tag
    var pixels: String? = null
}

/**
 * Converts between [CharacterRoster] and its saved form. Reading never throws: whatever is still
 * readable is kept, a damaged cell becomes transparent and only a character without any usable size
 * is dropped.
 */
internal object CharacterCodec {
    private val LOG = logger<CharacterCodec>()

    private const val ROW_SEPARATOR = ';'
    private const val CELL_SEPARATOR = ','
    private const val RGB_MASK = 0xFFFFFF
    private const val OPAQUE = 0xFF shl 24
    private val COLOR = Regex("[0-9A-Fa-f]{6}")

    fun encode(roster: CharacterRoster): SavedRoster = SavedRoster().apply {
        selectedId = roster.selected?.id
        roster.characters.mapTo(characters) { character ->
            SavedCharacter().apply {
                id = character.id
                name = character.name
                width = character.grid.width.toString()
                height = character.grid.height.toString()
                pixels = encodePixels(character.grid)
            }
        }
    }

    fun decode(saved: SavedRoster): CharacterRoster {
        val usedIds = HashSet<String>()
        val characters = saved.characters.filterNotNull().mapNotNull { decodeCharacter(it, usedIds) }
        return CharacterRoster.of(characters, saved.selectedId)
    }

    private fun decodeCharacter(saved: SavedCharacter, usedIds: MutableSet<String>): PixelCharacter? {
        val rows = saved.pixels.orEmpty().trim().let { if (it.isEmpty()) emptyList() else it.split(ROW_SEPARATOR) }
            .map { it.split(CELL_SEPARATOR) }
        // If the size itself is damaged, the pixels still tell how large the picture was.
        val width = size(saved.width) ?: size(rows.maxOfOrNull { it.size })
        val height = size(saved.height) ?: size(rows.size)
        if (width == null || height == null) {
            LOG.warn("Pixel Walker: skipping a saved character without a usable size")
            return null
        }

        val id = saved.id?.takeIf { it.isNotBlank() && it !in usedIds } ?: PixelCharacter.newId()
        usedIds += id
        val name = saved.name?.takeIf { it.isNotBlank() } ?: PixelWalkerBundle.message("character.fallback.name")
        return PixelCharacter(id, name, PixelGrid.create(width, height) { x, y -> color(rows.getOrNull(y)?.getOrNull(x)) })
    }

    private fun encodePixels(grid: PixelGrid): String =
        (0 until grid.height).joinToString(ROW_SEPARATOR.toString()) { y ->
            (0 until grid.width).joinToString(CELL_SEPARATOR.toString()) { x ->
                val color = grid[x, y]
                if (color == PixelGrid.TRANSPARENT) "" else "%06X".format(color and RGB_MASK)
            }
        }

    private fun color(text: String?): Int {
        val rgb = text?.trim()?.takeIf(COLOR::matches) ?: return PixelGrid.TRANSPARENT
        return rgb.toInt(16) or OPAQUE
    }

    private fun size(text: String?): Int? = size(text?.trim()?.toIntOrNull())

    private fun size(value: Int?): Int? = value?.takeIf { it in 1..PixelGrid.MAX_SIZE }
}
