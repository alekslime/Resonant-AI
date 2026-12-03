package com.resonant.app.i18n

import java.util.Locale

enum class UiLanguage(val id: String, val label: String, val locale: Locale) {
    EN("en", "English", Locale.US),
    SQ("sq", "Shqip", Locale.forLanguageTag("sq-AL"));

    companion object {
        val DEFAULT = EN

        fun byId(id: String?): UiLanguage = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
