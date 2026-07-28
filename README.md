# 💪 RepRadar — Track every rep, every set, every gain.

**RepRadar** is an all-in-one Android fitness companion that lets users log
workouts, track progress, and maintain a healthy work-life balance. Built as a
course project for **CS346 (Software Engineering)** at the University of Waterloo.

> Tagline: *Track every rep, every set, every gain.*

---

## ✨ Features

| Area | What it does |
|------|--------------|
| 🏋️ **Workout Tracking** | Log exercises, sets, reps, and weights in real time during a session. |
| 📊 **Analytics** | Visualise training volume, frequency, and personal records over time. |
| 📅 **Calendar** | See your training history at a glance and stay accountable. |
| 📈 **Progress** | Track body-weight / lift PRs and 1-rep-max estimates. |
| 📷 **Camera / Form Checks** | In-app camera (CameraX) to record form-check clips. |
| 👤 **Auth & Profile** | Email + Google sign-in (Firebase Auth), editable profile, change password. |
| 🔔 **Notifications** | Workout reminders via local notifications. |
| 🌐 **Multi-language** | Localised UI via `LanguageHelper`. |
| ☁️ **Cloud Sync** | Workouts and progress are persisted to Firestore (per-user, secure). |

---

## 🛠 Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM with `ViewModel` + `StateFlow`
- **Dependency Injection:** Koin
- **Navigation:** Navigation for Compose
- **Backend:** Firebase
  - **Authentication** (email/password + Google)
  - **Cloud Firestore** (workout & progress data)
  - **Storage** (form-check media)
  - **Analytics**
- **Camera:** CameraX (core, camera2, video, view, extensions)
- **Image loading:** Coil for Compose
- **Min SDK 24 / Target SDK 34** (Android 7.0+)

---

## 📱 Screenshots

| Home | Calendar | Add Task |
|------|----------|----------|
| ![Home](screenshots/home.png) | ![Calendar](screenshots/calendar.png) | ![Add Task](screenshots/add_task.png) |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (Hedgehog or newer)
- JDK 8+
- An Android device or emulator running API 24+

### Build & Run
```bash
# 1. Clone
git clone https://github.com/AnsonCheung1020/RepRadar.git
cd RepRadar

# 2. Open in Android Studio, let Gradle sync

# 3. Run on a device/emulator (▶️ Run 'app')
```

> The included `app/google-services.json` wires the app to the shared Firebase
> project (`repreader-cs346`). Data is isolated per authenticated user via
> Firestore security rules.

### Pre-built APKs
Can't build from source? Grab a ready-to-install debug APK from the
[`Releases/`](Releases) folder (e.g. `app-debug_1.0.4.apk`) and sideload it onto
an Android device.

---

## 🧩 Project Structure

```
app/src/main/java/com/example/repradar/
├── MainActivity.kt            # Single-activity host for Compose nav graph
├── MyApp.kt                   # Application class — starts Koin DI
├── auth/                      # Login, Register, Forgot-password, Auth state
├── navigation/                # NavRoutes + bottom-nav items
├── model/                     # Domain models (e.g. GymRecord)
├── repository/                # FirestoreRepository — data access layer
├── profile/                   # ProfileViewModel + ProfileManager
├── settings/                  # UserSettings + SettingsViewModel
├── notifications/             # Local notification helper
├── util/                      # LanguageHelper + misc utilities
└── ui/                        # Compose screens + theme + components
    ├── theme/                 # Color, Type, Theme
    ├── profile/               # Edit profile, change password
    ├── AnalyticsScreen.kt
    ├── TrackingScreen.kt
    ├── Progress.kt
    └── ...
```

---

## 🧪 Testing

- **Unit tests:** `app/src/test/` — ViewModel logic (`TodoViewModelTest`), repository/database tests, run with `./gradlew test`.
- **Instrumented tests:** `app/src/main/androidTest/` — UI/instrumentation tests run on a device/emulator via `./gradlew connectedAndroidTest`.

---

## 👥 Team

**Team 18 — CS346, University of Waterloo**

| Member | Email |
|--------|-------|
| Arya BIGLARI | a2biglar@uwaterloo.ca |
| Tsz Cheuk YUEN | tc2yuen@uwaterloo.ca |
| Tsz Shun CHEUNG | ts3cheun@uwaterloo.ca |

---

## 📚 Documentation

Course deliverables (hosted on the original GitLab wiki):

- [Getting Started](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/wikis/Getting-Started)
- [Project Proposal](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/wikis/Project-Proposal)
- [Design Proposal](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/wikis/Design-Proposal)
- [User Documentation](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/wikis/User-documentation)
- [Design Diagrams](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/wikis/Design-Diagrams)
- [Team Contract](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/wikis/Team-Contract)
- [Meeting Minutes](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/wikis/Meeting-Minutes)

---

## 📦 Releases

Versioned debug APKs are stored under [`Releases/`](Releases). See the original
[GitLab releases page](https://git.uwaterloo.ca/tc2yuen/cs346-project/-/releases)
for release notes.

---

## 📄 License

Course project for academic purposes at the University of Waterloo. All rights
reserved by the team members.