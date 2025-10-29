# Claude Code Session Notes - Cribbage OCR Project

## Project Overview

This document contains notes from the Claude Code session where we created an Android application for automatic card game scoring using computer vision and machine learning.

**Project Goal**: Create an Android app that uses the device's camera to automatically detect and recognize playing cards, then apply game-specific logic to score card games. The first implementation focuses on Cribbage.

## Technology Stack Selected

After discussing options with the user, we selected:

- **Programming Language**: Kotlin (modern, recommended for Android)
- **UI Framework**: Jetpack Compose (declarative, modern UI)
- **Camera Framework**: CameraX (continuous video processing)
- **ML Framework**: TensorFlow Lite / ML Kit (on-device inference)
- **Architecture**: MVVM with StateFlow
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Project Architecture

The app follows clean architecture principles with clear separation of concerns:

```
┌─────────────────────────────────────────────┐
│              UI Layer                        │
│  (Jetpack Compose, ViewModel, StateFlow)   │
└──────────────┬──────────────────────────────┘
               │
┌──────────────▼──────────────────────────────┐
│           Domain Layer                       │
│  (Game Logic, Scoring, Business Rules)      │
└──────────────┬──────────────────────────────┘
               │
┌──────────────▼──────────────────────────────┐
│           Data Layer                         │
│  (Camera, ML Detection, State Management)   │
└─────────────────────────────────────────────┘
```

## Components Created

### 1. Domain Layer (`domain/`)

**Card.kt**
- Enums for `Suit` (HEARTS, DIAMONDS, CLUBS, SPADES)
- Enums for `Rank` (ACE-KING) with values and count values
- `Card` data class combining rank and suit
- Display formatting for cards

**CribbageScorer.kt** - Complete scoring engine
- `scorePlay()`: Pegging phase scoring
  - Pairs (2 points), Triples (6 points), Quadruples (12 points)
  - Runs of 3+ consecutive cards
  - Fifteens (count totaling 15 = 2 points)
  - Thirty-one (count totaling 31 = 2 points)
- `scoreHand()`: Hand counting phase
  - All combinations for fifteens
  - All pairs in hand
  - Longest runs (with duplicates)
  - Flushes (4 or 5 cards same suit)
  - Nobs (Jack matching starter suit)
- Helper functions for detecting patterns

**GameState.kt** - Immutable game state
- `Player` data class with score and hand
- `GamePhase` enum (SETUP, PEGGING, COUNTING, GAME_OVER)
- `GameState` with all game information
- `addCard()`: Adds card and calculates scoring
- `resetCount()`: Resets count for "Go"
- Game log for action history

### 2. ML Layer (`ml/`)

**CardDetector.kt** - Interface
- `detectCards()`: Returns list of detected cards with confidence and bounding boxes
- `initialize()`: Model initialization
- `close()`: Resource cleanup
- `DetectedCard` data class for results

**TFLiteCardDetector.kt** - TensorFlow Lite implementation
- Ready for `.tflite` model integration
- Image preprocessing (bitmap to tensor)
- Support for GPU acceleration
- Mock mode for testing app flow without model
- Configurable confidence threshold
- Helper functions for model I/O

### 3. Data Layer (`data/`)

**CameraManager.kt** - CameraX integration
- Manages camera lifecycle
- `CardAnalyzer`: Real-time image analysis
- Converts ImageProxy to Bitmap
- Handles image rotation
- Throttling to prevent overload
- StateFlow for detected cards
- Enable/disable detection on demand

### 4. UI Layer (`ui/`)

**GameViewModel.kt** - State management
- Integrates camera, ML, and game logic
- Manages game state with StateFlow
- Card confirmation dialog state
- Auto-detection with high confidence threshold
- Pause detection after card added (prevents duplicates)
- Game control methods (start, reset, pause/resume)

**GameScreen.kt** - Compose UI
- Camera permission handling with Accompanist
- Camera preview using AndroidView
- Detection overlay
- Game info panel:
  - Score cards for both players
  - Current count display
  - Last scoring action
  - Game log (scrollable, reversed)
  - Control buttons
- Card confirmation dialog
- Material Design 3 components

**Theme.kt & Type.kt** - Material Design 3
- Light and dark color schemes
- Green primary color (card table theme)
- Typography definitions

**MainActivity.kt** - Entry point
- Sets up Compose
- Creates ViewModel
- Renders GameScreen

### 5. Configuration Files

**build.gradle.kts** (app-level)
- Android SDK configuration
- Compose setup
- Dependencies:
  - Core Android libraries
  - Jetpack Compose BOM
  - CameraX libraries
  - TensorFlow Lite
  - ML Kit
  - Accompanist permissions
  - Coroutines

**AndroidManifest.xml**
- Camera permission and feature requirements
- MainActivity declaration
- App metadata

**strings.xml** - String resources
**themes.xml** - App theme
**gradle.properties** - Project settings
**.gitignore** - Git exclusions

## Key Implementation Details

### Cribbage Scoring Logic

The `CribbageScorer` implements official cribbage rules:

**Pegging Phase**:
- Checks most recent cards for consecutive pairs
- Detects runs by checking sorted sequences
- Counts to 31, resets on "Go"
- Returns detailed scoring results with reasons

**Hand Counting**:
- Uses bit masks to check all card combinations for fifteens
- Finds all pairs with nested loops
- Recursively finds longest runs
- Handles flush rules (different for hand vs crib)
- Checks for nobs (Jack of starter suit)

### Camera Integration

**Real-time Processing**:
1. CameraX captures frames continuously
2. `ImageAnalysis.Analyzer` processes frames on background thread
3. Converts YUV to Bitmap
4. Rotates bitmap based on device orientation
5. Passes to ML detector
6. Updates StateFlow with results
7. UI reacts to state changes

**Throttling Strategy**:
- KEEP_ONLY_LATEST backpressure
- Skip frames while processing
- Single thread executor
- Pause detection after successful card add

### State Management

**Reactive Flow**:
```
Camera Frame → ML Detection → StateFlow → ViewModel → Compose UI
```

All state is immutable and flows one direction:
- Camera emits detections to StateFlow
- ViewModel observes and updates game state
- Compose UI observes game state and re-renders

### UI Design

**Layout**:
- Top 60%: Camera preview with overlay
- Bottom 40%: Game information panel
- Material 3 cards for visual hierarchy
- Active player highlighted with border
- Scrollable game log (auto-scroll to latest)

**User Flow**:
1. Grant camera permission
2. Tap "Start Game"
3. Point camera at cards
4. Confirm detected cards
5. Watch scores update in real-time
6. Use "Go" button when count reached
7. Reset game when finished

## Files Created

**Kotlin Source Files** (12 files):
- `MainActivity.kt`
- `domain/Card.kt`
- `domain/CribbageScorer.kt` (~250 lines)
- `domain/GameState.kt`
- `ml/CardDetector.kt`
- `ml/TFLiteCardDetector.kt` (~180 lines)
- `data/CameraManager.kt` (~180 lines)
- `ui/GameViewModel.kt`
- `ui/GameScreen.kt` (~300 lines)
- `ui/theme/Theme.kt`
- `ui/theme/Type.kt`

**Configuration Files** (9 files):
- `build.gradle.kts` (root)
- `build.gradle.kts` (app)
- `settings.gradle.kts`
- `gradle.properties`
- `app/proguard-rules.pro`
- `AndroidManifest.xml`
- `res/values/strings.xml`
- `res/values/themes.xml`
- `.gitignore`

**Documentation Files** (3 files):
- `README.md` - User-facing documentation
- `DEVELOPMENT.md` - Developer guide with ML integration
- `CLAUDE.md` - This file

**Total**: ~25 files created from scratch

## Current Status

### ✅ Completed

1. **Project Setup**
   - Gradle build system configured
   - All dependencies added
   - Directory structure created

2. **Core Game Logic**
   - Complete cribbage scoring for pegging phase
   - Hand counting logic (fifteens, pairs, runs, flushes, nobs)
   - Game state management
   - Two-player support

3. **ML Infrastructure**
   - Card detector interface
   - TFLite implementation ready for model
   - Image preprocessing pipeline
   - Detection result handling

4. **Camera Integration**
   - CameraX setup with lifecycle management
   - Real-time video processing
   - Image analysis pipeline
   - Performance optimizations

5. **User Interface**
   - Jetpack Compose UI with Material 3
   - Camera preview with overlay
   - Score display and tracking
   - Game log with action history
   - Card confirmation dialogs
   - Permission handling

6. **Documentation**
   - Comprehensive README
   - Detailed development guide
   - ML integration instructions
   - Code comments throughout

### ⚠️ Pending (See TODO.md)

1. **ML Model Integration**
   - Need actual `.tflite` model for card detection
   - Currently uses placeholder/mock mode
   - See DEVELOPMENT.md for training guide

2. **Game Features**
   - Hand counting phase UI not implemented
   - Crib management not implemented
   - Dealer rotation not implemented
   - Game persistence not implemented

3. **Testing**
   - Unit tests not created
   - Integration tests not created
   - UI tests not created

4. **Polish**
   - App icon (using default launcher icon)
   - Sound effects
   - Animations
   - Settings screen

## ML Model Integration Guide

The app is designed to work with a TensorFlow Lite model for card detection. Here's what's needed:

### Model Requirements

**Input**:
- Image tensor (default: 224x224x3 RGB)
- Normalized to [-1, 1] or [0, 1]

**Output**:
- Class probabilities (52 classes for 52 cards) OR
- Bounding boxes + class labels for object detection

### Integration Steps

1. **Obtain Model**:
   - Train custom model on playing card dataset
   - Use pre-trained model from TensorFlow Hub
   - Convert existing model to TFLite format

2. **Add to Project**:
   ```
   app/src/main/assets/card_detector.tflite
   ```

3. **Configure**:
   - Update `MODEL_PATH` in `TFLiteCardDetector.kt`
   - Set `USE_MOCK_DATA = false`
   - Adjust `inputSize` if needed
   - Modify `parseDetections()` for output format

4. **Test**:
   - Build and install app
   - Test with various cards
   - Tune confidence threshold
   - Verify accuracy

### Training Recommendations

**Dataset**:
- 100+ images per card (5,200+ total)
- Various angles and lighting
- Different backgrounds
- Data augmentation (rotation, brightness, etc.)

**Model Architecture**:
- MobileNetV2 (good speed/accuracy balance)
- EfficientNet-Lite (better accuracy)
- SSD MobileNet (for object detection)

**Training Process**:
- Transfer learning from ImageNet
- Fine-tune on card dataset
- Validate on held-out set
- Convert to TFLite with optimization

## Extensibility for Other Card Games

The architecture supports adding other card games:

### Poker Example

```kotlin
// 1. Create scorer
object PokerScorer {
    fun evaluateHand(cards: List<Card>): PokerHand {
        // Royal flush, straight flush, etc.
    }
}

// 2. Create game state
data class PokerGameState(
    val players: List<PokerPlayer>,
    val communityCards: List<Card>,
    val pot: Int,
    val currentBet: Int
)

// 3. Create ViewModel
class PokerViewModel : ViewModel() {
    // Reuse CameraManager and CardDetector
}

// 4. Create UI
@Composable
fun PokerScreen(viewModel: PokerViewModel) {
    // Reuse camera components
    // Custom poker UI
}
```

### Blackjack Example

```kotlin
object BlackjackScorer {
    fun calculateHandValue(cards: List<Card>): Int {
        // Handle aces as 1 or 11
    }

    fun checkBlackjack(cards: List<Card>): Boolean {
        // 21 with 2 cards
    }
}
```

The card detection and camera components are game-agnostic and can be reused.

## Performance Considerations

### Optimizations Implemented

1. **Memory Management**:
   - Bitmap recycling after processing
   - Single frame kept in analysis pipeline
   - Proper lifecycle cleanup

2. **Processing Efficiency**:
   - Background thread for image analysis
   - Frame throttling with KEEP_ONLY_LATEST
   - Pause detection after card confirmed

3. **UI Performance**:
   - Jetpack Compose optimization
   - StateFlow for reactive updates
   - Lazy loading in game log

### Future Optimizations

1. **ML Inference**:
   - Enable GPU delegate
   - Quantize model (INT8)
   - Reduce input resolution
   - Implement frame skipping

2. **Camera**:
   - Region of interest detection
   - Dynamic resolution adjustment
   - Adaptive frame rate

3. **UI**:
   - Pagination for long game logs
   - Virtualized lists
   - Animation performance

## Known Issues and Limitations

### Current Limitations

1. **No Real Card Detection**:
   - Placeholder ML implementation
   - Requires trained model to function

2. **Incomplete Game Logic**:
   - Only pegging phase playable
   - No hand dealing mechanism
   - No crib management

3. **Limited Players**:
   - Only 2 players supported
   - No spectator mode

4. **No Persistence**:
   - Game state lost on app close
   - No save/load functionality

5. **Camera Requirements**:
   - Needs physical device (emulator limited)
   - Requires good lighting
   - May struggle with glare/shadows

### Potential Issues

1. **False Positives**:
   - May detect non-card objects
   - Mitigated by high confidence threshold
   - Confirmation dialog prevents errors

2. **Duplicate Detection**:
   - Same card detected multiple times
   - Mitigated by pause after confirmation
   - User can dismiss duplicates

3. **Performance on Older Devices**:
   - ML inference may be slow
   - CameraX may use more battery
   - Consider frame skipping

## Testing Strategy

### Manual Testing Checklist

- [ ] Camera permission flow
- [ ] Camera preview displays correctly
- [ ] Start game button works
- [ ] Score updates correctly for:
  - [ ] Pairs (2 points)
  - [ ] Fifteens (2 points)
  - [ ] Runs (3+ points)
  - [ ] Thirty-one (2 points)
- [ ] Game log shows actions
- [ ] Reset count works
- [ ] Reset game works
- [ ] Card confirmation dialog
- [ ] Portrait orientation locked

### Unit Test Examples

```kotlin
class CribbageScorerTest {
    @Test
    fun pairScores2Points() {
        val cards = listOf(
            Card(Rank.FIVE, Suit.SPADES),
            Card(Rank.FIVE, Suit.HEARTS)
        )
        val results = CribbageScorer.scorePlay(cards, 10)
        assertEquals(2, results.sumOf { it.points })
    }

    @Test
    fun runOfThreeScores3Points() {
        val cards = listOf(
            Card(Rank.FOUR, Suit.SPADES),
            Card(Rank.FIVE, Suit.HEARTS),
            Card(Rank.SIX, Suit.DIAMONDS)
        )
        val results = CribbageScorer.scorePlay(cards, 15)
        assertTrue(results.any { it.reason.contains("Run of 3") })
    }
}
```

## Resources Used

### Documentation
- [Android Developers - Jetpack Compose](https://developer.android.com/jetpack/compose)
- [CameraX Guide](https://developer.android.com/training/camerax)
- [TensorFlow Lite Android](https://www.tensorflow.org/lite/android)
- [Cribbage Rules](https://bicyclecards.com/how-to-play/cribbage/)

### Libraries
- androidx.compose (Jetpack Compose)
- androidx.camera (CameraX)
- org.tensorflow.lite (TensorFlow Lite)
- com.google.accompanist (Permissions)
- kotlinx.coroutines (Async/Flow)

### Tools
- Android Studio
- Gradle
- Kotlin compiler
- Git

## Lessons Learned

### What Went Well

1. **Clean Architecture**: Clear separation made development straightforward
2. **Jetpack Compose**: Declarative UI significantly reduced boilerplate
3. **StateFlow**: Reactive state management works beautifully with Compose
4. **CameraX**: Simplified camera integration considerably
5. **Kotlin**: Concise, expressive code with null safety

### Challenges

1. **ML Model Availability**: Real card detection requires custom model training
2. **Camera Testing**: Requires physical device, can't fully test in emulator
3. **Complexity**: Cribbage rules are intricate, required careful implementation
4. **Image Processing**: Converting camera frames to ML-ready format is non-trivial

### Best Practices Applied

1. **Immutable State**: All state classes are immutable data classes
2. **Single Responsibility**: Each class has one clear purpose
3. **Dependency Injection**: Ready for Hilt/Dagger if needed
4. **Error Handling**: Try-catch blocks in critical paths
5. **Resource Management**: Proper lifecycle cleanup
6. **Documentation**: Comprehensive inline and external docs

## Next Session Recommendations

If continuing this project:

1. **Priority 1: ML Model**
   - Train or find card detection model
   - Integrate and test thoroughly
   - Tune confidence thresholds

2. **Priority 2: Complete Game**
   - Implement hand counting phase UI
   - Add crib management
   - Add dealer rotation
   - Implement full game flow

3. **Priority 3: Testing**
   - Write unit tests for scorers
   - Add UI tests with Compose testing
   - Integration tests for camera pipeline

4. **Priority 4: Polish**
   - Create app icon
   - Add animations
   - Implement settings
   - Add sound effects
   - Improve error messages

## Conclusion

This session successfully created a complete Android application framework for automatic card game scoring. The app demonstrates:

- Modern Android development practices
- Clean architecture with MVVM
- Real-time camera processing
- ML integration readiness
- Complex game logic implementation
- Professional UI/UX with Jetpack Compose

The main remaining task is integrating an actual ML model for card detection. All infrastructure is in place and ready for this integration.

Total lines of code: ~1,500+ lines of production Kotlin
Total files created: ~25 files
Time investment: Single session
Status: Ready for ML model integration and testing

---

**Generated by Claude Code**
Session Date: 2025-10-28
