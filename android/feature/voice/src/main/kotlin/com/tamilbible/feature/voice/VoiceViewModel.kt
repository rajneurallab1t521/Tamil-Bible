package com.tamilbible.feature.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tamilbible.domain.voice.ConfidenceDecision
import com.tamilbible.domain.voice.ReferenceValidator
import com.tamilbible.domain.voice.ValidationResult
import com.tamilbible.domain.voice.VoiceCommand
import com.tamilbible.domain.voice.VoiceReferenceParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VoiceUiState(
    val isListening: Boolean = false,
    val partialTranscript: String = "",
    val lastTranscript: String = "",
    val confirmationCommand: VoiceCommand? = null,
    val errorMessage: String? = null,
    val selectedLanguageTag: String = "en-US",
    val isOnDeviceSupported: Boolean = false,
)

@HiltViewModel
class VoiceViewModel @Inject constructor(
    private val speechAdapter: SpeechRecognitionAdapter,
    private val parser: VoiceReferenceParser,
    private val validator: ReferenceValidator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        VoiceUiState(isOnDeviceSupported = speechAdapter.isOnDeviceAvailable()),
    )
    val uiState: StateFlow<VoiceUiState> = _uiState.asStateFlow()

    private val _navigatedCommands = MutableSharedFlow<VoiceCommand>(extraBufferCapacity = 1)
    val navigatedCommands: SharedFlow<VoiceCommand> = _navigatedCommands.asSharedFlow()

    init {
        viewModelScope.launch {
            speechAdapter.events.collect { event ->
                when (event) {
                    SpeechEvent.Idle -> _uiState.value = _uiState.value.copy(isListening = false)
                    SpeechEvent.Listening -> _uiState.value = _uiState.value.copy(
                        isListening = true,
                        errorMessage = null,
                        confirmationCommand = null,
                    )
                    is SpeechEvent.Partial -> _uiState.value = _uiState.value.copy(
                        partialTranscript = event.text,
                    )
                    is SpeechEvent.Result -> handleTranscript(event.text, event.confidence)
                    is SpeechEvent.Error -> _uiState.value = _uiState.value.copy(
                        isListening = false,
                        errorMessage = event.message,
                    )
                }
            }
        }
    }

    fun setLanguageTag(tag: String) {
        _uiState.value = _uiState.value.copy(selectedLanguageTag = tag)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun startListening() {
        speechAdapter.startListening(_uiState.value.selectedLanguageTag)
    }

    fun cancelListening() {
        speechAdapter.cancel()
        _uiState.value = _uiState.value.copy(isListening = false, partialTranscript = "")
    }

    fun submitTextReference(input: String, versionId: Int = 1) {
        viewModelScope.launch {
            handleTranscript(input, speechConfidence = 1.0f, versionId = versionId)
        }
    }

    fun confirmPendingCommand() {
        val cmd = _uiState.value.confirmationCommand ?: return
        _uiState.value = _uiState.value.copy(confirmationCommand = null)
        _navigatedCommands.tryEmit(cmd)
    }

    fun dismissConfirmation() {
        _uiState.value = _uiState.value.copy(confirmationCommand = null)
    }

    private suspend fun handleTranscript(
        transcript: String,
        speechConfidence: Float?,
        versionId: Int = 1,
    ) {
        _uiState.value = _uiState.value.copy(
            isListening = false,
            lastTranscript = transcript,
            partialTranscript = "",
        )
        val parsed = parser.parse(transcript)
        when (val result = validator.validate(parsed, versionId, speechConfidence)) {
            is ValidationResult.Valid -> {
                if (result.decision == ConfidenceDecision.NAVIGATE) {
                    _navigatedCommands.tryEmit(result.command)
                } else {
                    _uiState.value = _uiState.value.copy(confirmationCommand = result.command)
                }
            }

            is ValidationResult.Invalid -> {
                _uiState.value = _uiState.value.copy(errorMessage = result.reason)
            }
        }
    }
}
