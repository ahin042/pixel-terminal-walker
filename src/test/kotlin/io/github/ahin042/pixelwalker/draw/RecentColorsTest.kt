package io.github.ahin042.pixelwalker.draw

import com.intellij.openapi.application.ApplicationManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.github.ahin042.pixelwalker.PixelWalkerBundle

class RecentColorsTest : BasePlatformTestCase() {
    private val yellow = BasicColor.YELLOW.color
    private val orange = BasicColor.ORANGE.color
    private val green = BasicColor.GREEN.color
    private val mint = 0xFF7ED6C1.toInt()
    private val recent = RecentColors()

    private fun load(text: String) = RecentColors().apply { loadState(RecentColors.Saved().also { it.recent = text }) }.colors

    fun `test the palette has the 16 colors of the design`() {
        val expected = listOf(
            0x1E1F22, 0x5A5D63, 0xB4B8BF, 0xFFFFFF, 0xF7C9A3, 0x9C6644, 0x5C3A21, 0xE5484D,
            0xF28C38, 0xF7CE46, 0xF58FB0, 0x9BD45A, 0x3FA45B, 0x63C5F0, 0x3B6FE0, 0x9061D6,
        )
        assertEquals(expected, BasicColor.entries.map { it.color and 0xFFFFFF })
        assertEquals(PixelWalkerBundle.message("color.black"), BasicColor.BLACK.displayName)
        assertEquals(PixelWalkerBundle.message("color.purple"), BasicColor.PURPLE.displayName)
    }

    fun `test the newest color comes first and the oldest is dropped`() {
        assertEquals(listOf(yellow, orange, green), recent.colors)

        recent.add(mint)
        assertEquals(listOf(mint, yellow, orange), recent.colors)
    }

    fun `test a color used again moves to the front and is not doubled`() {
        recent.add(green)

        assertEquals(listOf(green, yellow, orange), recent.colors)
    }

    fun `test listeners hear about real changes only`() {
        var heard = 0
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
            .subscribe(RecentColorsListener.TOPIC, RecentColorsListener { heard++ })
        recent.add(yellow)
        recent.add(mint)
        recent.add(mint)

        assertEquals(1, heard)
    }

    fun `test saved colors are read back`() {
        recent.add(mint)

        assertEquals("7ED6C1,F7CE46,F28C38", recent.state.recent)
        assertEquals(recent.colors, load(recent.state.recent))
    }

    fun `test damaged colors are replaced and there are always three`() {
        assertEquals(listOf(mint, yellow, orange), load("7ED6C1,oops,12345"))
        assertEquals(listOf(orange, yellow, green), load("F28C38,F28C38"))
        assertEquals(listOf(yellow, orange, green), load(""))
        assertEquals(3, load("000001,000002,000003,000004").size)
    }
}
