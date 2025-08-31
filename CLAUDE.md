# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Photo Backup App** - A sophisticated Android application for backing up phone photos to Windows/SMB network shares. Built with Kotlin, Jetpack Compose, and modern Android architecture components.

## Key Features

- **Multiple Backup Destinations**: Add and manage multiple SMB/Windows network share destinations
- **Automatic Photo Discovery**: Scans device for all photos (2000+ photos supported)
- **Background Backup**: Uses WorkManager for reliable background uploads with foreground service
- **Progress Tracking**: Real-time progress notifications and UI updates
- **Wake Lock Support**: Keeps device awake during backup operations
- **Guest Access**: Supports both authenticated and guest SMB connections
- **Material3 Design**: Beautiful purple-themed UI with custom app icon and splash screen

## Build Commands

```bash
# Build the application
./gradlew build

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Clean build files
./gradlew clean

# Run unit tests
./gradlew test

# Run instrumented tests (requires emulator or device)
./gradlew connectedAndroidTest

# Install app on connected device/emulator
./gradlew installDebug
```

## Project Structure

- **app/**: Main application module
  - `src/main/java/com/example/myapplication/`:
    - `MainActivity.kt`: Entry point with splash screen and permissions handling
    - `PhotoBackupApplication.kt`: Hilt application class with WorkManager config
    - `data/`: Data layer
      - `model/`: Data models (BackupDestination, PhotoItem, BackupStatus)
      - `database/`: Room database and DAOs
      - `repository/`: Repository pattern implementation
    - `di/`: Dependency injection modules (Hilt)
    - `service/`: Business logic services
      - `MediaService.kt`: Photo discovery from device storage
      - `SmbService.kt`: SMB/CIFS network operations
    - `ui/`: Presentation layer
      - `screen/`: Compose UI screens (HomeScreen, AddEditDestinationScreen)
      - `viewmodel/`: ViewModels for screens
      - `navigation/`: Navigation setup
      - `theme/`: Material3 theme configuration
    - `worker/`: Background workers
      - `BackupWorker.kt`: Handles photo backup operations
  - `src/main/res/`: Android resources
    - `drawable/`: Vector icons and splash logo
    - `mipmap-*/`: App launcher icons
    - `values/`: Colors, strings, themes

## Key Configuration

- **Namespace**: `com.example.myapplication`
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36 (Android 14+)
- **Compile SDK**: 36
- **Java Version**: 11
- **Kotlin JVM Target**: 11

## Technology Stack

### Core
- **UI Framework**: Jetpack Compose with Material3
- **Architecture**: MVVM with Repository pattern
- **Dependency Injection**: Hilt
- **Build System**: Gradle with Kotlin DSL

### Key Libraries
- **Database**: Room
- **Background Processing**: WorkManager
- **Navigation**: Navigation Compose
- **Permissions**: Accompanist Permissions
- **SMB/Network**: jcifs-ng (SMB/CIFS protocol)
- **Image Loading**: Coil
- **Preferences**: DataStore
- **Splash Screen**: Core SplashScreen API

### Testing
- **Unit Tests**: JUnit
- **UI Tests**: Espresso & Compose UI Testing

## Architecture Details

### Data Flow
1. **Room Database** → Stores backup destinations persistently
2. **Repository** → Single source of truth for data
3. **ViewModels** → Manages UI state and business logic
4. **Compose UI** → Reactive UI updates based on state

### Background Backup Process
1. **WorkManager** → Schedules and manages backup tasks
2. **BackupWorker** → Runs as foreground service (Android 14+ compliant)
3. **MediaService** → Discovers photos using MediaStore API
4. **SmbService** → Uploads photos to SMB shares with progress tracking

### Key Features Implementation
- **Permissions**: Handles READ_MEDIA_IMAGES (Android 13+) and READ_EXTERNAL_STORAGE (older)
- **Wake Lock**: Keeps CPU and screen active during backup
- **Foreground Service**: Uses DATA_SYNC type for Android 14+ compliance
- **Adaptive Icons**: Supports modern Android icon requirements

## Important Notes

- App requires photo permissions to function
- SMB connections support both authenticated and guest access
- Backup continues even if app is backgrounded (foreground service)
- Progress persists across app restarts via WorkManager
- Supports large photo libraries (tested with 2000+ photos)
- Custom purple theme with cloud/photo iconography