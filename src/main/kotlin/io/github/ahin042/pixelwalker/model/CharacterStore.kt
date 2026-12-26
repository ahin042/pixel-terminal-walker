package io.github.ahin042.pixelwalker.model

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.util.messages.Topic

/** Told about every change of the characters, in all projects. Called on the thread that made the change. */
internal fun interface CharacterStoreListener {
    fun charactersChanged(roster: CharacterRoster)

    companion object {
        @Topic.AppLevel
        val TOPIC: Topic<CharacterStoreListener> = Topic(CharacterStoreListener::class.java, Topic.BroadcastDirection.NONE)
    }
}

/**
 * The characters of the whole IDE (not of a single project). The platform writes them to
 * `pixelWalker.xml` in the IDE's settings folder.
 */
@Service(Service.Level.APP)
@State(name = "PixelWalkerCharacters", storages = [Storage("pixelWalker.xml")])
internal class CharacterStore : PersistentStateComponent<SavedRoster> {

    @Volatile
    var roster: CharacterRoster = CharacterRoster.EMPTY
        private set

    /** Replaces the characters and tells everyone, unless [change] returns an equal roster. */
    fun update(change: (CharacterRoster) -> CharacterRoster) {
        val changed = synchronized(this) {
            val updated = change(roster)
            if (updated == roster) return
            roster = updated
            updated
        }
        ApplicationManager.getApplication().messageBus.syncPublisher(CharacterStoreListener.TOPIC).charactersChanged(changed)
        AutoSaver.getInstance().saveSoon()
    }

    override fun getState(): SavedRoster = CharacterCodec.encode(roster.withoutDraft())

    override fun loadState(state: SavedRoster) {
        roster = CharacterCodec.decode(state)
        DefaultCharactersGiven.getInstance().given = true
    }

    /** Nothing saved: either the very first start, or the user deleted every character. */
    override fun noStateLoaded() {
        val setup = DefaultCharactersGiven.getInstance()
        if (setup.given) return
        setup.given = true
        roster = CharacterRoster.of(DefaultCharacters.create(), selectedId = null)
    }

    companion object {
        fun getInstance(): CharacterStore = service()
    }
}
