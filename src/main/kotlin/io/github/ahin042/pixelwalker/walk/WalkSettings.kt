package io.github.ahin042.pixelwalker.walk

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.util.messages.Topic
import io.github.ahin042.pixelwalker.model.AutoSaver

internal fun interface WalkSettingsListener {
    fun walkingChanged(enabled: Boolean)

    companion object {
        @Topic.AppLevel
        val TOPIC: Topic<WalkSettingsListener> = Topic(WalkSettingsListener::class.java, Topic.BroadcastDirection.NONE)
    }
}

/** The "walk on the terminal" switch, shared by all projects. On until the user turns it off. */
@Service(Service.Level.APP)
@State(name = "PixelWalkerWalking", storages = [Storage("pixelWalker.xml")])
internal class WalkSettings : PersistentStateComponent<WalkSettings.Saved> {

    class Saved {
        var enabled: Boolean = true
    }

    @Volatile
    private var saved = true

    var enabled: Boolean
        get() = saved
        set(value) {
            if (saved == value) return
            saved = value
            ApplicationManager.getApplication().messageBus.syncPublisher(WalkSettingsListener.TOPIC).walkingChanged(value)
            AutoSaver.getInstance().saveSoon()
        }

    override fun getState(): Saved = Saved().also { it.enabled = saved }

    override fun loadState(state: Saved) {
        saved = state.enabled
    }

    companion object {
        fun getInstance(): WalkSettings = service()
    }
}
