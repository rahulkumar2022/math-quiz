# Math Quiz - Installation & Running Guide

## 📱 Installation Options

### Option 1: Install from APK (Quickest)

The app has been successfully built and the APK is ready to install:

**APK Location**: `app/build/outputs/apk/debug/app-debug.apk`  
**APK Size**: 16 MB

#### Steps:

1. Connect your Android device to your computer via USB
2. Enable USB debugging on your device (Settings → Developer Options)
3. Run the installation command:

```bash
cd "/Users/rahulgupta/Desktop/Android App/MathQuiz"
./gradlew installDebug
```

**OR** manually transfer the APK:

1. Copy `app/build/outputs/apk/debug/app-debug.apk` to your device
2. Open the APK file on your device
3. Allow installation from unknown sources if prompted
4. Tap "Install"

---

### Option 2: Run from Android Studio

1. **Open Android Studio**
2. **Open the project**: File → Open → Navigate to `/Users/rahulgupta/Desktop/Android App/MathQuiz`
3. **Wait for Gradle sync** to complete
4. **Connect device or start emulator**:
   - Physical device: Connect via USB with USB debugging enabled
   - Emulator: Tools → AVD Manager → Create/Start emulator
5. **Click the Run button** (green play icon) or press `Shift+F10`
6. **Select your device** from the deployment target dialog
7. **Wait for build and installation** (~30 seconds first time)

---

### Option 3: Build from Command Line

```bash
# Navigate to project directory
cd "/Users/rahulgupta/Desktop/Android App/MathQuiz"

# Clean previous builds
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Launch the app
adb shell am start -n com.synergeticsciences.mathquiz/.MainActivity
```

---

## 🧪 Running Tests

### Run All Unit Tests

```bash
cd "/Users/rahulgupta/Desktop/Android App/MathQuiz"
./gradlew test
```

**Test Results**: All 28 tests passed ✅

- 15 Question Generator tests
- 6 Question Model tests
- 6 Quiz Result tests
- 1 Example test

### View Test Report

```bash
open app/build/reports/tests/testDebugUnitTest/index.html
```

---

## 🎮 Using the App

### First Launch

1. **Onboarding Screen** appears (first time only)
2. Learn about the app features
3. Tap "Get Started"

### Playing a Quiz

1. **Home Screen**: Tap "Start Quiz" button
2. **Quiz Screen**:
   - Answer 10 questions
   - Watch the timer countdown
   - Type your answer and tap "Submit"
   - Or tap "Skip" to move to next question
   - Tap pause icon to pause
3. **Results Screen**:
   - View your score and detailed breakdown
   - Tap "Retry" for another round
   - Tap "Home" to return to main screen
   - Tap "Share" to share your score

### Customizing Settings

1. Tap the **Settings icon** (⚙️) on home screen
2. Adjust:
   - **Difficulty**: Easy, Normal, or Hard
   - **Time per Question**: 5-30 seconds
   - **Operations**: Enable/disable +, −, ×, ÷
   - **Division Mode**: Integer only or allow decimals
   - **Theme**: Default, Pastel, or High Contrast
   - **Sound & Vibration**: Toggle feedback
3. Settings save automatically

### Viewing Best Scores

1. Tap **"Best Scores"** card on home screen
2. View:
   - Best scores for each difficulty
   - Recent quiz history
   - Date and accuracy for each game

---

## ⚙️ System Requirements

### Minimum Requirements

- **OS**: Android 5.0 (API 21) or higher
- **RAM**: 2 GB
- **Storage**: 50 MB free space
- **Screen**: 4.5" display (480x800 minimum)

### Recommended

- **OS**: Android 12.0 (API 31) or higher
- **RAM**: 4 GB or more
- **Storage**: 100 MB free space
- **Screen**: 5.5" or larger (1080x1920)

---

## 🔧 Troubleshooting

### Build Issues

**Problem**: Gradle sync fails

```bash
# Solution: Clear Gradle cache
./gradlew clean
./gradlew --stop
rm -rf ~/.gradle/caches/
```

**Problem**: Compilation errors

```bash
# Solution: Update dependencies
./gradlew --refresh-dependencies
```

**Problem**: "Android SDK not found"

- Open Android Studio → Tools → SDK Manager
- Install Android SDK 34 and SDK Build-Tools 34.0.0

### Installation Issues

**Problem**: "App not installed"

- Enable "Install unknown apps" in device settings
- Or use `./gradlew installDebug` from terminal

**Problem**: "Device unauthorized"

- Disconnect USB → Reconnect
- Accept "Allow USB debugging" prompt on device

**Problem**: No devices shown

- Enable USB debugging: Settings → About Phone → Tap "Build number" 7 times → Developer Options → USB Debugging

### Runtime Issues

**Problem**: App crashes on startup

- Check Android version is 5.0 or higher
- Clear app data: Settings → Apps → Math Quiz → Clear Data

**Problem**: Timer not working

- Grant necessary permissions if prompted
- Restart the app

**Problem**: Sounds not playing

- Check device volume is not muted
- Enable sound in Settings screen
- Note: Sound files are placeholders (add actual audio to `res/raw/`)

---

## 📝 Development Setup (For Contributors)

### Prerequisites

1. **Install Android Studio** (Hedgehog or newer)
   - Download from: https://developer.android.com/studio
2. **Install JDK 17** (included with Android Studio)
3. **Install Git** (for version control)

### Clone & Build

```bash
# Clone repository
git clone <repository-url>
cd MathQuiz

# Build project
./gradlew assembleDebug

# Run tests
./gradlew test

# Generate test report
./gradlew testDebugUnitTest

# Build release APK (unsigned)
./gradlew assembleRelease
```

### Project Structure

```
MathQuiz/
├── app/
│   ├── src/
│   │   ├── main/          # Main source code
│   │   ├── test/          # Unit tests
│   │   └── androidTest/   # Instrumented tests
│   └── build.gradle.kts   # App dependencies
├── gradle/                # Gradle wrapper
├── README.md             # Project documentation
├── BUILD_SUMMARY.md      # Build status
└── INSTALLATION.md       # This file
```

---

## 🎯 Quick Start Commands

```bash
# Build everything
./gradlew clean build

# Install and run
./gradlew installDebug && adb shell am start -n com.synergeticsciences.mathquiz/.MainActivity

# Run tests with report
./gradlew test && open app/build/reports/tests/testDebugUnitTest/index.html

# Check for updates
./gradlew dependencyUpdates

# Generate signed APK (requires keystore)
./gradlew assembleRelease
```

---

## 📦 What's Included

✅ **Complete Source Code** (~4,500 lines)  
✅ **All Dependencies** configured in build.gradle  
✅ **Unit Tests** (28 tests, all passing)  
✅ **Documentation** (README, BUILD_SUMMARY, INSTALLATION)  
✅ **Built APK** ready to install (16 MB)  
✅ **UI Resources** (themes, strings, icons)  
✅ **Sound Placeholders** (ready for custom audio)

---

## 🚀 Next Steps

### For Users

1. Install the app on your device
2. Complete the onboarding
3. Start playing quizzes!
4. Customize settings to your preference
5. Challenge yourself with harder difficulties

### For Developers

1. Explore the codebase
2. Run the tests
3. Customize the themes
4. Add sound effects (replace MP3 placeholders)
5. Add new features (see README for ideas)
6. Submit pull requests

---

## 📞 Support

### Documentation

- **README.md** - Full project documentation
- **BUILD_SUMMARY.md** - Build & test status
- **Code Comments** - Inline documentation

### Common Questions

**Q: Can I change the number of questions?**  
A: Yes, edit `QuestionGenerator.generateQuestions()` count parameter default value

**Q: How do I add more difficulty levels?**  
A: Add entries to `Difficulty` enum in `Difficulty.kt`

**Q: Can I add more themes?**  
A: Yes, add color schemes in `Color.kt` and `Theme.kt`

**Q: Where is quiz history stored?**  
A: Room database at `/data/data/com.synergeticsciences.mathquiz/databases/math_quiz_database`

**Q: Can I export quiz results?**  
A: Currently supports share functionality. Export to CSV is a future feature.

---

## ✨ You're Ready!

The Math Quiz app is **fully built, tested, and ready to use**.

**To get started right now:**

```bash
cd "/Users/rahulgupta/Desktop/Android App/MathQuiz"
./gradlew installDebug
```

Then open "Math Quiz" on your device and start playing! 🎮

---

**Happy Quizzing! 🧮✨**
