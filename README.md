<div align="center">

<h1>Nudge</h1>

</div>

---

## Overview

Nudge brings your tasks and your habits into the same place. Plan the day with a to-do list, build routines with habits, and watch your streaks grow with analytics and home screen widgets.

Every feature is free: no subscriptions, no ads and no account. Everything stays on your phone and works offline.

Nudge is based on [Grit](https://github.com/shub39/Grit) by Shubham Gorai.

---

## ✨ Key Features

### Tasks
- **Categories:** Group tasks into your own categories.
- **Subtasks:** Break a task into smaller steps.
- **Reminders:** Get reminded when a task is due.
- **Drag to Reorder:** Put your tasks in the order you'll do them.

### Habits
- **Yes/No and Measurable Habits:** Track whether you did it, or how much, with a target.
- **Chosen Days:** Pick the days of the week each habit is for.
- **Daily Reminders:** A nudge at the time you choose.

### Progress & Analytics
- **Streaks:** See how many days in a row you've kept a habit.
- **Heat Maps & Calendar:** Every day you've done a habit, at a glance.
- **Weekly Charts & Overall Analytics:** How your week went, and how you're doing over time.

### Widgets
- **4 Home Screen Widgets:** All tasks, habit overview, habit streak and weekly chart.

### Make It Yours
- **Material 3 Expressive:** Material You colours, an AMOLED theme and custom palettes.
- **Adaptive Layouts:** Works on phones, tablets and foldables.
- **9 Languages:** English, Spanish, Portuguese (Brazil), French, German, Japanese, Korean, Simplified Chinese and Russian.

### Your Data
- **Biometric Lock:** Keep your tasks and habits behind your fingerprint or face.
- **Backup Export & Restore:** Save everything to a file and bring it back later.
- **Works Fully Offline:** No account, nothing sent to the cloud.

---

## Technical Architecture

Nudge is a Kotlin Multiplatform app, with shared core and UI modules and a thin Android app on top.

```text
Language:             Kotlin (Multiplatform)
UI Framework:         Compose Multiplatform (Material 3 Expressive)
Architecture:         MVVM
Dependency Injection: Koin
Local Database:       Room
Concurrency:          Kotlin Coroutines & Flow
Code Style:           Spotless
Min / Target SDK:     29 (Android 10) / 37
```

### Project Layout

```text
androidApp/    The Android app, with the widgets and Android-specific code
shared/ui/     Multiplatform UI: Compose screens for habits and tasks, and shared components
shared/core/   Multiplatform core: domain models, repository interfaces and business logic
desktopApp/    A desktop build, used for hot reload and testing features
```

### Tech Stack

* **Kotlin Multiplatform** - Shared code across Android and desktop.
* **Compose Multiplatform** - Declarative UI toolkit.
* **Material 3 Expressive** - The newest Material Design system, with adaptive layouts.
* **MVVM Architecture** - Separation of concerns for maintainable code.
* **Room Database** - Tasks and habits, stored on the phone.
* **Koin** - Lightweight dependency injection.
* **Kotlinx Serialization** - Backup files.
* **Glance** - Home screen widgets.
* **Coroutines & Flow** - Asynchronous programming made simple.

---

## Setup & Installation

### Prerequisites

* Android Studio (latest version recommended)
* JDK 21
* Android SDK API 29+

### Steps

1. **Clone the Repository**
```bash
git clone https://github.com/MohammadAliUstad/Nudge.git
cd Nudge
```

2. **Build & Run**
* Open the project in Android Studio
* Sync Gradle files
* Select the `androidApp` configuration and your target device/emulator
* Click Run ▶️

Or from the command line:
```bash
./gradlew :androidApp:assembleDebug
```

No backend or API keys are needed.

---

## 🤝 Contributing

Pull requests are welcome: fork the repo, make your change on a branch, and open a pull request against `main`. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first, and run `./gradlew spotlessApply` before committing.

---

## 📄 License

Nudge is free and open source software, licensed under the **GNU General Public License v3.0 or later** (`GPL-3.0-or-later`). See [`LICENSE`](LICENSE) for the full text and [`NOTICE.md`](NOTICE.md) for the copyright notice and the list of changes from Grit.

Nudge is a modified version of [Grit](https://github.com/shub39/Grit), Copyright (C) 2026 Shubham Gorai. The copyright notices at the top of the source files are Shubham Gorai's and are kept as the GPL requires.

### Name and branding

The license covers the code, not the brand. The **Nudge** name, the **Yugen Tech** name, the Nudge logo and the app icon are **not** licensed under the GPL and remain all rights reserved.

If you publish a fork, give it a different name, icon and application ID, and don't present it as an official Nudge release. See [`NOTICE.md`](NOTICE.md) for details.

### Contributing and licensing

By submitting a pull request, you agree that your contribution is licensed under GPL-3.0-or-later.

---

## 🙏 Credits

- [Grit](https://github.com/shub39/Grit), the app Nudge is built on
- [Loop Habit Tracker](https://github.com/iSoron/uhabits)
- [Compose Reorderable](https://github.com/Calvin-LL/Reorderable)
- [MaterialKolor](https://github.com/jordond/MaterialKolor)
- [ColorPicker Compose](https://github.com/skydoves/colorpicker-compose)
- [Compose Calendar](https://github.com/boguszpawlowski/ComposeCalendar)

---

## Contact

Found a bug or have an idea? [Open an issue](https://github.com/MohammadAliUstad/Nudge/issues) or [send an email](mailto:mohammadaliustad@gmail.com).

Nudge is made by [Mohammad Ali Ustad](https://github.com/MohammadAliUstad) under [Yugen Tech](https://play.google.com/store/apps/developer?id=Yugen+Tech).
