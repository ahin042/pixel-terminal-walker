package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.DefaultCharacters

/** Adds the three default characters once more. Existing characters stay as they are, even with equal names. */
internal class ReloadDefaultsAction : DumbAwareAction(PixelWalkerBundle.message("characters.reload.defaults")) {

    override fun actionPerformed(e: AnActionEvent) =
        CharacterStore.getInstance().update { it.withAdded(DefaultCharacters.create()) }
}
