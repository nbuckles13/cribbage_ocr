package com.cribbage.ocr.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cribbage.ocr.data.CameraManager
import com.cribbage.ocr.domain.Card
import com.cribbage.ocr.domain.GamePhase
import com.cribbage.ocr.domain.GameState
import com.cribbage.ocr.ml.DetectedCard
import com.cribbage.ocr.ml.TFLiteCardDetector
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val cardDetector = TFLiteCardDetector(application)
    val cameraManager = CameraManager(application, cardDetector, viewModelScope)

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _detectedCards = MutableStateFlow<List<DetectedCard>>(emptyList())
    val detectedCards: StateFlow<List<DetectedCard>> = _detectedCards.asStateFlow()

    private val _showCardConfirmation = MutableStateFlow<Card?>(null)
    val showCardConfirmation: StateFlow<Card?> = _showCardConfirmation.asStateFlow()

    init {
        viewModelScope.launch {
            cameraManager.initialize()
        }

        // Observe detected cards from camera
        viewModelScope.launch {
            cameraManager.detectedCards.collect { detections ->
                _detectedCards.value = detections
                handleCardDetection(detections)
            }
        }
    }

    private fun handleCardDetection(detections: List<DetectedCard>) {
        // Only process during pegging phase
        if (_gameState.value.phase != GamePhase.PEGGING) return

        // Get the highest confidence detection
        val bestDetection = detections.maxByOrNull { it.confidence } ?: return

        // Only auto-add if confidence is very high (to avoid false positives)
        if (bestDetection.confidence > 0.85f) {
            // Show confirmation dialog
            _showCardConfirmation.value = bestDetection.card
        }
    }

    fun confirmCard(card: Card) {
        addCardToGame(card)
        _showCardConfirmation.value = null
    }

    fun dismissCardConfirmation() {
        _showCardConfirmation.value = null
    }

    fun addCardToGame(card: Card) {
        if (_gameState.value.phase != GamePhase.PEGGING) return

        val newState = _gameState.value.addCard(card)
        _gameState.value = newState

        // Pause detection briefly to avoid re-detecting the same card
        cameraManager.pauseDetection()
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500) // 1.5 second pause
            cameraManager.resumeDetection()
        }
    }

    fun startGame() {
        _gameState.value = _gameState.value.copy(
            phase = GamePhase.PEGGING
        )
    }

    fun resetGame() {
        _gameState.value = GameState()
    }

    fun resetCount() {
        _gameState.value = _gameState.value.resetCount()
    }

    fun pauseDetection() {
        cameraManager.pauseDetection()
    }

    fun resumeDetection() {
        cameraManager.resumeDetection()
    }

    override fun onCleared() {
        super.onCleared()
        cameraManager.shutdown()
    }
}
