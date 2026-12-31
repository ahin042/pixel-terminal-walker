package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.ToolWindowEP
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.toolWindow.ToolWindowHeadlessManagerImpl
import com.intellij.util.ui.UIUtil
import io.github.ahin042.pixelwalker.PixelWalkerBundle
import io.github.ahin042.pixelwalker.model.CharacterRoster
import io.github.ahin042.pixelwalker.model.CharacterStore
import io.github.ahin042.pixelwalker.model.DefaultCharacters
import io.github.ahin042.pixelwalker.model.PixelCharacter
import io.github.ahin042.pixelwalker.model.PixelGrid
import io.github.ahin042.pixelwalker.walk.WalkSettings
import java.util.Locale
import java.util.ResourceBundle
import javax.swing.JLabel
import javax.swing.JScrollPane

class CharacterToolWindowTest : BasePlatformTestCase() {

    private val extension: ToolWindowEP
        get() = ToolWindowEP.EP_NAME.extensionList.single { it.id == "Pixel Walker" }

    override fun tearDown() {
        try {
            WalkSettings.getInstance().enabled = true
            CharacterStore.getInstance().update { CharacterRoster.EMPTY }
        }
        catch (e: Throwable) {
            addSuppressedException(e)
        }
        finally {
            super.tearDown()
        }
    }

    fun `test icon is in the upper group of the left sidebar`() {
        assertEquals("left", extension.anchor)
        assertFalse(extension.secondary)
    }

    fun `test every icon variant is bundled`() {
        for (suffix in listOf("", "_dark", "@20x20", "@20x20_dark")) {
            val path = extension.icon.removeSuffix(".svg") + suffix + ".svg"
            assertNotNull(path, javaClass.getResource(path))
        }
    }

    fun `test title comes from the message bundle`() {
        val bundle = ResourceBundle.getBundle(
            extension.pluginDescriptor.resourceBundleBaseName!!, Locale.ROOT,
            // Java would otherwise prefer a translation for the language of the computer.
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES),
        )
        val title = bundle.getString("toolwindow.stripe." + extension.id.replace(' ', '_'))
        assertEquals(PixelWalkerBundle.message("toolwindow.stripe.Pixel_Walker"), title)
    }

    fun `test opening the tool window shows the scrolling panel`() {
        val toolWindow = ToolWindowHeadlessManagerImpl.MockToolWindow(project)
        extension.getToolWindowFactory(extension.pluginDescriptor).createToolWindowContent(project, toolWindow)

        val panel = toolWindow.contentManager.contents.single().component
        assertInstanceOf(panel, CharacterPanel::class.java)
        Disposer.register(testRootDisposable, panel as CharacterPanel)
        assertNotNull(UIUtil.findComponentOfType(panel, JScrollPane::class.java))
    }

    fun `test the menu action adds the default characters again`() {
        showCharacter(drawn)
        val action = ReloadDefaultsAction()
        assertEquals(PixelWalkerBundle.message("characters.reload.defaults"), action.templateText)

        myFixture.testAction(action)
        val roster = CharacterStore.getInstance().roster
        assertEquals(listOf("a") + DefaultCharacters.create().map { it.name }, roster.characters.map { it.name })
        assertEquals("a", roster.selected?.id)
    }

    private fun createPanel() = CharacterPanel(project).also { Disposer.register(testRootDisposable, it) }

    private fun switchOf(panel: CharacterPanel) = UIUtil.findComponentOfType(panel, WalkSwitch::class.java)!!

    private fun showCharacter(grid: PixelGrid) =
        CharacterStore.getInstance().update { CharacterRoster.of(listOf(PixelCharacter("a", "a", grid)), null) }

    private val drawn = PixelGrid.blank().with(0, 0, 0xFFE5484D.toInt())

    fun `test switch follows the setting in both directions`() {
        val settings = WalkSettings.getInstance()
        showCharacter(drawn)
        val walkSwitch = switchOf(createPanel())
        assertTrue(walkSwitch.isSelected)

        walkSwitch.doClick()
        assertFalse(settings.enabled)
        assertFalse(walkSwitch.isSelected)

        settings.enabled = true
        assertTrue(walkSwitch.isSelected)
    }

    fun `test a blank character shows the switch as off without changing the setting`() {
        val settings = WalkSettings.getInstance()
        showCharacter(PixelGrid.blank())
        val panel = createPanel()
        val walkSwitch = switchOf(panel)
        assertFalse(walkSwitch.isSelected)
        assertNotNull(UIUtil.findComponentsOfType(panel, JLabel::class.java).find { it.text == PixelWalkerBundle.message("status.blank") })

        walkSwitch.doClick()
        assertFalse(walkSwitch.isSelected)
        assertTrue(settings.enabled)

        showCharacter(drawn)
        assertTrue(walkSwitch.isSelected)
        assertNotNull(UIUtil.findComponentsOfType(panel, JLabel::class.java).find { it.text == PixelWalkerBundle.message("status.saved") })
    }

    fun `test a switch that was off stays off after drawing on a blank character`() {
        WalkSettings.getInstance().enabled = false
        showCharacter(PixelGrid.blank())
        val walkSwitch = switchOf(createPanel())
        showCharacter(drawn)

        assertFalse(walkSwitch.isSelected)
    }
}
