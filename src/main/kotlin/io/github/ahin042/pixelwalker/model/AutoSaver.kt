package io.github.ahin042.pixelwalker.model

import com.intellij.ide.SaveAndSyncHandler
import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import javax.swing.Timer

/**
 * The IDE writes settings only now and then (when its window loses the focus, when it quits). This asks
 * for it shortly after the last change, so that a crash cannot take a finished drawing with it.
 */
@Service(Service.Level.APP)
internal class AutoSaver : Disposable {

    private val timer = Timer(DELAY_MS) { save() }.apply { isRepeats = false }

    /** Every further change within [DELAY_MS] postpones saving, so drawing is never interrupted by it. */
    fun saveSoon() = timer.restart()

    private fun save() =
        SaveAndSyncHandler.getInstance().scheduleSave(SaveAndSyncHandler.SaveTask(null, false))

    override fun dispose() = timer.stop()

    companion object {
        const val DELAY_MS = 1000

        fun getInstance(): AutoSaver = service()
    }
}
