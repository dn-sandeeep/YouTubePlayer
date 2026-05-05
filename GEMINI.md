# YouTube Android Project

This is a modern Android application developed with Kotlin and Jetpack Compose, likely intended as a YouTube-like interface or client.

## Project Overview

- **Core Technologies:** Kotlin, Jetpack Compose, Material Design 3.
- **Architecture:** Standard Android project structure with a single `app` module.
- **Minimum SDK:** 26 (Android 8.0)
- **Target SDK:** 36 (Android 15+)
- **Build System:** Gradle with Kotlin DSL and Version Catalogs.

## Tech Stack

- **Language:** Kotlin 2.2.10
- **UI Framework:** Jetpack Compose (using Kotlin Compose Compiler plugin)
- **Design System:** Material 3 with Dynamic Color support (Android 12+).
- **Dependency Management:** Gradle Version Catalog (`gradle/libs.versions.toml`).
- **Gradle Version:** 9.4.1 (inferred from `.gradle` directory)
- **Android Gradle Plugin (AGP):** 9.2.0

## Building and Running

The project uses the standard Gradle Wrapper for builds and lifecycle management.

- **Build Project:**
  ```bash
  ./gradlew assembleDebug
  ```
- **Install and Run:**
  ```bash
  ./gradlew installDebug
  ```
- **Run Unit Tests:**
  ```bash
  ./gradlew test
  ```
- **Run Instrumentation Tests:**
  ```bash
  ./gradlew connectedAndroidTest
  ```
- **Run Linting:**
  ```bash
  ./gradlew lint
  ```

## YouTube Player Harness

To verify the YouTube player functionality via ADB:

1.  **Build and Install:**
    ```bash
    ./gradlew installDebug
    ```
2.  **Launch Application:**
    ```bash
    adb shell am start -n com.sandeep.youtube/.MainActivity
    ```
3.  **Verify Ready State (Wait for "STATUS:Ready"):**
    ```bash
    adb logcat -d | Select-String "YouTubeJS"
    ```
4.  **Execute the "Double-Handshake" Playback Sequence:**
    ```bash
    # Step 1: Tap the center of the screen (Initial gesture)
    adb shell input tap 360 400
    
    # Step 2: Tap the "Play" button in the bottom overlay
    adb shell input tap 517 1360
    
    # Step 3: Final confirmation tap on the center
    adb shell input tap 360 400
    ```
5.  **Confirm Success:**
    ```bash
    # Look for "playVideo() called" and "STATUS:Playing"
    adb logcat -d | Select-String "STATUS:Ready|STATUS:Playing"
    ```

## Development Conventions

- **UI Development:** Use Jetpack Compose for all new UI components.
- **Theming:** Follow Material 3 guidelines. The project theme is defined in `com.sandeep.youtube.ui.theme.YouTubeTheme`.
- **Edge-to-Edge:** New activities should call `enableEdgeToEdge()` to support modern Android display standards.
- **Dependencies:** All dependencies must be declared in `gradle/libs.versions.toml` and referenced using `alias(libs.plugins...)` or `libs.libraries...`.
- **Java Compatibility:** The project is configured for Java 11 compatibility.

## Key Directories

- `app/src/main/java/com/sandeep/youtube/`: Root source package.
- `app/src/main/java/com/sandeep/youtube/ui/theme/`: UI theme and styling definitions.
- `gradle/libs.versions.toml`: Centralized dependency and version management.
