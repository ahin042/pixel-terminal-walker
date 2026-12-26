package io.github.ahin042.pixelwalker.draw

import io.github.ahin042.pixelwalker.PixelWalkerBundle

/** One of the fixed colors that are always in the palette. [color] is `0xFFRRGGBB`. */
internal enum class BasicColor(rgb: Int, private val textKey: String) {
    BLACK(0x1E1F22, "color.black"),
    DARK_GRAY(0x5A5D63, "color.dark.gray"),
    LIGHT_GRAY(0xB4B8BF, "color.light.gray"),
    WHITE(0xFFFFFF, "color.white"),
    APRICOT(0xF7C9A3, "color.apricot"),
    BROWN(0x9C6644, "color.brown"),
    DARK_BROWN(0x5C3A21, "color.dark.brown"),
    RED(0xE5484D, "color.red"),
    ORANGE(0xF28C38, "color.orange"),
    YELLOW(0xF7CE46, "color.yellow"),
    PINK(0xF58FB0, "color.pink"),
    LIGHT_GREEN(0x9BD45A, "color.light.green"),
    GREEN(0x3FA45B, "color.green"),
    SKY_BLUE(0x63C5F0, "color.sky.blue"),
    BLUE(0x3B6FE0, "color.blue"),
    PURPLE(0x9061D6, "color.purple");

    val color: Int = rgb or OPAQUE

    val displayName: String
        get() = PixelWalkerBundle.message(textKey)

    companion object {
        fun find(color: Int): BasicColor? = entries.firstOrNull { it.color == color }
    }
}

private const val OPAQUE = 0xFF shl 24
