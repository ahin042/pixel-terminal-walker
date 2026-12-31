package io.github.ahin042.pixelwalker.walk

/** How high the character is above the ground. It can jump once more in mid-air, then it has to land first. */
internal class WalkerJump {
    var height: Double = 0.0
        private set

    /** Upwards, in pixels per frame. */
    private var velocity = 0.0
    private var takeOffHeight = 0.0
    private var jumps = 0

    fun jump() {
        if (jumps >= MAX_JUMPS) return
        jumps++
        takeOffHeight = height
        velocity = TAKE_OFF_VELOCITY
    }

    /**
     * Moves on by [elapsedMs]. It is split into frames, so that a jump is equally high no matter how often
     * this is called. A long pause counts as [WalkerMotion.MAX_STEP_MS] at most, as for walking.
     */
    fun advance(elapsedMs: Double) {
        var remainingMs = elapsedMs.coerceIn(0.0, WalkerMotion.MAX_STEP_MS)
        while (jumps > 0 && remainingMs > 0.0) {
            val stepMs = minOf(remainingMs, MS_PER_FRAME)
            advanceFrame(stepMs / MS_PER_FRAME)
            remainingMs -= stepMs
        }
    }

    private fun advanceFrame(frames: Double) {
        height += velocity * frames
        velocity -= GRAVITY * frames
        if (height - takeOffHeight > SLOW_DOWN_HEIGHT) velocity = minOf(velocity, SLOW_VELOCITY)
        if (height <= 0.0) {
            height = 0.0
            velocity = 0.0
            jumps = 0
        }
    }

    companion object {
        /** No double jump gets higher than this. */
        const val MAX_HEIGHT = 180

        private const val MAX_JUMPS = 2

        // Same jump as in Dino Walker, which has it from the game on Chromium's offline page.
        private const val MS_PER_FRAME = 1000.0 / 60
        private const val TAKE_OFF_VELOCITY = 10.0
        private const val GRAVITY = 0.6
        private const val SLOW_DOWN_HEIGHT = 63.0
        private const val SLOW_VELOCITY = 5.0
    }
}
