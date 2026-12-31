package io.github.ahin042.pixelwalker.model

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.github.ahin042.pixelwalker.PixelWalkerBundle

class DefaultCharactersTest : BasePlatformTestCase() {

    fun `test three pictures of 16 by 16 cells`() {
        val defaults = DefaultCharacters.create()

        assertEquals(listOf("character.sprout.name", "character.cat.name", "character.mug.name").map { PixelWalkerBundle.message(it) }, defaults.map { it.name })
        for (character in defaults) {
            assertEquals(16, character.grid.width)
            assertEquals(16, character.grid.height)
        }
    }

    fun `test feet stand on the last row`() {
        for (character in DefaultCharacters.create()) {
            assertTrue(character.name, (0 until 16).any { character.grid[it, 15] != PixelGrid.TRANSPARENT })
        }
    }

    fun `test colors are where they belong`() {
        val (sprout, cat, mug) = DefaultCharacters.create()

        assertEquals(0xFF3FA45B.toInt(), sprout.grid[2, 1])
        assertEquals(0xFF9BD45A.toInt(), sprout.grid[12, 1])
        assertEquals(0xFF1E1F22.toInt(), cat.grid[11, 6])
        assertEquals(0xFF5C3A21.toInt(), mug.grid[3, 6])
        assertEquals(PixelGrid.TRANSPARENT, mug.grid[0, 0])
    }

    fun `test every call hands out new characters`() {
        val ids = (DefaultCharacters.create() + DefaultCharacters.create()).map { it.id }

        assertEquals(6, ids.toSet().size)
    }
}
