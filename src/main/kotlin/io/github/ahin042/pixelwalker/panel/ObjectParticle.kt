package io.github.ahin042.pixelwalker.panel

import io.github.ahin042.pixelwalker.PixelWalkerBundle

/** The Korean object particle after a name: "을" after a final consonant, "를" after a vowel. Empty in other languages. */
internal object ObjectParticle {

    fun after(word: String): String = PixelWalkerBundle.message(
        when (endsWithConsonant(word)) {
            true -> "particle.after.consonant"
            false -> "particle.after.vowel"
            null -> "particle.unknown"
        },
    )

    /** Null if the pronunciation of the last character is unknown, as for Latin letters. */
    fun endsWithConsonant(word: String): Boolean? = when (val last = word.trimEnd().lastOrNull()) {
        null -> null
        // Precomposed syllables are ordered by their final consonant; every 28th one has none.
        in '가'..'힣' -> (last - '가') % 28 != 0
        // Digits are read as 영, 일, 이, 삼, 사, 오, 육, 칠, 팔, 구.
        in '0'..'9' -> last in "013678"
        else -> null
    }
}
