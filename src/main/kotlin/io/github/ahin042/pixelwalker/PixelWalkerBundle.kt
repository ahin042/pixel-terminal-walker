package io.github.ahin042.pixelwalker

import com.intellij.DynamicBundle
import org.jetbrains.annotations.Nls
import org.jetbrains.annotations.PropertyKey

/** Every text the user can see comes from `messages/PixelWalkerBundle.properties`. */
internal object PixelWalkerBundle {
    private const val BUNDLE = "messages.PixelWalkerBundle"
    private val bundle = DynamicBundle(PixelWalkerBundle::class.java, BUNDLE)

    fun message(@PropertyKey(resourceBundle = BUNDLE) key: String, vararg params: Any): @Nls String =
        bundle.getMessage(key, *params)
}
