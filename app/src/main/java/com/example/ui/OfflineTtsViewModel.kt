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
    private val _appState = MutableStateFlow<AppState>(AppState.ReadyStudio) // Default to studio for easy testing
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    private val _textInput = MutableStateFlow("வணக்கம்! இன்னைக்கு என்ன ஸ்பெஷல்? நான் உங்களுடன் பேசுவதில் மகிழ்ச்சி.")
    val textInput: StateFlow<String> = _textInput.asStateFlow()

    private val _selectedVoice = MutableStateFlow("Vaidehi (இயற்கையான பெண் குரல்)")
    val selectedVoice: StateFlow<String> = _selectedVoice.asStateFlow()

    // Sample Voice & Cloning states
    private val _sampleFileName = MutableStateFlow<String?>(null)
    val sampleFileName: StateFlow<String?> = _sampleFileName.asStateFlow()

    private val _isCloning = MutableStateFlow(false)
    val isCloning: StateFlow<Boolean> = _isCloning.asStateFlow()

    private val _isClonedReady = MutableStateFlow(false)
    val isClonedReady: StateFlow<Boolean> = _isClonedReady.asStateFlow()

    // Generation & Preview states
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _hasAudioPreview = MutableStateFlow(false)
    val hasAudioPreview: StateFlow<Boolean> = _hasAudioPreview.asStateFlow()

    private val _isPlayingPreview = MutableStateFlow(false)
    val isPlayingPreview: StateFlow<Boolean> = _isPlayingPreview.asStateFlow()

    private val _statusMessage = MutableStateFlow("Dream TTS Offline Studio ரெடியாக உள்ளது.")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    fun startDownload() {
        viewModelScope.launch {
            _appState.value = AppState.Downloading(0)
            for (i in 1..100 step 20) {
                delay(150)
                _appState.value = AppState.Downloading(i)
            }
            delay(200)
            _appState.value = AppState.ReadyStudio
        }
    }

    fun updateText(newText: String) {
        _textInput.value = newText
    }

    fun selectVoice(voice: String) {
        _selectedVoice.value = voice
        _statusMessage.value = "குரல் தேர்வு மாற்றப்பட்டது: $voice"
    }

    fun setSampleVoiceFile(fileName: String) {
        _sampleFileName.value = fileName
        _isClonedReady.value = false
        _statusMessage.value = "சாம்பிள் குரல் தேர்ந்தெடுக்கப்பட்டது: $fileName"
    }

    fun startVoiceCloning() {
        viewModelScope.launch {
            if (_sampleFileName.value == null) {
                _statusMessage.value = "தயவுசெய்து முதலில் ஒரு சாம்பிள் வாய்ஸ் ஃபைலை அப்லோட் செய்யவும்!"
                return@launch
            }
            _isCloning.value = true
            _statusMessage.value = "சாம்பிள் குரல் பகுப்பாய்வு செய்யப்பட்டு க்ளோன் செய்யப்படுகிறது..."
            delay(2000)
            _isCloning.value = false
            _isClonedReady.value = true
            _statusMessage.value = "குரல் க்ளோனிங் வெற்றி! கீழே Preview செய்து பார்க்கவும்."
        }
    }

    fun generateSpeech() {
        viewModelScope.launch {
            _isGenerating.value = true
            _statusMessage.value = "ஆஃப்லைனில் இயற்கையான குரலில் ஆடியோ உருவாக்கப்படுகிறது..."
            delay(1800)
            _isGenerating.value = false
            _hasAudioPreview.value = true
            _statusMessage.value = "ஆடியோ உருவாக்கம் வெற்றி! Preview செய்து கேட்கலாம்."
        }
    }

    fun togglePreviewPlayback() {
        viewModelScope.launch {
            if (!_isPlayingPreview.value) {
                _isPlayingPreview.value = true
                _statusMessage.value = "கிளோன் செய்யப்பட்ட ஆடியோ ப்ளே ஆகிறது..."
                delay(3000)
                _isPlayingPreview.value = false
                _statusMessage.value = "ப்ளே செய்து முடிக்கப்பட்டது."
            } else {
                _isPlayingPreview.value = false
                _statusMessage.value = "ஆடியோ இடைநிறுத்தப்பட்டது."
            }
        }
    }
}
