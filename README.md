<div align="center">
  <img src="app_pic/appicon.png" width="120" alt="WorkDipz Logo" />

  # WorkDipz

  **Your AI-Powered Habit Tracking & Daily Routine Companion**

  Build better habits. Track your progress. Achieve your goals.

  ![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
  ![Language](https://img.shields.io/badge/language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
  ![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
  ![Min SDK](https://img.shields.io/badge/minSdk-24-blue)
  ![License](https://img.shields.io/badge/license-See%20below-lightgrey)

</div>

---

## About

WorkDipz is a modern Android habit-tracking application built with Kotlin and Jetpack Compose, with AI-powered insights from Google's Gemini API. It helps you build and maintain positive daily routines through smart reminders, clear progress visualization, and personalized recommendations.

Whether you're aiming to exercise more, read daily, meditate, or build any other habit, WorkDipz makes it simple to track progress and stay accountable — all while keeping your data private and on-device.

---

## Features

| | |
|---|---|
|**Habit Creation & Management** | Create and customize habits with flexible reminder schedules |
|**Progress Tracking** | Visualize completion history with clear charts and statistics |
|**Smart Reminders** | Timely notifications that help you stay on track |
|**AI-Powered Insights** | Personalized recommendations powered by Gemini AI |
|**Weekly Overview** | See your entire week at a glance and spot patterns |
|**Beautiful UI** | Smooth, intuitive interface built entirely in Jetpack Compose |
|**Local-First Storage** | Your data stays on your device, powered by Room Database |

---

## Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center" width="250"><b>Home</b><br><img src="app_pic/home.jpeg" width="220" alt="Home Screen" /></td>
      <td align="center" width="250"><b>Routines</b><br><img src="app_pic/routine.jpeg" width="220" alt="Routine Screen" /></td>
      <td align="center" width="250"><b>Progress</b><br><img src="app_pic/progress.jpeg" width="220" alt="Progress Screen" /></td>
    </tr>
    <tr>
      <td align="center" colspan="3"><b>Settings & Profile</b><br><img src="app_pic/setting.jpeg" width="220" alt="Settings Screen" /></td>
    </tr>
  </table>
</div>

---

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Database:** Room (SQLite)
- **Architecture:** MVVM (Model-View-ViewModel)
- **AI Integration:** Google Gemini API
- **Notifications:** Android Notification Framework
- **Build System:** Gradle (Kotlin DSL)
- **Minimum SDK:** Android 7.0 (API 24)
- **Target SDK:** Android 15 (API 36)

---

## Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (latest version recommended)
- Android SDK 24 or higher
- JDK 11 or higher
- A Gemini API key from [Google AI Studio](https://ai.google.dev)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/WorkDipz.git
   cd WorkDipz
   ```

2. **Configure your API key**

   Create a `.env` file in the project root:
   ```bash
   GEMINI_API_KEY=your_gemini_api_key_here
   ```

3. **Update the build configuration**

   In `app/build.gradle.kts`, remove the following line from the debug build type:
   ```kotlin
   signingConfig = signingConfigs.getByName("debugConfig")
   ```

4. **Run the app**

   Open the project in Android Studio, select a device or emulator, and click **Run** (`Shift + F10`).

### Build & Run from the CLI

```bash
# Build the project
./gradlew build

# Install and run on a connected device/emulator
./gradlew installDebug

# Run unit tests
./gradlew test
```

---

## Project Structure

```
WorkDipz/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── dao/            # Database Access Objects
│   │   │   │   │   ├── database/       # Room Database
│   │   │   │   │   ├── entity/         # Data Entities
│   │   │   │   │   ├── notification/   # Notification Logic
│   │   │   │   │   └── repository/     # Data Repository
│   │   │   │   └── ui/
│   │   │   │       ├── components/     # Reusable Compose Components
│   │   │   │       ├── screens/        # App Screens
│   │   │   │       ├── theme/          # Theme & Styling
│   │   │   │       └── viewmodel/      # ViewModels
│   │   │   └── res/                    # Resources (drawables, strings, etc.)
│   │   ├── test/                       # Unit Tests
│   │   └── androidTest/                # Instrumented Tests
│   └── build.gradle.kts                # App-level build configuration
├── gradle/
│   └── libs.versions.toml              # Gradle dependencies
├── app_pic/                            # App screenshots
├── assets/                             # App assets
├── build.gradle.kts                    # Root build configuration
├── settings.gradle.kts                 # Gradle settings
└── README.md
```

---

## Architecture

WorkDipz follows the **MVVM (Model-View-ViewModel)** pattern:

- **Model** — Room database entities and the repository layer handle data management
- **View** — Jetpack Compose UI components and screens render the interface
- **ViewModel** — `WorkDipzViewModel` owns UI state and business logic

### Key Components

| Component | Responsibility |
|---|---|
| `HabitRepository` | Manages all habit-related data operations |
| `WorkDipzDatabase` | Room database for persisting habits and completions |
| `WorkDipzViewModel` | Central state management for the app |
| Screens | Compose-based UI for each app feature |

---

## Usage

### Creating a Habit
1. Tap **Add Habit** on the home screen
2. Enter the habit's name, category, and frequency
3. Set reminder times and select days of the week
4. Save

### Tracking Progress
1. Mark habits as complete from the home screen
2. Review weekly progress on the Progress screen
3. Check detailed statistics and patterns
4. Use AI-powered insights to improve consistency

### Managing Routines
1. Group related habits into custom routines
2. Follow recommended sequences
3. Track routine completion over time

---

## Testing

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Screenshot tests
./gradlew roborazzi
```

---

## Security & Privacy

- **Local storage** — All habit data is stored locally on your device
- **No cloud sync** — Your information never leaves your device
- **API key protection** — Keep your `.env` file out of version control (it should be listed in `.gitignore`)
- **Secure notifications** — Reminders are handled entirely on-device

---

## Roadmap

- [ ] Cloud synchronization
- [ ] Social features (share habits, challenges)
- [ ] Advanced analytics and insights
- [ ] Dark mode support
- [ ] Multi-language support
- [ ] Home screen widgets
- [ ] Wearable companion app

---

## Troubleshooting

<details>
<summary><b>API key not working</b></summary>

Verify the key in your `.env` file and confirm it's active in [Google AI Studio](https://ai.google.dev).
</details>

<details>
<summary><b>Build fails with sync errors</b></summary>

Run `./gradlew clean`, then rebuild the project.
</details>

<details>
<summary><b>App crashes on startup</b></summary>

Confirm all dependencies have synced correctly in Android Studio and that your `.env` file is configured.
</details>

<details>
<summary><b>Notifications aren't appearing</b></summary>

Check that the app has notification permissions enabled in your device settings.
</details>

---

## Contributing

Contributions are welcome!

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/AmazingFeature`
3. Commit your changes: `git commit -m 'Add AmazingFeature'`
4. Push to the branch: `git push origin feature/AmazingFeature`
5. Open a Pull Request

---

## License

This project was initially generated through Google AI Studio. Please refer to the [Google AI Studio Terms of Service](https://ai.google.dev) for licensing details, or add your own `LICENSE` file to define terms explicitly for this repository.

View the original app in AI Studio: [ai.studio/apps/640ad5a8-9318-4190-be01-1fdb1266cf80](https://ai.studio/apps/640ad5a8-9318-4190-be01-1fdb1266cf80)

---

## Support

For issues or questions:
1. Check the [Troubleshooting](#troubleshooting) section above
2. Review the project structure and configuration
3. Check Android Studio's Logcat for error messages
4. Consult the [Gemini API documentation](https://ai.google.dev/gemini-api/docs) for AI-related issues

---

<div align="center">
  <sub><b>Build Better Habits. One Day at a Time.</b></sub>
</div>