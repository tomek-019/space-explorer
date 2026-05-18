package com.spaceexplorer.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NasaImage(
    val url: String,
    val title: String
)

data class GalleryUiState(
    val images: List<NasaImage> = emptyList(),
    val selectedImage: NasaImage? = null,   // null = dialog zamknięty
    val isVideoPlaying: Boolean = false
)

class GalleryViewModel : ViewModel() {
    // GalleryViewModel nie potrzebuje Application context (nie używa Room)
    // więc dziedziczy po ViewModel, nie AndroidViewModel

    private val _uiState = MutableStateFlow(GalleryUiState(images = NASA_IMAGES))
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    fun onImageClick(image: NasaImage) {
        _uiState.update { it.copy(selectedImage = image) }
    }

    fun onDismissImage() {
        _uiState.update { it.copy(selectedImage = null) }
    }

    fun onVideoPlayingChanged(isPlaying: Boolean) {
        _uiState.update { it.copy(isVideoPlaying = isPlaying) }
    }

    companion object {
        // 16 zdjęć NASA — domena publiczna, archiwum NASA Image and Video Library
        // Format: https://images-assets.nasa.gov/image/{id}/{id}~thumb.jpg
        val NASA_IMAGES = listOf(
            NasaImage(
                url = "https://images-assets.nasa.gov/image/iss070e027613/iss070e027613~thumb.jpg",
                title = "ISS — Widok na Ziemie"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/as11-40-5931/as11-40-5931~thumb.jpg",
                title = "Apollo 11 — Spacer po Ksiezycu"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA12235/PIA12235~thumb.jpg",
                title = "Saturn"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA16455/PIA16455~thumb.jpg",
                title = "Jowisz"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA19952/PIA19952~thumb.jpg",
                title = "Mars — Krater"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA17563/PIA17563~thumb.jpg",
                title = "Saturn — Pierscienie"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA16875/PIA16875~thumb.jpg",
                title = "Curiosity — Powierzchnia Marsa"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA09178/PIA09178~thumb.jpg",
                title = "Io — Ksiezyc Jowisza"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA01492/PIA01492~thumb.jpg",
                title = "Europa — Lod i Ocean"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA00342/PIA00342~thumb.jpg",
                title = "Saturn — Voyager"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA00600/PIA00600~thumb.jpg",
                title = "Merkury"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/iss040e079433/iss040e079433~thumb.jpg",
                title = "ISS — Orbita"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/GPN-2000-001137/GPN-2000-001137~thumb.jpg",
                title = "Wschodzie Ziemi — Apollo 8"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/GPN-2001-000009/GPN-2001-000009~thumb.jpg",
                title = "Spacer Kosmiczny"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/s65-63189/s65-63189~thumb.jpg",
                title = "Gemini — Wyjscie w Przestrzen"
            ),
            NasaImage(
                url = "https://images-assets.nasa.gov/image/PIA00271/PIA00271~thumb.jpg",
                title = "Wenus — Chmury"
            )
        )
    }
}
