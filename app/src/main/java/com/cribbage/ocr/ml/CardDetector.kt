package com.cribbage.ocr.ml

import android.graphics.Bitmap
import android.graphics.RectF
import com.cribbage.ocr.domain.Card

data class DetectedCard(
    val card: Card,
    val confidence: Float,
    val boundingBox: RectF
)

interface CardDetector {
    /**
     * Detect and recognize cards in an image
     * Returns list of detected cards with confidence scores and bounding boxes
     */
    suspend fun detectCards(bitmap: Bitmap): List<DetectedCard>

    /**
     * Initialize the model
     */
    suspend fun initialize()

    /**
     * Release resources
     */
    fun close()
}
