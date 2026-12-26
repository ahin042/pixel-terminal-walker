package io.github.ahin042.pixelwalker.draw

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import io.github.ahin042.pixelwalker.model.PixelGrid

/**
 * Undo and redo steps, separately for each character, until the IDE is closed. Shared by all projects:
 * they draw on the same characters, so undoing in one window must not bring back what another replaced.
 */
@Service(Service.Level.APP)
internal class DrawingHistory {

    private class Steps {
        val undo = ArrayDeque<PixelGrid>()
        val redo = ArrayDeque<PixelGrid>()
    }

    private val stepsById = HashMap<String, Steps>()

    fun canUndo(characterId: String?): Boolean = stepsById[characterId]?.undo?.isNotEmpty() == true

    fun canRedo(characterId: String?): Boolean = stepsById[characterId]?.redo?.isNotEmpty() == true

    /** Remembers how the picture looked [before] a new change. */
    fun record(characterId: String, before: PixelGrid) {
        val steps = stepsById.getOrPut(characterId) { Steps() }
        steps.undo.addLast(before)
        if (steps.undo.size > MAX_STEPS) steps.undo.removeFirst()
        steps.redo.clear()
    }

    /** The picture to go back to, or null if there is none. */
    fun undo(characterId: String, current: PixelGrid): PixelGrid? {
        val steps = stepsById[characterId] ?: return null
        val previous = steps.undo.removeLastOrNull() ?: return null
        steps.redo.addLast(current)
        return previous
    }

    fun redo(characterId: String, current: PixelGrid): PixelGrid? {
        val steps = stepsById[characterId] ?: return null
        val next = steps.redo.removeLastOrNull() ?: return null
        steps.undo.addLast(current)
        return next
    }

    companion object {
        const val MAX_STEPS = 200

        fun getInstance(): DrawingHistory = service()
    }
}
