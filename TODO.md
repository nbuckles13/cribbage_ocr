# TODO - Cribbage OCR Project

This file tracks all pending tasks and future enhancements for the Cribbage OCR project.

## 🔴 Critical - Required for Basic Functionality

### ML Model Integration
- [ ] **Obtain or train TensorFlow Lite model for card detection**
  - Option 1: Train custom model using Kaggle playing card dataset
  - Option 2: Find pre-trained model and adapt
  - Option 3: Implement classical CV approach with OpenCV
  - See `DEVELOPMENT.md` for detailed training guide

- [ ] **Add .tflite model to project**
  - Place model file in `app/src/main/assets/`
  - Update `MODEL_PATH` constant in `TFLiteCardDetector.kt:27`
  - Set `USE_MOCK_DATA = false` in `TFLiteCardDetector.kt:28`

- [ ] **Configure model parameters**
  - Update `inputSize` to match model input dimensions
  - Adjust `parseDetections()` to match model output format
  - Test and tune `confidenceThreshold` for accuracy

- [ ] **Test card detection thoroughly**
  - Test all 52 cards individually
  - Test in various lighting conditions
  - Test at different angles and distances
  - Verify bounding box accuracy
  - Check for false positives/negatives

### App Icon
- [ ] **Create launcher icons**
  - Design app icon (playing card theme)
  - Generate all required densities (mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi)
  - Update `res/mipmap-*` directories
  - Consider adaptive icon for Android 8.0+

## 🟡 High Priority - Core Game Features

### Hand Counting Phase
- [ ] **Implement hand counting UI**
  - Create screen for showing player hands
  - Display starter card
  - Show calculated hand scores
  - Add button to score individual hands

- [ ] **Integrate hand counting logic**
  - `CribbageScorer.scoreHand()` already implemented
  - Connect to UI and game flow
  - Display detailed scoring breakdown
  - Animate score updates

### Crib Management
- [ ] **Implement crib selection**
  - UI for players to select cards for crib
  - Validation (exactly 2 cards per player in 2-player)
  - Store crib cards separately

- [ ] **Score crib after hands**
  - Apply crib-specific scoring rules
  - Award points to dealer
  - Display crib scoring details

### Dealer Rotation
- [ ] **Implement dealer rotation**
  - Track current dealer in `GameState`
  - Rotate dealer after each hand
  - Visual indicator for dealer

- [ ] **Starter card selection**
  - Mechanism to select/detect starter card
  - Handle "his heels" (Jack as starter = 2 points to dealer)
  - Display starter card in UI

### Game Flow Completion
- [ ] **Implement full game phases**
  - Deal phase (6 cards to each player)
  - Discard to crib phase
  - Starter card reveal
  - Pegging phase (already implemented)
  - Hand counting phase
  - Crib counting phase
  - Next hand/game over

- [ ] **Win condition handling**
  - Detect when player reaches 121 points
  - Show game over screen
  - Display winner
  - Option to start new game

## 🟢 Medium Priority - Quality of Life

### Manual Card Input
- [ ] **Add manual card entry option**
  - Button to manually add card
  - Card picker UI (rank + suit selector)
  - Fallback when camera detection fails
  - Toggle between auto and manual mode

### Game Persistence
- [ ] **Save game state**
  - Implement DataStore or Room database
  - Save on app pause/background
  - Auto-save periodically during game

- [ ] **Load game state**
  - Restore game on app launch
  - Show resume game dialog
  - Option to start fresh game

### Settings
- [ ] **Create settings screen**
  - Camera settings (resolution, frame rate)
  - Detection sensitivity slider
  - Enable/disable auto-detection
  - Sound effects toggle
  - Theme selection (light/dark/auto)

- [ ] **Game rules settings**
  - Enable/disable muggins (opponent can claim missed points)
  - Target score (121, 61, or custom)
  - Number of players (2, 3, or 4)

### Undo/Redo
- [ ] **Implement undo functionality**
  - Undo last card played
  - Undo scoring action
  - Maintain undo stack
  - Limit undo depth (last 10 actions)

### Help System
- [ ] **Add in-app help**
  - Cribbage rules explanation
  - Scoring examples
  - Tutorial mode for first-time users
  - Tips for camera positioning

## 🔵 Low Priority - Polish & Enhancement

### Audio
- [ ] **Add sound effects**
  - Card play sound
  - Scoring sound
  - "Go" sound
  - Win/lose sounds
  - Background music (optional, toggle-able)

### Animations
- [ ] **Add UI animations**
  - Card detection animations
  - Score increment animations
  - Phase transition animations
  - Button press feedback

- [ ] **Camera overlay animations**
  - Highlight detected card with bounding box
  - Pulse animation when card detected
  - Confidence meter visualization

### Statistics
- [ ] **Game statistics tracking**
  - Total games played
  - Win/loss record per player
  - Average points per game
  - Highest scoring hand
  - Common card combinations

- [ ] **Statistics screen**
  - Display player stats
  - Charts and graphs
  - Export stats to CSV

### Multi-Player Support
- [ ] **3-player cribbage**
  - Adjust UI for 3 players
  - Different crib rules (1 card each)
  - Modify scoring logic

- [ ] **4-player cribbage (teams)**
  - Partner gameplay
  - Team scoring
  - Adjust UI layout

### Accessibility
- [ ] **Improve accessibility**
  - Content descriptions for screen readers
  - High contrast mode
  - Large text option
  - Voice announcements for scores
  - Haptic feedback

### Performance Optimization
- [ ] **Optimize ML inference**
  - Enable GPU delegate for TFLite
  - Implement model quantization (INT8)
  - Reduce input resolution
  - Add frame skipping option

- [ ] **Optimize camera processing**
  - Dynamic resolution adjustment
  - Region of interest (ROI) detection
  - Adaptive frame rate

- [ ] **Optimize UI rendering**
  - Lazy loading for long game logs
  - Pagination for statistics
  - Image caching

### Testing
- [ ] **Write unit tests**
  - Test all scoring functions
  - Test game state transitions
  - Test card detection logic
  - Aim for 80%+ code coverage

- [ ] **Write integration tests**
  - Test camera pipeline
  - Test ML integration
  - Test full game flow

- [ ] **Write UI tests**
  - Compose UI tests
  - Screenshot tests
  - Accessibility tests

### Documentation
- [ ] **Add KDoc comments**
  - Document all public APIs
  - Add examples for complex functions
  - Generate KDoc HTML

- [ ] **Create user manual**
  - PDF or web-based manual
  - Screenshots and walkthroughs
  - Troubleshooting guide

## 🟣 Future - Advanced Features

### Cloud Features
- [ ] **Online multiplayer**
  - Remote play with friends
  - Matchmaking
  - Leaderboards

- [ ] **Cloud sync**
  - Sync game history across devices
  - Backup game state
  - Cross-platform support

### Other Card Games
- [ ] **Poker support**
  - Texas Hold'em rules
  - Hand evaluation
  - Betting system

- [ ] **Blackjack support**
  - Dealer logic
  - Betting
  - Card counting assistance (legal use only!)

- [ ] **Spades support**
  - Bidding system
  - Team play
  - Scoring logic

- [ ] **Game selection menu**
  - Choose game before starting
  - Different UI per game
  - Shared camera/ML infrastructure

### AR/VR Features
- [ ] **AR overlay**
  - Use ARCore to overlay scores on table
  - Virtual scoreboard
  - Card highlighting in 3D space

### Advanced ML
- [ ] **Improve card detection**
  - Detect multiple cards simultaneously
  - Track cards across frames
  - Handle overlapping cards
  - Detect card backs vs faces

- [ ] **Gesture detection**
  - Detect "Go" gesture
  - Detect player pointing to cards
  - Hand gesture controls

### Customization
- [ ] **Custom card decks**
  - Support different card designs
  - Download/import custom decks
  - Train model on custom decks

- [ ] **Custom themes**
  - Casino theme
  - Minimalist theme
  - Accessibility themes
  - User-created themes

### Social Features
- [ ] **Share results**
  - Share score to social media
  - Screenshot of final score
  - Share statistics

- [ ] **Achievements**
  - Unlock achievements for milestones
  - Display achievement badges
  - Notification for unlocks

## 📝 Known Bugs & Issues

### Current Issues
- [ ] No known bugs (untested on real hardware)

### Potential Issues to Watch For
- [ ] Camera performance on older devices
- [ ] Battery drain during continuous detection
- [ ] Memory leaks in camera pipeline
- [ ] Race conditions in StateFlow updates
- [ ] Orientation changes breaking camera
- [ ] App crashes on permission denial

## 🔧 Technical Debt
- [ ] Add dependency injection (Hilt/Dagger)
- [ ] Implement repository pattern for data layer
- [ ] Add CI/CD pipeline
- [ ] Set up crash reporting (Firebase Crashlytics)
- [ ] Add analytics (Firebase Analytics)
- [ ] Implement proper logging (Timber)
- [ ] Add ProGuard rules for release builds
- [ ] Optimize APK size
- [ ] Support for Android App Bundles

## 📚 Documentation Tasks
- [x] Create README.md
- [x] Create DEVELOPMENT.md
- [x] Create CLAUDE.md (session notes)
- [x] Create TODO.md (this file)
- [ ] Add inline KDoc comments
- [ ] Create architecture diagram
- [ ] Create API documentation
- [ ] Create user guide
- [ ] Record demo video
- [ ] Write blog post about project

## 🎯 Milestone Planning

### Milestone 1: MVP (Minimum Viable Product)
**Goal**: Working app with basic card detection and pegging phase
- [x] Project setup
- [x] Core game logic
- [x] Basic UI
- [x] Camera integration
- [ ] ML model integration ⬅️ **NEXT STEP**
- [ ] Test on real device

### Milestone 2: Complete Cribbage Game
**Goal**: Full cribbage game with all phases
- [ ] Hand counting phase
- [ ] Crib management
- [ ] Dealer rotation
- [ ] Full game flow
- [ ] Win detection
- [ ] Manual card input fallback

### Milestone 3: Polish & Release
**Goal**: Production-ready app
- [ ] App icon
- [ ] Sound effects
- [ ] Animations
- [ ] Help system
- [ ] Settings
- [ ] Testing (unit + UI)
- [ ] Performance optimization
- [ ] Beta testing
- [ ] Play Store release

### Milestone 4: Advanced Features
**Goal**: Enhanced user experience
- [ ] Statistics tracking
- [ ] Game persistence
- [ ] Multi-player (3-4 players)
- [ ] Achievements
- [ ] Additional card games

---

## Priority Legend
🔴 Critical - Must have for basic functionality
🟡 High Priority - Important for complete experience
🟢 Medium Priority - Nice to have, improves UX
🔵 Low Priority - Polish and enhancement
🟣 Future - Advanced features for later versions

## Status Legend
- [ ] Not started
- [x] Completed
- [~] In progress
- [?] Needs investigation

---

**Last Updated**: 2025-10-28
**Total Tasks**: 100+
**Completed**: 12
**In Progress**: 0
**Remaining**: 88+

**Immediate Next Step**: Integrate ML model for card detection (see DEVELOPMENT.md)
