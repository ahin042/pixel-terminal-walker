package io.github.ahin042.pixelwalker.walk

/** Walks back and forth between 0 and the end of the track and turns around at both ends. */
internal class WalkerMotion {
    var x: Double = 0.0
        private set

    var facingRight: Boolean = true
        private set

    /**
     * Moves on by [elapsedMs]. A long pause (busy IDE, sleeping computer) counts as [MAX_STEP_MS] at
     * most, so the character never jumps across the screen.
     *
     * @param trackLength how far the left edge of the character can go; 0 or less if there is no room
     */
    fun advance(elapsedMs: Double, trackLength: Double) {
        if (trackLength <= 0.0) {
            x = 0.0
            return
        }
        val step = SPEED_PX_PER_SEC * elapsedMs.coerceIn(0.0, MAX_STEP_MS) / 1000.0
        x += if (facingRight) step else -step
        if (x >= trackLength) {
            x = trackLength
            facingRight = false
        }
        else if (x <= 0.0) {
            x = 0.0
            facingRight = true
        }
    }

    companion object {
        /** Same speed as Dino Walker. */
        const val SPEED_PX_PER_SEC = 60.0
        const val MAX_STEP_MS = 250.0
    }
}
