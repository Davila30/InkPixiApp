package com.example.inkpiki.core.localization

import com.example.inkpiki.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiTextTest {

    @Test
    fun localizedErrorPreservesResourceAndFormatArguments() {
        val error = LocalizedException(R.string.error_server, 503)
        val message = error.toUiText(R.string.error_unexpected)

        assertEquals(R.string.error_server, message.resourceId)
        assertEquals(listOf(503), message.args.toList())
        assertNull(message.detail)
    }

    @Test
    fun unknownErrorUsesLocalizedFallback() {
        val message = IllegalStateException("Internal exception")
            .toUiText(R.string.error_unexpected)

        assertEquals(R.string.error_unexpected, message.resourceId)
        assertNull(message.detail)
    }

    @Test
    fun apiDetailIsNotModified() {
        val error = LocalizedException(R.string.error_register, detail = "Detalle de API")
        assertEquals("Detalle de API", error.toUiText(R.string.error_unexpected).detail)
    }
}
