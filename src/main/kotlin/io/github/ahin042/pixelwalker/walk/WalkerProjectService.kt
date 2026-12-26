package io.github.ahin042.pixelwalker.walk

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.openapi.wm.ex.ToolWindowManagerListener
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.CharacterStoreListener
import javax.swing.JComponent

/**
 * Lets the selected character walk on this project's Terminal tool window. Disposed with the project or
 * the plugin, which also stops the timer and removes the character from the window.
 */
@Service(Service.Level.PROJECT)
internal class WalkerProjectService(private val project: Project) : Disposable {

    private var overlay: WalkerOverlay? = null

    /** Safe to call from any thread, and more than once. */
    fun start() = onEdt {
        if (overlay != null) return@onEdt
        val created = WalkerOverlay(::terminalComponent)
        overlay = created
        Disposer.register(this, created)

        ApplicationManager.getApplication().messageBus.connect(this).apply {
            subscribe(CharacterStoreListener.TOPIC, CharacterStoreListener { onEdt(::refresh) })
            subscribe(WalkSettingsListener.TOPIC, WalkSettingsListener { onEdt(::refresh) })
        }
        project.messageBus.connect(this).subscribe(ToolWindowManagerListener.TOPIC, object : ToolWindowManagerListener {
            override fun stateChanged(toolWindowManager: ToolWindowManager) = onEdt { overlay?.sync() }
        })
        refresh()
    }

    private fun refresh() {
        overlay?.picture = CharacterStore.getInstance().roster.selected?.grid
            ?.takeIf { WalkSettings.getInstance().enabled && !it.isBlank }
        overlay?.sync()
    }

    private fun terminalComponent(): JComponent? {
        if (project.isDisposed) return null
        val terminal = ToolWindowManager.getInstance(project).getToolWindow(TERMINAL_TOOL_WINDOW_ID) ?: return null
        return if (terminal.isVisible) terminal.component else null
    }

    private fun onEdt(action: () -> Unit) {
        val application = ApplicationManager.getApplication()
        if (application.isDispatchThread) action() else application.invokeLater(action, project.disposed)
    }

    override fun dispose() {
        overlay = null
    }

    companion object {
        private const val TERMINAL_TOOL_WINDOW_ID = "Terminal"

        fun getInstance(project: Project): WalkerProjectService = project.service()
    }
}
