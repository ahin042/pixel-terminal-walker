package io.github.ahin042.pixelwalker.model

/**
 * An immutable picture made of [width] × [height] cells. A cell is either [TRANSPARENT] or an opaque
 * color as `0xFFRRGGBB`; there is no half transparency.
 *
 * The size is part of the picture and never assumed to be 16×16, so other sizes can be added later.
 */
internal class PixelGrid private constructor(val width: Int, val height: Int, private val cells: IntArray) {

    val isBlank: Boolean
        get() = cells.all { it == TRANSPARENT }

    operator fun contains(cell: Cell): Boolean = cell.x in 0 until width && cell.y in 0 until height

    operator fun get(x: Int, y: Int): Int {
        requireInside(x, y)
        return cells[y * width + x]
    }

    /** A copy with one cell changed, or this very grid if the cell already has that color. */
    fun with(x: Int, y: Int, color: Int): PixelGrid {
        val normalized = normalize(color)
        if (get(x, y) == normalized) return this
        return PixelGrid(width, height, cells.copyOf().also { it[y * width + x] = normalized })
    }

    private fun requireInside(x: Int, y: Int) {
        if (Cell(x, y) !in this) throw IndexOutOfBoundsException("($x, $y) is outside of $width×$height")
    }

    override fun equals(other: Any?): Boolean =
        this === other ||
            other is PixelGrid && width == other.width && height == other.height && cells.contentEquals(other.cells)

    override fun hashCode(): Int = 31 * (31 * width + height) + cells.contentHashCode()

    override fun toString(): String = "PixelGrid($width×$height)"

    data class Cell(val x: Int, val y: Int)

    companion object {
        const val TRANSPARENT = 0
        const val DEFAULT_SIZE = 16

        /** Upper limit for either side; anything larger in the settings file can only be damage. */
        const val MAX_SIZE = 64

        fun blank(width: Int = DEFAULT_SIZE, height: Int = DEFAULT_SIZE): PixelGrid =
            create(width, height) { _, _ -> TRANSPARENT }

        fun create(width: Int, height: Int, colorAt: (x: Int, y: Int) -> Int): PixelGrid {
            require(width in 1..MAX_SIZE && height in 1..MAX_SIZE) { "Unsupported size $width×$height" }
            return PixelGrid(width, height, IntArray(width * height) { normalize(colorAt(it % width, it / width)) })
        }

        private fun normalize(color: Int): Int =
            if (color ushr 24 == 0) TRANSPARENT else color or OPAQUE

        private const val OPAQUE = 0xFF shl 24
    }
}
