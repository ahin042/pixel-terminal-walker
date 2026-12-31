package io.github.ahin042.pixelwalker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.MessageFormat
import java.util.Properties

class PixelWalkerBundleTest {
    private val english = load("PixelWalkerBundle.properties")
    private val korean = load("PixelWalkerBundle_ko.properties")

    private fun load(file: String): Map<String, String> {
        val texts = Properties()
        javaClass.getResourceAsStream("/messages/$file")!!.reader().use(texts::load)
        return texts.entries.associate { (key, text) -> "$key" to "$text" }
    }

    @Test
    fun `both languages have the same keys`() {
        assertEquals(english.keys.toSortedSet(), korean.keys.toSortedSet())
    }

    @Test
    fun `the texts for every other language are in English`() {
        val notEnglish = english.filterValues { text -> text.any { it.code > 127 } }

        assertEquals(emptyMap<String, String>(), notEnglish)
    }

    @Test
    fun `only the Korean particles are empty in English`() {
        assertEquals(emptySet<String>(), korean.filterValues(String::isBlank).keys)
        assertTrue(english.filterValues(String::isBlank).keys.all { it.startsWith("particle.") })
    }

    @Test
    fun `the deletion notice reads well in both languages`() {
        assertEquals("Deleted Cat", MessageFormat.format(english["characters.deleted"], "Cat", ""))
        val particle = korean["particle.after.vowel"]
        assertEquals("고양이를 삭제했어요", MessageFormat.format(korean["characters.deleted"], "고양이", particle))
    }
}
