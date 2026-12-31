package io.github.ahin042.pixelwalker.walk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkerJumpTest {
    private val jump = WalkerJump()

    /** Advances until the character has landed and returns the highest point on the way. */
    private fun land(stepMs: Double = 16.0): Double {
        var highest = jump.height
        repeat(1000) {
            jump.advance(stepMs)
            highest = maxOf(highest, jump.height)
            if (jump.height == 0.0) return highest
        }
        throw AssertionError("still in the air")
    }

    /** Advances until the character starts to come down. */
    private fun rise() {
        var last: Double
        do {
            last = jump.height
            jump.advance(16.0)
        } while (jump.height > last)
    }

    @Test
    fun `stays on the ground without a jump`() {
        jump.advance(100.0)

        assertEquals(0.0, jump.height, 0.0)
    }

    @Test
    fun `goes up and lands again`() {
        jump.jump()

        assertEquals(85.0, land(), 5.0)
        jump.advance(100.0)
        assertEquals(0.0, jump.height, 0.0)
    }

    @Test
    fun `a second jump in the air goes higher but not out of its room`() {
        jump.jump()
        rise()
        jump.jump()

        val highest = land()
        assertEquals(170.0, highest, 10.0)
        assertTrue(highest < WalkerJump.MAX_HEIGHT)
    }

    @Test
    fun `a third jump has to wait for the ground`() {
        jump.jump()
        rise()
        jump.jump()
        rise()
        val height = jump.height
        jump.jump()
        jump.advance(16.0)
        assertTrue(jump.height < height)

        land()
        jump.jump()
        jump.advance(16.0)
        assertTrue(jump.height > 0.0)
    }

    @Test
    fun `a slow timer does not change the height`() {
        jump.jump()
        val smooth = land()
        jump.jump()

        assertEquals(smooth, land(50.0), 5.0)
    }

    @Test
    fun `a long pause does not make the character fly away`() {
        jump.jump()
        jump.advance(60_000.0)

        assertTrue(jump.height < WalkerJump.MAX_HEIGHT)
    }
}
