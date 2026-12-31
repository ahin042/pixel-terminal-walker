package io.github.ahin042.pixelwalker.model

import com.intellij.openapi.util.JDOMUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.xmlb.XmlSerializer
import io.github.ahin042.pixelwalker.PixelWalkerBundle

/** Goes through real XML in both directions, exactly like the settings file. */
class CharacterCodecTest : BasePlatformTestCase() {
    private val red = 0xFFE5484D.toInt()
    private val blue = 0xFF3B6FE0.toInt()

    private fun write(roster: CharacterRoster): String =
        JDOMUtil.write(XmlSerializer.serialize(CharacterCodec.encode(roster)))

    private fun read(xml: String): CharacterRoster =
        CharacterCodec.decode(XmlSerializer.deserialize(JDOMUtil.load(xml), SavedRoster::class.java))

    fun `test everything survives saving and loading`() {
        val defaults = DefaultCharacters.create()
        val roster = CharacterRoster.of(defaults, defaults[1].id)

        assertEquals(roster, read(write(roster)))
        assertEquals(PixelWalkerBundle.message("character.cat.name"), read(write(roster)).selected?.name)
    }

    fun `test other sizes keep their shape`() {
        val large = PixelGrid.create(24, 24) { x, y -> if (x == 23 && y == 23) red else PixelGrid.TRANSPARENT }
        val wide = PixelGrid.create(5, 2) { x, _ -> if (x % 2 == 0) blue else PixelGrid.TRANSPARENT }
        val roster = CharacterRoster.of(listOf(PixelCharacter("a", "A", large), PixelCharacter("b", "B", wide)), "b")

        assertEquals(roster, read(write(roster)))
    }

    fun `test blank picture and special characters in the name`() {
        val roster = CharacterRoster.of(listOf(PixelCharacter("a", "<\"캐릭터\" & 1>", PixelGrid.blank())), "a")

        assertEquals(roster, read(write(roster)))
    }

    fun `test empty roster`() {
        assertEquals(CharacterRoster.EMPTY, read(write(CharacterRoster.EMPTY)))
    }

    fun `test damaged cells become transparent without moving the others`() {
        val roster = read("""<characters><characters>
            <character id="a" name="A" width="3" height="3"><pixels>E5484D,oops,3B6FE0;,,,,,E5484D</pixels></character>
        </characters></characters>""")
        val grid = roster.characters.single().grid

        assertEquals(red, grid[0, 0])
        assertEquals(PixelGrid.TRANSPARENT, grid[1, 0])
        assertEquals(blue, grid[2, 0])
        for (y in 1..2) for (x in 0..2) assertEquals(PixelGrid.TRANSPARENT, grid[x, y])
    }

    fun `test damaged size is taken from the pixels`() {
        for (size in listOf("""width="abc" height="-4"""", """width="99999" height=""""", "")) {
            val grid = read("""<characters><characters>
                <character id="a" name="A" $size><pixels>E5484D,;,E5484D;,</pixels></character>
            </characters></characters>""").characters.single().grid

            assertEquals(2, grid.width)
            assertEquals(3, grid.height)
            assertEquals(red, grid[1, 1])
        }
    }

    fun `test one unusable character does not take the others with it`() {
        val roster = read("""<characters selected="gone"><characters>
            <character id="gone" name="No size, no pixels"/>
            <character id="a" name="A" width="1" height="1"><pixels>E5484D</pixels></character>
            <character id="a" name="Same ID" width="1" height="1"><pixels>3B6FE0</pixels></character>
            <character width="1" height="1"/>
        </characters></characters>""")

        assertEquals(listOf("A", "Same ID", PixelWalkerBundle.message("character.fallback.name")), roster.characters.map { it.name })
        assertEquals(3, roster.characters.map { it.id }.toSet().size)
        assertEquals("A", roster.selected?.name)
    }

    fun `test unrelated content is ignored`() {
        assertEquals(CharacterRoster.EMPTY, read("""<characters future="1"><something/><characters><other/></characters></characters>"""))
    }
}
