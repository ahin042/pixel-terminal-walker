package io.github.ahin042.pixelwalker.panel

import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.ToolWindowEP
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.toolWindow.ToolWindowHeadlessManagerImpl
import com.intellij.util.ui.UIUtil
import io.github.ahin042.pixelwalker.walk.WalkSettings
import java.util.Locale
import java.util.ResourceBundle
import javax.swing.JScrollPane

class CharacterToolWindowTest : BasePlatformTestCase() {

    private val extension: ToolWindowEP
        get() = ToolWindowEP.EP_NAME.extensionList.single { it.id == "Pixel Walker" }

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
        val bundle = ResourceBundle.getBundle(extension.pluginDescriptor.resourceBundleBaseName!!, Locale.ROOT)
        assertEquals("내 캐릭터", bundle.getString("toolwindow.stripe." + extension.id.replace(' ', '_')))
    }

    fun `test opening the tool window shows the scrolling panel`() {
        val toolWindow = ToolWindowHeadlessManagerImpl.MockToolWindow(project)
        extension.getToolWindowFactory(extension.pluginDescriptor).createToolWindowContent(project, toolWindow)

        val panel = toolWindow.contentManager.contents.single().component
        assertInstanceOf(panel, CharacterPanel::class.java)
        Disposer.register(testRootDisposable, panel as CharacterPanel)
        assertNotNull(UIUtil.findComponentOfType(panel, JScrollPane::class.java))
    }

    fun `test switch follows the setting in both directions`() {
        val settings = WalkSettings.getInstance()
        settings.enabled = true
        val panel = CharacterPanel()
        Disposer.register(testRootDisposable, panel)
        val walkSwitch = UIUtil.findComponentOfType(panel, WalkSwitch::class.java)!!
        try {
            assertTrue(walkSwitch.isSelected)

            walkSwitch.doClick()
            assertFalse(settings.enabled)

            settings.enabled = true
            assertTrue(walkSwitch.isSelected)
        }
        finally {
            settings.enabled = true
        }
    }
}
