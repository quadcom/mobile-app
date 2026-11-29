package io.music_assistant.client.ui.compose.home

import io.music_assistant.client.data.model.client.items.Album
import io.music_assistant.client.data.model.client.items.AppMediaItem
import io.music_assistant.client.data.model.client.items.Track
import io.music_assistant.client.data.model.server.ProviderMapping
import io.music_assistant.client.data.repository.MediaItemChange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class HomeItemChangeTest {
    private val mapping = ProviderMapping(itemId = "2067", providerDomain = "library", providerInstance = "library")

    private fun album(favorite: Boolean?, id: String = "2067") = Album(
        itemId = id,
        provider = "library",
        name = "The Cozy Cabin",
        providerMappings = listOf(mapping.copy(itemId = id)),
        metadata = null,
        favorite = favorite,
        uri = "library://album/$id",
        images = emptyMap(),
        version = null,
        year = null,
        artists = emptyList(),
    )

    private fun track(favorite: Boolean?) = Track(
        itemId = "2067",
        provider = "library",
        name = "Cozy Cabin",
        providerMappings = listOf(mapping),
        metadata = null,
        favorite = favorite,
        uri = "library://track/2067",
        images = emptyMap(),
        duration = null,
        isPlayable = true,
        artists = emptyList(),
        album = null,
        discNumber = null,
        trackNumber = null,
        position = null,
        version = null,
    )

    @Test
    fun `an unliked album shown on Home loses its heart`() {
        val shown: AppMediaItem = album(favorite = true)
        val after = shown.after(MediaItemChange.FavoriteUpdated(album(favorite = null)))
        assertEquals(null, after.favorite)
    }

    @Test
    fun `a liked album shown on Home gains its heart`() {
        val after = album(favorite = null).after(MediaItemChange.FavoriteUpdated(album(favorite = true)))
        assertEquals(true, after.favorite)
    }

    @Test
    fun `an update without a favorite keeps the shown heart`() {
        val change = MediaItemChange.Updated(album(favorite = null), carriesFavorite = false)
        assertEquals(true, album(favorite = true).after(change).favorite)
    }

    @Test
    fun `a track change leaves an album with the same id alone`() {
        val shown = album(favorite = true)
        assertSame(shown, shown.after(MediaItemChange.FavoriteUpdated(track(favorite = null))))
    }

    @Test
    fun `a change to another album leaves this one alone`() {
        val shown = album(favorite = true)
        assertSame(shown, shown.after(MediaItemChange.FavoriteUpdated(album(favorite = null, id = "99"))))
    }
}
