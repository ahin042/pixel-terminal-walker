package io.github.ahin042.pixelwalker.draw

import com.intellij.execution.ui.ConsoleViewContentType
import com.intellij.openapi.editor.colors.ColorKey
import com.intellij.openapi.editor.colors.EditorColorsManager
import java.awt.Color

/** The terminal's background in the current color scheme, so that the board shows how the character will look. */
internal object TerminalBackground {

    fun color(): Color {
        val scheme = EditorColorsManager.getInstance().globalScheme
        return scheme.getColor(TERMINAL_BACKGROUND)
            ?: scheme.getColor(ConsoleViewContentType.CONSOLE_BACKGROUND_KEY)
            ?: scheme.defaultBackground
    }

    /** Defined by the Terminal plugin, which may be missing or disabled; hence only the name. */
    private val TERMINAL_BACKGROUND = ColorKey.createColorKey("BLOCK_TERMINAL_DEFAULT_BACKGROUND")
}
