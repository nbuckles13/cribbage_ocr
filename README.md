# Cribbage OCR - Automatic Card Game Scoring

An Android application that uses computer vision and machine learning to automatically score card games by detecting and recognizing playing cards through the device's camera in real-time.

## Features

- **Real-time Card Detection**: Continuous video processing using CameraX to detect cards as they're played
- **Cribbage Game Logic**: Complete implementation of cribbage scoring rules including:
  - Pegging phase scoring (pairs, runs, fifteens, 31)
  - Hand counting (pairs, runs, fifteens, flushes, nobs)
  - Two-player game support with score tracking
- **Modern Android Architecture**:
  - Kotlin with Jetpack Compose UI
  - MVVM architecture with ViewModel
  - StateFlow for reactive state management
  - TensorFlow Lite for on-device ML inference

## Project Structure

```
app/src/main/java/com/cribbage/ocr/
├── domain/           # Business logic and models
│   ├── Card.kt              # Card data classes (Suit, Rank, Card)
│   ├── CribbageScorer.kt    # Scoring engine for cribbage rules
│   └── GameState.kt         # Game state management
├── ml/               # Machine learning components
│   ├── CardDetector.kt      # Interface for card detection
│   └── TFLiteCardDetector.kt # TensorFlow Lite implementation
├── data/             # Data layer
│   └── CameraManager.kt     # CameraX integration and image processing
├── ui/               # UI layer
│   ├── GameViewModel.kt     # ViewModel for game state
│   ├── GameScreen.kt        # Main Compose UI
│   └── theme/              # Material Design 3 theme
└── MainActivity.kt   # Entry point
```

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material Design 3
- **Camera**: CameraX for camera preview and image analysis
- **ML Framework**: TensorFlow Lite for on-device card recognition
- **Architecture**: MVVM with StateFlow
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 34
- Gradle 8.2+
- A physical Android device (emulator camera support is limited)

### Building the Project

1. Clone the repository:
   ```bash
   cd cribbage_ocr
   ```

2. Open the project in Android Studio

3. Sync Gradle files

4. Connect an Android device with USB debugging enabled

5. Run the app from Android Studio

### Adding a Card Detection Model

**IMPORTANT**: The current implementation uses placeholder ML code. To enable actual card detection:

1. **Obtain or Train a Model**:
   - Train a TensorFlow model to detect and classify playing cards
   - Convert the model to TensorFlow Lite (.tflite format)
   - Recommended: Use object detection models like SSD MobileNet or YOLO

2. **Add Model to Project**:
   - Place your `.tflite` model file in `app/src/main/assets/`
   - Update `MODEL_PATH` in `TFLiteCardDetector.kt`

3. **Configure Model Settings**:
   - Update `inputSize` to match your model's input dimensions
   - Adjust `parseDetections()` to match your model's output format
   - Set `USE_MOCK_DATA = false` in `TFLiteCardDetector.kt`

### Suggested Approaches for Card Detection

1. **Custom TensorFlow Model**:
   - Dataset: Use a playing card dataset (e.g., from Kaggle or create your own)
   - Model: Train MobileNetV2 or EfficientNet for classification
   - Tools: TensorFlow, Keras, then convert to TFLite

2. **Pre-trained Object Detection**:
   - Use ML Kit Object Detection as a base
   - Fine-tune with playing card images
   - Combine with OCR for rank/suit recognition

3. **Classical Computer Vision** (Alternative):
   - OpenCV for card contour detection
   - Template matching for rank/suit recognition
   - More lightweight but requires good lighting

## How to Use

1. **Launch the App**: Grant camera permissions when prompted

2. **Start Game**: Tap "Start Game" to begin the pegging phase

3. **Play Cards**: Point the camera at cards as they're played
   - The app will detect cards and show a confirmation dialog
   - Confirm or cancel the detected card

4. **Track Score**:
   - View real-time scores for both players
   - See the current count (up to 31)
   - Review the game log of all actions

5. **Game Controls**:
   - "Go / Reset Count": Reset the count when reaching 31 or when a player says "Go"
   - "Reset Game": Start a new game from scratch

## Cribbage Scoring Rules Implemented

### Pegging Phase (The Play)
- **Fifteen**: Count totals 15 = 2 points
- **Pairs**: Two of same rank = 2 points
- **Triple**: Three of same rank = 6 points
- **Quadruple**: Four of same rank = 12 points
- **Runs**: Sequence of 3+ cards = points equal to run length
- **Thirty-one**: Count totals 31 = 2 points

### Hand Counting (Future Enhancement)
- **Fifteens**: Any combination totaling 15 = 2 points each
- **Pairs**: Same rank = 2 points per pair
- **Runs**: Sequence of 3+ cards
- **Flush**: All cards same suit (4 points for hand, 5 with starter)
- **Nobs**: Jack matching starter suit = 1 point

## Future Enhancements

- [ ] Implement hand counting phase (currently only pegging phase)
- [ ] Add dealer/crib management
- [ ] Integrate actual ML model for card detection
- [ ] Add manual card input option
- [ ] Multi-player support (3-4 players)
- [ ] Game statistics and history
- [ ] Sound effects and animations
- [ ] Settings for customization
- [ ] Support for other card games (Poker, Blackjack, etc.)

## Known Limitations

- Card detection is currently a placeholder (requires actual ML model)
- Only pegging phase is fully implemented
- Limited to 2 players
- Requires good lighting for card detection
- No persistence (game state lost on app close)

## Contributing

This is an educational project. Contributions are welcome!

Areas for contribution:
- Training/providing card detection models
- Implementing additional card games
- UI/UX improvements
- Performance optimization
- Testing and bug fixes

## License

This project is provided as-is for educational purposes.

## Acknowledgments

- CameraX team for excellent camera API
- TensorFlow Lite for on-device ML capabilities
- Jetpack Compose for modern UI development
