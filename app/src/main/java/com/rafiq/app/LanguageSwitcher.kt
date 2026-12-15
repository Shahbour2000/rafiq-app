package com.rafiq.app

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.rafiq.app.core.domain.LanguageChoice

/** Runtime language switch through the official API (plan section 5, 0005 R11). */
object LanguageSwitcher {
    fun current(): LanguageChoice =
        LanguageChoice.fromTags(AppCompatDelegate.getApplicationLocales().toLanguageTags())

    fun apply(choice: LanguageChoice) {
        val locales = if (choice == LanguageChoice.SYSTEM) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(choice.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
