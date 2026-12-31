package io.github.ahin042.pixelwalker.model

import com.intellij.openapi.components.impl.stores.stateStore
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.util.JDOMUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.xmlb.XmlSerializer
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import org.jdom.Element
import java.nio.file.Files
import java.nio.file.Path

class CharacterStoreTest : BasePlatformTestCase() {
    private val setup get() = DefaultCharactersGiven.getInstance()

    override fun setUp() {
        super.setUp()
        setup.given = false
    }

    override fun tearDown() {
        try {
            setup.given = false
            CharacterStore.getInstance().update { CharacterRoster.EMPTY }
        }
        catch (e: Throwable) {
            addSuppressedException(e)
        }
        finally {
            super.tearDown()
        }
    }

    /** What the IDE does on the next start: a new store that gets the saved state, or none. */
    private fun restart(previous: CharacterStore?): CharacterStore {
        val saved = previous?.state?.takeIf { it.characters.isNotEmpty() }
        return CharacterStore().apply { if (saved == null) noStateLoaded() else loadState(saved) }
    }

    private val sprout = PixelWalkerBundle.message("character.sprout.name")
    private val cat = PixelWalkerBundle.message("character.cat.name")
    private val mug = PixelWalkerBundle.message("character.mug.name")

    fun `test first start gives three characters with the sprout selected`() {
        val store = restart(null)

        assertEquals(listOf(sprout, cat, mug), store.roster.characters.map { it.name })
        assertEquals(sprout, store.roster.selected?.name)
        assertTrue(setup.given)
    }

    fun `test second start keeps the same characters and adds none`() {
        val first = restart(null)

        assertEquals(first.roster, restart(first).roster)
    }

    fun `test deleted characters do not come back`() {
        val first = restart(null)
        first.update { CharacterRoster.EMPTY }

        assertEquals(CharacterRoster.EMPTY, restart(first).roster)
    }

    fun `test some deleted characters do not come back either`() {
        val first = restart(null)
        first.update { CharacterRoster.of(it.characters.drop(2), null) }

        assertEquals(listOf(mug), restart(first).roster.characters.map { it.name })
    }

    fun `test characters without the given mark are not joined by defaults`() {
        val first = restart(null)
        first.update { CharacterRoster.of(it.characters.take(1), null) }
        setup.given = false

        assertEquals(listOf(sprout), restart(first).roster.characters.map { it.name })
        assertTrue(setup.given)
    }

    fun `test a new character that was never painted is not saved`() {
        val first = restart(null)
        val before = first.roster.select(first.roster.characters[1].id)
        first.update { before }
        first.update { it.withNewDraft() }

        assertEquals(before, restart(first).roster)
    }

    fun `test listeners hear about real changes only`() {
        val heard = ArrayList<CharacterRoster>()
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
            .subscribe(CharacterStoreListener.TOPIC, CharacterStoreListener { heard += it })
        val store = restart(null)
        val changed = CharacterRoster.of(store.roster.characters, store.roster.characters.last().id)

        store.update { it }
        store.update { changed }
        store.update { changed }

        assertEquals(listOf(changed), heard)
    }

    fun `test characters are read back from the file on disk`() {
        val store = CharacterStore.getInstance()
        val defaults = CharacterRoster.of(DefaultCharacters.create(), null)
        store.update { defaults }
        setup.given = true
        saveToDisk()

        assertEquals(defaults, startFromDisk().roster)
    }

    fun `test deleting everything is remembered on disk`() {
        val store = CharacterStore.getInstance()
        store.update { CharacterRoster.of(DefaultCharacters.create(), null) }
        setup.given = true
        saveToDisk()
        store.update { CharacterRoster.EMPTY }
        saveToDisk()

        assertEquals(CharacterRoster.EMPTY, startFromDisk().roster)
    }

    private fun saveToDisk() {
        val stateStore = ApplicationManager.getApplication().stateStore
        stateStore.saveComponent(CharacterStore.getInstance())
        stateStore.saveComponent(setup)
    }

    /** Forgets everything in memory and starts from the two settings files alone. */
    private fun startFromDisk(): CharacterStore {
        setup.given = false
        savedComponent("pixelWalkerSetup.xml")?.let {
            setup.loadState(XmlSerializer.deserialize(it, DefaultCharactersGiven.Saved::class.java))
        }
        val characters = savedComponent("pixelWalker.xml")
        return CharacterStore().apply {
            if (characters == null) noStateLoaded()
            else loadState(XmlSerializer.deserialize(characters, SavedRoster::class.java))
        }
    }

    private fun savedComponent(fileName: String): Element? {
        val file = Path.of(PathManager.getOptionsPath(), fileName)
        return if (Files.exists(file)) JDOMUtil.load(file).getChild("component") else null
    }
}
