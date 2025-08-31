# 📱 Photo Backup - Android SMB Photo Backup App

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" alt="Photo Backup Icon" width="120" height="120">
</p>

<p align="center">
  <b>Automatically backup your Android photos to Windows/SMB network shares</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-7.0%2B-green" alt="Android 7.0+">
  <img src="https://img.shields.io/badge/Kotlin-1.9-purple" alt="Kotlin">
  <img src="https://img.shields.io/badge/Compose-Material3-blue" alt="Compose">
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT License">
</p>

## ✨ Features

### 📸 Smart Photo Management
- **Automatic Discovery** - Finds all photos on your device instantly
- **Incremental Backup** - Only backs up new photos since last backup
- **Large Library Support** - Tested with 2000+ photos
- **Progress Tracking** - Real-time upload progress for each photo

### 🌐 Network Storage
- **SMB/CIFS Support** - Compatible with Windows shares and NAS devices
- **Multiple Destinations** - Add unlimited backup locations
- **Guest Access** - Supports both authenticated and anonymous connections
- **Connection Testing** - Verify credentials before saving

### 🎨 Modern Design
- **Material You** - Beautiful Material3 design with purple theme
- **Dark Mode Ready** - Adapts to system theme
- **Custom Icons** - Professional cloud backup iconography
- **Smooth Animations** - Delightful user experience

### 🔋 Background Operations
- **Foreground Service** - Reliable backup even when app is closed
- **Wake Lock** - Prevents phone from sleeping during backup
- **Cancel Support** - Stop backup anytime
- **Notifications** - Track progress from notification shade

## 📲 Screenshots

<table>
  <tr>
    <td><b>Home Screen</b></td>
    <td><b>Add Destination</b></td>
    <td><b>Backup Progress</b></td>
  </tr>
  <tr>
    <td>View and manage all backup destinations</td>
    <td>Easy SMB share configuration</td>
    <td>Real-time backup progress</td>
  </tr>
</table>

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest version)
- Android device or emulator running Android 7.0+ (API 24+)
- Windows PC or NAS with SMB shares enabled

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/Jeff31UK/AndroidPhotoBackup.git
cd AndroidPhotoBackup
```

2. **Open in Android Studio**
```bash
studio .
```

3. **Build and run**
```bash
./gradlew assembleDebug
./gradlew installDebug
```

### Setting Up SMB Share

#### Windows 10/11:
1. Right-click folder → Properties → Sharing → Advanced Sharing
2. Check "Share this folder"
3. Set share name (e.g., "Photos")
4. Click Permissions → Allow "Full Control" for your user
5. Note your PC's IP address: `ipconfig` in Command Prompt

#### Network Configuration:
- **Server Address**: Your PC's IP (e.g., 192.168.1.100)
- **Share Name**: The folder share name
- **Username**: Your Windows username (optional for guest)
- **Password**: Your Windows password (optional for guest)
- **Domain**: Leave empty for local accounts

## 📱 Usage

1. **Grant Permissions**
   - Allow photo/media access when prompted
   - Enable notifications for progress updates

2. **Add Backup Destination**
   - Tap the "+" button
   - Enter your SMB share details
   - Test connection to verify
   - Save destination

3. **Start Backup**
   - Tap "Backup Now" on any destination
   - Monitor progress in app or notifications
   - Phone stays awake automatically

4. **Manage Destinations**
   - Set default destination with star icon
   - Edit or delete via menu
   - View last backup time

## 🏗️ Architecture

### Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material3
- **Architecture**: MVVM + Repository Pattern
- **DI**: Hilt
- **Database**: Room
- **Background**: WorkManager
- **Networking**: jcifs-ng (SMB/CIFS)
- **Permissions**: Accompanist

### Project Structure
```
app/src/main/
├── java/com/example/myapplication/
│   ├── data/               # Data layer
│   │   ├── model/          # Data models
│   │   ├── database/       # Room database
│   │   └── repository/     # Repository pattern
│   ├── di/                 # Dependency injection
│   ├── service/            # Business logic
│   ├── ui/                 # Presentation layer
│   │   ├── screen/         # Compose screens
│   │   ├── viewmodel/      # ViewModels
│   │   └── navigation/     # Navigation setup
│   └── worker/             # Background workers
└── res/                    # Resources
    ├── drawable/           # Vector graphics
    └── values/             # Colors, strings, themes
```

## 🔧 Configuration

### Minimum Requirements
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36 (Android 14)
- **Compile SDK**: 36
- **Kotlin**: 2.0.21
- **Gradle**: 8.13

### Key Dependencies
```kotlin
// Compose
implementation(platform("androidx.compose:compose-bom:2024.09.00"))
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")

// Architecture
implementation("androidx.room:room-runtime:2.6.0")
implementation("androidx.work:work-runtime-ktx:2.9.0")
implementation("com.google.dagger:hilt-android:2.48")

// Networking
implementation("eu.agno3.jcifs:jcifs-ng:2.1.3")
```

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose)
- SMB support via [jcifs-ng](https://github.com/AgNO3/jcifs-ng)
- Icons and design inspired by Material Design
- Created with assistance from [Claude Code](https://claude.ai/code)

## 📞 Support

For issues, questions, or suggestions:
- Open an [Issue](https://github.com/Jeff31UK/AndroidPhotoBackup/issues)
- Check [Discussions](https://github.com/Jeff31UK/AndroidPhotoBackup/discussions)

## 🚦 Status

- ✅ Core functionality complete
- ✅ Android 14+ compatible
- ✅ Production ready
- 🔄 Active development

---

<p align="center">Made with ❤️ for Android photography enthusiasts</p>