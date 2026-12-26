package io.github.ahin042.pixelwalker.draw

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.util.messages.Topic
import io.github.ahin042.pixelwalker.model.AutoSaver

internal fun interface RecentColorsListener {
    fun recentColorsChanged(colors: List<Int>)

    companion object {
        @Topic.AppLevel
        val TOPIC: Topic<RecentColorsListener> = Topic(RecentColorsListener::class.java, Topic.BroadcastDirection.NONE)
    }
}

/** The last [COUNT] colors that were painted with or picked by hand, newest first. Shared by all projects. */
@Service(Service.Level.APP)
@State(name = "PixelWalkerColors", storages = [Storage("pixelWalker.xml")])
internal class RecentColors : PersistentStateComponent<RecentColors.Saved> {

    class Saved {
        /** `RRGGBB` separated by commas. */
        var recent: String = ""
    }

    @Volatile
    var colors: List<Int> = INITIAL
        private set

    fun add(color: Int) {
        val changed = (listOf(color or OPAQUE) + colors).distinct().take(COUNT)
        if (changed == colors) return
        colors = changed
        ApplicationManager.getApplication().messageBus.syncPublisher(RecentColorsListener.TOPIC).recentColorsChanged(changed)
        AutoSaver.getInstance().saveSoon()
    }

    override fun getState(): Saved = Saved().also { saved ->
        saved.recent = colors.joinToString(",") { "%06X".format(it and RGB_MASK) }
    }

    /** Damaged entries are skipped and replaced by the initial colors, so there are always [COUNT]. */
    override fun loadState(state: Saved) {
        val readable = state.recent.split(',').map { it.trim() }.filter(COLOR::matches).map { it.toInt(16) or OPAQUE }
        colors = (readable + INITIAL).distinct().take(COUNT)
    }

    companion object {
        const val COUNT = 3

        private const val OPAQUE = 0xFF shl 24
        private const val RGB_MASK = 0xFFFFFF
        private val COLOR = Regex("[0-9A-Fa-f]{6}")
        private val INITIAL = listOf(BasicColor.YELLOW, BasicColor.ORANGE, BasicColor.GREEN).map { it.color }

        fun getInstance(): RecentColors = service()
    }
}
