package io.github.ahin042.pixelwalker.model

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

/**
 * Remembers that the default characters were handed out once. Lives in a file of its own: if the user
 * deletes every character, or the character file gets damaged, the defaults must not come back.
 */
@Service(Service.Level.APP)
@State(name = "PixelWalkerSetup", storages = [Storage("pixelWalkerSetup.xml")])
internal class DefaultCharactersGiven : PersistentStateComponent<DefaultCharactersGiven.Saved> {

    class Saved {
        var given: Boolean = false
    }

    @Volatile
    var given: Boolean = false

    override fun getState(): Saved = Saved().also { it.given = given }

    override fun loadState(state: Saved) {
        given = state.given
    }

    companion object {
        fun getInstance(): DefaultCharactersGiven = service()
    }
}
