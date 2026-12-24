package com.example.inkpiki.profile

import com.example.inkpiki.artDetails.data.ArtworkDto
import com.example.inkpiki.artDetails.data.MeDto
import com.example.inkpiki.artDetails.data.PortfolioDto
import com.example.inkpiki.artDetails.data.toMyProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MyProfileTest {

    @Test
    fun onlyOwnArtworksAreShownAndServerOrderIsPreserved() {
        val result = me(
            artworks = listOf(artwork(14, 7), artwork(13, 9), artwork(12, 7), artwork(14, 7))
        ).toMyProfile(expectedUserId = 7)

        assertEquals(listOf("14", "12"), result.artworks.map { it.id })
        assertTrue(result.artworks.all { it.authorId == 7 })
        assertEquals("Mi portfolio", result.profile.portfolioTitle)
        assertEquals("Mi descripción", result.profile.bio)
    }

    @Test(expected = IllegalArgumentException::class)
    fun aProfileFromAnotherUserIsRejected() {
        me().toMyProfile(expectedUserId = 9)
    }

    @Test
    fun newAccountWithoutPortfolioOrWorksUsesRealUsername() {
        val result = me().copy(
            fullName = " ",
            location = "",
            avatarUrl = "",
            portfolio = null,
            artworks = null
        ).toMyProfile(expectedUserId = 7)

        assertEquals("artista", result.profile.fullName)
        assertEquals("artista", result.profile.username)
        assertNull(result.profile.location)
        assertNull(result.profile.avatarUrl)
        assertNull(result.profile.bio)
        assertNull(result.profile.portfolioTitle)
        assertTrue(result.artworks.isEmpty())
    }

    private fun me(artworks: List<ArtworkDto> = emptyList()) = MeDto(
        id = 7,
        email = null,
        username = "artista",
        fullName = "Artista",
        avatarUrl = null,
        location = null,
        portfolio = PortfolioDto(title = "Mi portfolio", description = "Mi descripción"),
        artworks = artworks
    )

    private fun artwork(id: Int, authorId: Int) = ArtworkDto(
        id = id,
        title = "Obra $id",
        description = null,
        imageUrl = null,
        price = null,
        authorId = authorId,
        author = "Artista",
        categories = emptyList(),
        likes = 0
    )
}
