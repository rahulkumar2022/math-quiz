# Math Quiz - Android App

A colorful, accessible, and offline-first arithmetic quiz application built with Jetpack Compose and modern Android architecture.

## 📱 Features

### Core Functionality

- **10 Questions per Round**: Each quiz session consists of 10 randomly generated arithmetic questions
- **Four Operations**: Addition (+), Subtraction (−), Multiplication (×), and Division (÷)
- **Timed Challenge**: Each question has a countdown timer (configurable from 5-30 seconds)
- **Smart Scoring**: Track your score, accuracy, and time taken for each question
- **Persistent Best Scores**: Your best scores are saved locally for each difficulty level
- **Detailed Results**: View a comprehensive breakdown of your performance after each quiz

### Difficulty Levels

- **Easy**: Operands 1-10, 20 seconds per question
- **Normal**: Operands 1-50, 15 seconds per question
- **Hard**: Operands 1-200, 10 seconds per question

### Customization

- **Configurable Operations**: Enable/disable specific arithmetic operations
- **Division Modes**:
  - Integer Only: Questions with exact whole number answers
  - Allow Decimals: Questions with decimal answers (rounded to 2 places)
- **Adjustable Timer**: Set time per question from 5 to 30 seconds
- **Multiple Themes**: Default, Pastel, and High Contrast themes
- **Sound & Vibration**: Toggle audio feedback and haptic feedback

### Accessibility

- **TalkBack Support**: All UI elements have proper content descriptions
- **Large Touch Targets**: Buttons and interactive elements are easily tappable
- **High Contrast Mode**: Enhanced visibility for users with visual impairments
- **Scalable UI**: Supports system font size adjustments

## 🏗️ Architecture

This app follows clean architecture principles with MVVM pattern:

```
app/
├── data/                           # Data layer
│   ├── local/                      # Local data sources
│   │   ├── dao/                    # Room DAOs
│   │   ├── database/               # Room database
│   │   └── entity/                 # Room entities
│   └── repository/                 # Repository implementations
├── domain/                         # Domain layer
│   ├── generator/                  # Question generation logic
│   └── model/                      # Domain models
├── presentation/                   # Presentation layer
│   ├── bestscores/                 # Best scores screen
│   ├── home/                       # Home screen
│   ├── navigation/                 # Navigation setup
│   ├── onboarding/                 # First-run onboarding
│   ├── quiz/                       # Quiz screen with timer
│   ├── results/                    # Results summary screen
│   └── settings/                   # Settings screen
├── di/                             # Dependency injection (Hilt)
└── ui/theme/                       # Theming and colors
```

### Tech Stack

- **Language**: Kotlin 100%
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with Clean Architecture
- **DI**: Hilt (Dagger)
- **Async**: Coroutines + Flow
- **Navigation**: Jetpack Navigation Compose
- **Local Storage**:
  - DataStore (user settings and best scores)
  - Room (quiz history)
- **Testing**:
  - JUnit 4
  - Google Truth (assertions)
  - Turbine (Flow testing)
  - Robolectric (JVM tests)

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog or later
- JDK 8 or later
- Android SDK 21+ (app supports API 21+)
- Gradle 8.2+

### Building the Project

1. **Clone the repository**:

```bash
git clone <repository-url>
cd MathQuiz
```

2. **Open in Android Studio**:

   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the project directory and click "OK"

3. **Sync Gradle**:

   - Android Studio will automatically sync Gradle
   - Wait for dependencies to download

4. **Run the app**:
   - Connect an Android device or start an emulator
   - Click the "Run" button (▶️) or press `Shift+F10`
   - Select your device and click "OK"

### Building from Command Line

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug
```

## 🧪 Testing

### Running Unit Tests

```bash
# Run all unit tests
./gradlew test

# Run with coverage
./gradlew testDebugUnitTest

# Run specific test class
./gradlew test --tests QuestionGeneratorTest
```

### Running Instrumented Tests

```bash
# Run all instrumented tests
./gradlew connectedAndroidTest

# Run on specific device
./gradlew connectedDebugAndroidTest
```

### Test Coverage

The project includes comprehensive unit tests for:

- ✅ Question generation logic
- ✅ All arithmetic operations
- ✅ Difficulty level constraints
- ✅ Division modes (integer vs decimal)
- ✅ Answer validation
- ✅ Score calculation

## ⚙️ Configuration

### Adjusting Difficulty Ranges

To customize difficulty ranges, edit `Difficulty.kt`:

```kotlin
enum class Difficulty(
    val displayName: String,
    val operandRange: IntRange,
    val timePerQuestionSeconds: Int,
    val multiplicationMaxProduct: Int = 1000
) {
    EASY(
        displayName = "Easy",
        operandRange = 1..10,  // Adjust this range
        timePerQuestionSeconds = 20,
        multiplicationMaxProduct = 100
    ),
    // ... other difficulties
}
```

### Adding Sound Effects

The app includes placeholders for sound effects. To add actual sounds:

1. Add your sound files to `app/src/main/res/raw/`:

   - `correct.mp3` - Plays when answer is correct
   - `incorrect.mp3` - Plays when answer is incorrect

2. Recommended formats: MP3 or OGG
3. Keep files small (< 50KB) for quick loading

### Customizing Themes

To add a new theme, edit `Color.kt` and `Theme.kt`:

1. Define color scheme in `Color.kt`:

```kotlin
val MyThemePrimary = Color(0xFF...)
val MyThemeSecondary = Color(0xFF...)
// ... other colors
```

2. Add theme to `AppTheme` enum in `AppTheme.kt`:

```kotlin
enum class AppTheme(val displayName: String) {
    DEFAULT("Default"),
    PASTEL("Pastel"),
    HIGH_CONTRAST("High Contrast"),
    MY_THEME("My Theme")  // Add here
}
```

3. Create color scheme in `Theme.kt` and add to the `when` statement

## 📊 Database Schema

### Quiz History (Room)

```kotlin
@Entity(tableName = "quiz_history")
data class QuizHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val score: Int,
    val totalQuestions: Int,
    val accuracy: Float,
    val totalTimeTakenMs: Long,
    val difficulty: String,
    val timestamp: Long
)
```

### User Settings (DataStore)

Stored as key-value pairs:

- Difficulty level
- Time per question
- Enabled operations
- Division mode
- Theme preference
- Sound/vibration toggles
- Best scores per difficulty

## 🎨 UI/UX Design

### Color Themes

**Default Theme**

- Primary: Purple (#6750A4)
- Supports light and dark modes
- Material Design 3 color system

**Pastel Theme**

- Soft, muted colors for reduced eye strain
- Pink, cyan, and yellow accents
- Gentle contrast ratios

**High Contrast Theme**

- Maximum contrast for accessibility
- Pure black/white backgrounds
- Bright, saturated accent colors

### Feedback Mechanisms

- ✅ **Visual**: Green check/red X overlay on answer submission
- 🔊 **Audio**: Correct/incorrect sound effects (toggleable)
- 📳 **Haptic**: Vibration feedback (toggleable)
- ⏱️ **Timer**: Color-coded progress indicator (green → orange → red)

## 🔒 Privacy & Data

- **100% Offline**: No network requests, no analytics
- **Local Storage Only**: All data stored on device
- **No Permissions Required**: Except optional vibration
- **No Ads**: Clean, distraction-free experience

## 🐛 Known Issues & Limitations

- Sound files are placeholders and need to be replaced with actual audio
- No backup/restore functionality for quiz history across devices
- Maximum operand range limited to avoid overflow (200 for hard mode)

## 🗺️ Future Enhancements

### Planned Features

- [ ] Adaptive difficulty (adjusts based on performance)
- [ ] Per-operation statistics and insights
- [ ] Local multiplayer hot-seat mode
- [ ] Export results as CSV or PDF
- [ ] Custom quiz creation (choose specific operations/ranges)
- [ ] Achievements and badges
- [ ] Practice mode (untimed)
- [ ] Streak tracking

### Stretch Goals

- [ ] Animated confetti for perfect scores
- [ ] Daily challenge mode
- [ ] Customizable keyboard layouts
- [ ] Accessibility improvements (switch control, voice input)

## 📝 Contributing

Contributions are welcome! To contribute:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

Please ensure:

- Code follows Kotlin coding conventions
- New features include unit tests
- UI changes are accessible and responsive

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- Material Design 3 guidelines
- Jetpack Compose documentation
- Android architecture best practices
- Community contributors

## 📞 Support

For issues, questions, or suggestions:

- Open an issue on GitHub
- Check existing issues for solutions
- Review the documentation

---

**Made with ❤️ using Jetpack Compose**

_Last updated: November 2025_
