# Workdipz

Workdipz is an Android productivity and habit-tracking app built with Kotlin, Jetpack Compose, and Room. It helps users plan tasks, manage routines, track sleep, review streaks, and stay focused through a calm, timeline-based experience.

[![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4)](https://developer.android.com/compose)
[![Room](https://img.shields.io/badge/Room-Database-00ACC1)](https://developer.android.com/jetpack/androidx/releases/room)
[![Firebase AI](https://img.shields.io/badge/Firebase-AI-orange?logo=firebase)](https://firebase.google.com/)
[![Gradle](https://img.shields.io/badge/Gradle-Build-02303A?logo=gradle)](https://gradle.org/)

## Features

- Inbox-style task management with recurring task support
- Timeline and calendar-based planning views
- Productivity reporting and progress insights
- Sleep logging and streak tracking
- Home-screen widget support for streak visibility
- Light/dark theme support and customizable settings
- Local persistence with Room and optional Gemini-powered AI integrations

## Quickstart

### Prerequisites

- Android Studio (latest stable version recommended)
- JDK 11+ installed and configured for Android development

### Local setup

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd workdipz
   ```
2. Copy the example environment file to a local configuration file:
   ```bash
   cp .env.example .env
   ```
   On Windows PowerShell:
   ```powershell
   Copy-Item .env.example .env
   ```
3. Open the value of `GEMINI_API_KEY` in `.env` with your own API key.
4. Open the project in Android Studio and let Gradle sync.
5. Run the app on an emulator or physical device.

## Project structure

```text
app/
  src/
    main/
      java/com/example/
        data/            # Models, repositories, Room DAOs, streak logic
        ui/              # Compose screens, theme, widgets, view models
      res/              # Android resources, drawables, layouts, values
build.gradle.kts      # Root Gradle configuration
settings.gradle.kts   # Project modules
```

## Contributing

Contributions are welcome. If you would like to improve the app, open an issue or submit a pull request with a clear description of the change.

## License

This project is licensed under the MIT License. See the LICENSE file for details.
