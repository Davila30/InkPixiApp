package com.example.inkpiki.core.localization

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

// El estado guarda el identificador, no una cadena traducida en el idioma anterior.
class UiText(
    @StringRes val resourceId: Int,
    vararg val args: Any,
    val detail: String? = null
) {
    @Composable
    fun asString(): String {
        val translated = stringResource(resourceId, *args)
        // Los mensajes de la API son datos externos; no se traducen ni se modifican.
        return if (detail.isNullOrBlank()) translated else "$translated\n$detail"
    }
}

class LocalizedException(
    @StringRes resourceId: Int,
    vararg args: Any,
    detail: String? = null
) : Exception() {
    val uiText = UiText(resourceId, *args, detail = detail)
}

fun Throwable?.toUiText(@StringRes fallback: Int): UiText =
    (this as? LocalizedException)?.uiText ?: UiText(fallback)
