package com.diorb.nocturne.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.diorb.nocturne.data.repository.MusicRepository
import com.diorb.nocturne.domain.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MusicUiState(
    val songs: List<Song> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MusicRepository (
        application.contentResolver
    )

    private val _uiState = MutableStateFlow(MusicUiState())

    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()

    fun loadSongs() {
        viewModelScope.launch {
            _uiState.value = MusicUiState(isLoading = true)

            try {
                val songs = repository.getSongs()

                _uiState.value = MusicUiState(
                    songs = songs,
                    isLoading = false
                )
            } catch (exception: Exception) {
                _uiState.value = MusicUiState(
                    isLoading = false,
                    error = exception.message
                        ?: "No se pudo cargar la biblioteca."
                )
            }
        }
    }
}