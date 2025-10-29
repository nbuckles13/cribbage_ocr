# Development Guide

## Project Overview

This Android application demonstrates automatic card game scoring using computer vision. The initial implementation focuses on Cribbage, with architecture designed to support other card games in the future.

## Current Status

✅ **Completed**:
- Android project structure with Gradle build system
- Kotlin with Jetpack Compose UI framework
- Complete cribbage scoring logic (pegging phase)
- CameraX integration for real-time video processing
- ML interface for card detection (placeholder implementation)
- Two-player game state management
- Material Design 3 UI with dark/light theme support

⚠️ **Needs Implementation**:
- Actual ML model for card detection
- Hand counting phase for cribbage
- Crib management and dealer rotation
- Persistence of game state

## Key Components

### 1. Domain Layer (`domain/`)

**Card.kt** - Core card models
- `Suit` enum: HEARTS, DIAMONDS, CLUBS, SPADES
- `Rank` enum: ACE through KING with values and count values
- `Card` data class: Combination of rank and suit

**CribbageScorer.kt** - Game scoring engine
- `scorePlay()`: Calculates points during pegging phase
  - Detects pairs, runs, fifteens, and thirty-one
  - Returns list of ScoringResult with points and descriptions
- `scoreHand()`: Calculates hand points (for counting phase)
  - Counts fifteens, pairs, runs, flushes, and nobs
  - Supports both regular hands and cribs

**GameState.kt** - Game state management
- Tracks players, scores, current count, played cards
- `addCard()`: Adds a card to the play and calculates scoring
- Immutable state updates for reactive UI

### 2. ML Layer (`ml/`)

**CardDetector.kt** - Interface for card detection
- `detectCards()`: Main detection method
- Returns `DetectedCard` with card, confidence, and bounding box

**TFLiteCardDetector.kt** - TensorFlow Lite implementation
- Currently uses placeholder/mock data
- Ready for integration with actual .tflite model
- Supports GPU acceleration (when model is added)

### 3. Data Layer (`data/`)

**CameraManager.kt** - CameraX integration
- Manages camera lifecycle and preview
- `CardAnalyzer`: ImageAnalysis.Analyzer for real-time processing
- Converts camera frames to bitmaps for ML inference
- Throttles processing to avoid overload

### 4. UI Layer (`ui/`)

**GameViewModel.kt** - ViewModel for UI state
- Manages game state with StateFlow
- Coordinates between camera, ML, and game logic
- Handles card confirmation dialogs

**GameScreen.kt** - Main Compose UI
- Camera preview with overlay
- Real-time score display
- Game log with all actions
- Control buttons for game flow

## Next Steps for ML Integration

### Option 1: Train Your Own Model

1. **Collect Dataset**:
   ```
   - Take photos of all 52 playing cards from various angles
   - Include different lighting conditions
   - Aim for 100+ images per card (5,200+ total)
   - Use data augmentation for variations
   ```

2. **Train Model**:
   ```python
   # Example using TensorFlow/Keras
   import tensorflow as tf
   from tensorflow.keras.applications import MobileNetV2

   # Load pre-trained MobileNetV2
   base_model = MobileNetV2(
       input_shape=(224, 224, 3),
       include_top=False,
       weights='imagenet'
   )

   # Add classification head for 52 classes
   model = tf.keras.Sequential([
       base_model,
       tf.keras.layers.GlobalAveragePooling2D(),
       tf.keras.layers.Dense(256, activation='relu'),
       tf.keras.layers.Dropout(0.5),
       tf.keras.layers.Dense(52, activation='softmax')
   ])

   # Train the model
   model.compile(
       optimizer='adam',
       loss='categorical_crossentropy',
       metrics=['accuracy']
   )
   ```

3. **Convert to TFLite**:
   ```python
   # Convert to TensorFlow Lite
   converter = tf.lite.TFLiteConverter.from_keras_model(model)
   converter.optimizations = [tf.lite.Optimize.DEFAULT]
   tflite_model = converter.convert()

   # Save the model
   with open('card_detector.tflite', 'wb') as f:
       f.write(tflite_model)
   ```

4. **Integrate**:
   - Place `card_detector.tflite` in `app/src/main/assets/`
   - Update `TFLiteCardDetector.kt`:
     ```kotlin
     companion object {
         private const val MODEL_PATH = "card_detector.tflite"
         private const val USE_MOCK_DATA = false // Enable real model
     }
     ```

### Option 2: Use Pre-trained Model

1. **Find a Model**:
   - Search for "playing card detection TFLite" models
   - Check TensorFlow Hub or GitHub
   - Kaggle datasets often include pre-trained models

2. **Adapt the Model**:
   - Update input size in `TFLiteCardDetector.kt`
   - Modify `parseDetections()` to match output format
   - Test with various cards to verify accuracy

### Option 3: Classical Computer Vision (No ML)

For a simpler approach without ML:

1. **Use OpenCV**:
   ```kotlin
   // Add OpenCV dependency to build.gradle.kts
   implementation("org.opencv:opencv:4.8.0")
   ```

2. **Implement Card Detection**:
   - Find card contours using edge detection
   - Extract card corners and apply perspective transform
   - Use template matching for rank/suit recognition
   - This works well with good lighting and clean backgrounds

## Testing the App

### Manual Testing Workflow

1. **Build and Install**:
   ```bash
   ./gradlew installDebug
   ```

2. **Grant Permissions**:
   - Allow camera access when prompted

3. **Test Game Flow**:
   - Start game
   - Point camera at playing cards
   - Verify detection (currently shows confirmation dialog)
   - Check scoring logic with known card combinations

4. **Test Scoring Rules**:
   - Pairs: Play 5♠, 5♥ → Should score 2 points
   - Fifteens: Play 7♠, 8♥ → Count = 15, score 2 points
   - Runs: Play 4♠, 5♥, 6♦ → Score 3 points
   - Thirty-one: Build count to 31 → Score 2 points

### Unit Testing

Create tests in `app/src/test/java/com/cribbage/ocr/`:

```kotlin
class CribbageScorerTest {
    @Test
    fun testPairScoring() {
        val cards = listOf(
            Card(Rank.FIVE, Suit.SPADES),
            Card(Rank.FIVE, Suit.HEARTS)
        )
        val results = CribbageScorer.scorePlay(cards, 10)
        assertEquals(2, results.sumOf { it.points })
    }

    @Test
    fun testFifteenScoring() {
        val cards = listOf(
            Card(Rank.SEVEN, Suit.SPADES),
            Card(Rank.EIGHT, Suit.HEARTS)
        )
        val results = CribbageScorer.scorePlay(cards, 15)
        assertTrue(results.any { it.points == 2 && it.reason.contains("Fifteen") })
    }
}
```

## Architecture Decisions

### Why Jetpack Compose?
- Modern declarative UI
- Less boilerplate than XML views
- Better state management
- Future-proof for Android development

### Why CameraX?
- Simplified camera API
- Lifecycle-aware
- Consistent behavior across devices
- Built-in image analysis support

### Why TensorFlow Lite?
- On-device inference (no internet required)
- Good performance on mobile
- Privacy-focused (images never leave device)
- Wide model support

### Why MVVM?
- Clear separation of concerns
- Testable business logic
- Reactive UI updates with StateFlow
- Android recommended architecture

## Performance Optimization

### Current Optimizations
- Backpressure strategy in ImageAnalysis (keeps only latest frame)
- Single thread executor for camera processing
- Bitmap recycling to prevent memory leaks
- Pause detection after card confirmed (prevents duplicates)

### Future Optimizations
- Use GPU delegate for TFLite inference
- Reduce image resolution before ML processing
- Implement frame skipping (process every Nth frame)
- Add region of interest (ROI) detection

## Extending to Other Games

The architecture supports adding other card games:

1. **Create New Scorer**:
   ```kotlin
   object PokerScorer {
       fun scoreHand(cards: List<Card>): PokerHand {
           // Implement poker hand evaluation
       }
   }
   ```

2. **Create Game State**:
   ```kotlin
   data class PokerGameState(
       val players: List<PokerPlayer>,
       val communityCards: List<Card>,
       val currentBet: Int
   )
   ```

3. **Update UI**:
   - Create new screen composables
   - Add game selection menu
   - Reuse camera and ML components

## Common Issues and Solutions

### Issue: Camera Not Starting
- **Solution**: Check AndroidManifest.xml has CAMERA permission
- Verify device has camera hardware
- Test on physical device (emulator cameras are limited)

### Issue: ML Model Not Found
- **Solution**: Ensure .tflite file is in `app/src/main/assets/`
- Check MODEL_PATH constant matches filename
- Verify file is included in APK (check APK Analyzer)

### Issue: Poor Detection Accuracy
- **Solution**: Improve lighting conditions
- Use higher resolution camera
- Retrain model with more diverse dataset
- Adjust confidence threshold

### Issue: App Crashes on Detection
- **Solution**: Check tensor dimensions match model
- Verify input preprocessing is correct
- Add error handling in CardAnalyzer
- Monitor logcat for specific error messages

## Resources

### Learning Materials
- [Android Developers - Jetpack Compose](https://developer.android.com/jetpack/compose)
- [CameraX Documentation](https://developer.android.com/training/camerax)
- [TensorFlow Lite Guide](https://www.tensorflow.org/lite/guide)
- [Cribbage Rules](https://bicyclecards.com/how-to-play/cribbage/)

### Datasets for Training
- [Playing Cards Dataset on Kaggle](https://www.kaggle.com/datasets/gpiosenka/cards-image-datasetclassification)
- [Playing Cards Object Detection](https://www.kaggle.com/datasets/jaymistry456/playing-card-detection-yolov5)

### Tools
- [Netron](https://netron.app/) - Visualize ML models
- [Android Studio Profiler](https://developer.android.com/studio/profile) - Performance analysis
- [ML Kit](https://developers.google.com/ml-kit) - Alternative to TFLite

## Contributing

When contributing, please:
1. Follow Kotlin coding conventions
2. Add unit tests for business logic
3. Update this documentation
4. Test on multiple devices
5. Keep ML models under 50MB for APK size

## Support

For issues or questions:
1. Check this documentation first
2. Review Android Studio logcat output
3. Verify all dependencies are properly synced
4. Test on physical device, not emulator
