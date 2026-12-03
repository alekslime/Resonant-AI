package com.resonant.app.ui.quiz

import com.resonant.app.content.QuizProgressStore.Status
import com.resonant.app.i18n.Str
import com.resonant.app.i18n.tr

internal fun Status.label(): String = tr(
    when (this) {
        Status.NOT_STARTED -> Str.QUIZ_NOT_STARTED
        Status.IN_PROGRESS -> Str.QUIZ_READY
        Status.COMPLETED -> Str.QUIZ_COMPLETED
    }
)

internal fun Status.buttonText(): String = tr(
    when (this) {
        Status.NOT_STARTED -> Str.QUIZ_BTN_START
        Status.IN_PROGRESS -> Str.QUIZ_BTN_CONTINUE
        Status.COMPLETED -> Str.QUIZ_BTN_REVIEW
    }
)
