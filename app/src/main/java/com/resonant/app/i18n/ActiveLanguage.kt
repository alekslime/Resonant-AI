package com.resonant.app.i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ActiveLanguage {
    var current: UiLanguage by mutableStateOf(UiLanguage.DEFAULT)
}

fun tr(str: Str, vararg args: Any): String = str.format(ActiveLanguage.current, *args)
