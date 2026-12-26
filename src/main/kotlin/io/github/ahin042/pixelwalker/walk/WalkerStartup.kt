package io.github.ahin042.pixelwalker.walk

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

/** Starts the walk as soon as a project is open, without the drawing panel ever being opened. */
internal class WalkerStartup : ProjectActivity {
    override suspend fun execute(project: Project) {
        WalkerProjectService.getInstance(project).start()
    }
}
