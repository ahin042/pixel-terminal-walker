package io.github.ahin042.pixelwalker

import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

internal object PixelWalkerIcons {
    val PEN = load("pen")
    val PEN_SELECTED = load("penSelected")
    val ERASER = load("eraser")
    val ERASER_SELECTED = load("eraserSelected")
    val EYEDROPPER = load("eyedropper")
    val EYEDROPPER_SELECTED = load("eyedropperSelected")
    val UNDO = load("undo")
    val REDO = load("redo")
    val CLEAR = load("clear")
    val ADD_COLOR = load("addColor")
    val ADD_CHARACTER = load("addCharacter")
    val DELETE_CHARACTER = load("deleteCharacter")

    private fun load(name: String): Icon = IconLoader.getIcon("/icons/$name.svg", PixelWalkerIcons::class.java)
}
