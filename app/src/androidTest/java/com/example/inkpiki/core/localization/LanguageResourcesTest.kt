package com.example.inkpiki.core.localization

import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.inkpiki.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class LanguageResourcesTest {

    private fun resourcesFor(language: String): android.content.res.Resources {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val config = Configuration(context.resources.configuration)
        config.setLocale(Locale.forLanguageTag(language))
        return context.createConfigurationContext(config).resources
    }

    @Test
    fun spanishAndEnglishHaveTheirOwnResources() {
        val es = resourcesFor("es")
        val en = resourcesFor("en")
        assertEquals("Mi perfil", es.getString(R.string.profile_title))
        assertEquals("My profile", en.getString(R.string.profile_title))
        assertEquals("Inicio", es.getString(R.string.nav_home))
        assertEquals("Home", en.getString(R.string.nav_home))
        assertEquals("Contraseña", es.getString(R.string.auth_password))
        assertEquals("Password", en.getString(R.string.auth_password))
        assertEquals("Error del servidor (503)", es.getString(R.string.error_server, 503))
        assertEquals("Server error (503)", en.getString(R.string.error_server, 503))
    }

    @Test
    fun profileArtworkCountUsesCorrectPlural() {
        val es = resourcesFor("es")
        val en = resourcesFor("en")
        assertEquals("1 obra publicada", es.getQuantityString(R.plurals.profile_artwork_count, 1, 1))
        assertEquals("2 obras publicadas", es.getQuantityString(R.plurals.profile_artwork_count, 2, 2))
        assertEquals("1 published artwork", en.getQuantityString(R.plurals.profile_artwork_count, 1, 1))
        assertEquals("2 published artworks", en.getQuantityString(R.plurals.profile_artwork_count, 2, 2))
    }
}
