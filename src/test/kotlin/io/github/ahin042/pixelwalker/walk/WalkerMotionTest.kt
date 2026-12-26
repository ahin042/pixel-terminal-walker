package io.github.ahin042.pixelwalker.walk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkerMotionTest {
    private val motion = WalkerMotion()

    @Test
    fun `starts at the left edge and walks to the right`() {
        assertTrue(motion.facingRight)

        motion.advance(100.0, 500.0)

        assertEquals(6.0, motion.x, 0.001)
    }

    @Test
    fun `turns around at both ends without leaving the track`() {
        var turns = 0
        var facingRight = true
        repeat(2_000) {
            motion.advance(16.0, 100.0)
            assertTrue(motion.x in 0.0..100.0)
            if (motion.facingRight != facingRight) {
                facingRight = motion.facingRight
                assertEquals(if (facingRight) 0.0 else 100.0, motion.x, 0.0)
                turns++
            }
        }
        // 32 seconds at 60 px/s over a track of 100 px.
        assertTrue("$turns turns", turns in 18..19)
    }

    @Test
    fun `a long pause does not make it jump`() {
        motion.advance(60_000.0, 5_000.0)

        assertEquals(15.0, motion.x, 0.001)
    }

    @Test
    fun `comes back when the terminal gets narrower`() {
        repeat(20) { motion.advance(250.0, 1_000.0) }
        assertEquals(300.0, motion.x, 0.001)

        motion.advance(16.0, 120.0)

        assertEquals(120.0, motion.x, 0.0)
        assertFalse(motion.facingRight)
    }

    @Test
    fun `stands still at the left if there is no room`() {
        motion.advance(250.0, 1_000.0)
        motion.advance(16.0, -10.0)

        assertEquals(0.0, motion.x, 0.0)
    }
}
