# StudyFlow Android

StudyFlow is a small, offline-first Android study planner built with Kotlin and Jetpack Compose. This is an isolated Android project intended to live alongside the existing `daily-list` application.

## MVP features

- Today's study plan with completion progress and completed focus minutes
- Filter tasks by subject
- Add a task with a subject and estimated duration
- Save tasks and completion state locally on the device with SharedPreferences
- Seed a short sample plan on first launch

## Open and run

Open this directory in Android Studio, allow Gradle sync, then run the `app` configuration on an Android 8.0 (API 26) or newer device/emulator. The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, and compile/target SDK 35.

## Scope

This MVP has no account, cloud sync, notifications, calendar integration, or editing/deleting existing tasks. Data stays on the device. The sample plan is only created on first launch. No APK is included.
