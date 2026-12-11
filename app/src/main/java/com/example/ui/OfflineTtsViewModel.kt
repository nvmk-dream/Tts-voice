package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AppState {
    object CheckingModel : AppState()
    object NeedDownload : AppState()
    data class Downloading(val progress: Int) : AppState()
    object ReadyStudio : AppState()
}

class OfflineTtsViewModel : ViewModel() {
    private val _appState = MutableStateFlow<AppState>(AppState.NeedDownload)
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    private val _textInput = MutableStateFlow("வணக்கம்! இன்னைக்கு என்ன ஸ்பெஷல்? நான் உங்களுடன் பேசுவதில் மகிழ்ச்சி.")
    val textInput: StateFlow<String> = _textInput.asStateFlow()

    private val _selectedVoice = MutableStateFlow("Vaidehi (இயற்கையான பெண் குரல்)")
    val selectedVoice: StateFlow<String> = _selectedVoice.asStateFlow()

    private val _hasSampleVoice = MutableStateFlow(false)
    val hasSampleVoice: StateFlow<Boolean> = _hasSampleVoice.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    fun startDownload() {
        viewModelScope.launch {
            _appState.value = AppState.Downloading(0)
            for (i in 1..100 step 10) {
                delay(180)
                _appState.value = AppState.Downloading(i)
            }
            delay(300)
            _appState.value = AppState.ReadyStudio
        }
    }

    fun updateText(newText: String) {
        _textInput.value = newText
    }

    fun selectVoice(voice: String) {
        _selectedVoice.value = voice
    }

    fun toggleSampleVoice() {
        _hasSampleVoice.value = !_hasSampleVoice.value
        _statusMessage.value = if (_hasSampleVoice.value) "சாம்பிள் குரல் வெற்றிகரமாக இணைக்கப்பட்டது!" else "சாம்பிள் குரல் நீக்கப்பட்டது."
    }

    fun generateSpeech() {
        viewModelScope.launch {
            _isGenerating.value = true
            _statusMessage.value = "ஆஃப்லைனில் இயற்கையான குரலில் ஆடியோ உருவாக்கப்படுகிறது..."
            delay(1500)
            _isGenerating.value = false
            _statusMessage.value = "ஆடியோ வெற்றிகரமாக உருவாக்கப்பட்டது! (Offline Ready)"
        }
    }
}
