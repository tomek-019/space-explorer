# 🚀 Space Exploarer
> A space-exploration educational Android app that gamifies astronomy learning through mission-structured lessons, interactive quizzes, an XP reward system, and a live leaderboard.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack_Compose-BOM_2024.08-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min_SDK-26_(Android_8.0)-brightgreen?style=flat)
![Version](https://img.shields.io/badge/Version-4.2.0-orange?style=flat)
![Branch](https://img.shields.io/badge/Branch-end-blue?style=flat)

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Screenshots & Screen Catalogue](#screenshots--screen-catalogue)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Navigation Graph](#navigation-graph)
- [Data Layer & Repository Pattern](#data-layer--repository-pattern)
- [ViewModel Catalogue](#viewmodel-catalogue)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Pre-Coding Setup (Before You Start)](#pre-coding-setup-before-you-start)
- [Quick Start](#quick-start)
- [Development Roadmap](#development-roadmap)
- [Known Limitations (etap1)](#known-limitations-etap1)

---

## Overview

Space Exploarer is a native Android application built entirely in **Kotlin** with **Jetpack Compose**. It turns astronomy education into a gamified mission-based experience — users read lessons, take quizzes, earn XP, and compete on a leaderboard.

| Property | Value |
|---|---|
| Version | `4.2.0` (versionCode 1) |
| Min SDK | Android 8.0 (API 26) |
| Target SDK | Android 14 (API 34) |
| Language | Kotlin 2.0.0 |
| UI Framework | Jetpack Compose |
| Architecture | MVVM + Repository |
| Database | Room 2.6.1 (SQLite) |

---

## Features

- **Welcome** — Animated nebula glow screen with mission launch CTA
- **Browse** — Personalised greeting, XP stats, featured lesson hero card, and full lesson feed
- **Gallery** — Video + gallery of interstellar pictures
- **Lesson Detail** — Full lesson view with image, description, and quiz entry
- **Interactive Quiz** — Answer feedback (green/red), question progress indicator, score calculation
- **Quiz Results** — Pass/fail display, XP earned, retry or return to dashboard
- **Ranks / Leaderboard** — Top-3 podium (gold/silver/bronze) + full ranked list with "YOU" badge

---

## Screenshots & Screen Catalogue

| Screen | Route | ViewModel | Key Behaviour |
|---|---|---|---|
| Welcome | `welcome` | — | `InfiniteTransition` glow animation, navigates to Browse (pops self) |
| Browse | `browse` | `BrowseViewModel` | Hero lesson card + lazy lesson list |
| Gallery | `gallery` | `GalleryViewModel` | Video + gallery of interstellar pictures |
| Lesson Detail | `lesson/{lessonId}` | `LessonViewModel` | `SavedStateHandle` lessonId, shows quiz button if quiz exists |
| Quiz | `quiz/{quizId}` | `QuizViewModel` | `QuizUiState` drives all state; saves result + XP on finish |
| Quiz Result | `quiz_result/{quizId}/{score}/{total}` | `QuizResultViewModel` | Nav args only; Retry or Done actions |
| Ranks | `ranks` | `LeaderboardViewModel` | Podium top-3 + full leaderboard; current user highlighted |

---

## Mockups

We are providing link for our [figma designs](https://www.figma.com/design/5CuGJ8IjuroDkldiqBjTwb/Untitled?node-id=0-1&t=76hEgdVh9jnUtJy0-1), so you can view them with the greater details.

> **Note:** Those were our first designs, they are broader and more exquisite than what we've implemented. Currently this is an MVP version.

---

## Tech Stack

### Core Platform

| Technology | Version |
|---|---|
| Kotlin | 2.0.0 |
| Android Gradle Plugin | 8.5.2 |
| JVM Target | 17 |
| Min SDK | 26 |
| Target / Compile SDK | 34 |

### UI

| Library | Version |
|---|---|
| Jetpack Compose BOM | 2024.08.00 |
| Navigation Compose | 2.7.7 |
| Activity Compose | 1.9.1 |


### Data

| Library | Version |
|---|---|
| Room Runtime | 2.6.1 |
| Room KTX | 2.6.1 |
| Room Compiler (KSP) | 2.6.1 |
| Kotlinx Coroutines Android | 1.8.1 |



---

## Architecture

The app strictly follows **MVVM + Repository** pattern:

```
┌─────────────────────────────────────────┐
│              UI Layer                   │
│   Screen Composables (observe StateFlow)│
└────────────────┬────────────────────────┘
                 │ collectAsState()
┌────────────────▼────────────────────────┐
│           ViewModel Layer               │
│  BrowseVM / QuizVM / LeaderboardVM / ...│
│  Exposes StateFlow · calls Repository   │
└────────────────┬────────────────────────┘
                 │ suspend funs + Flow
┌────────────────▼────────────────────────┐
│          Repository Layer               │
│        CelestialRepository              │
│   Single source of truth for all DAOs  │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│            Data Layer                   │
│  Room DAOs → SQLite (celestial_viewport)│
└─────────────────────────────────────────┘
          
```

---

## Navigation Graph

Below is the app's navigation flow. All routes are defined as sealed subclasses of `Screen`, preventing string typos at call sites. Arguments are typed (`NavType.IntType`) and extracted via `SavedStateHandle` in ViewModels.

```
                        ┌─────────────┐
                        │   Welcome   │ ◄─── App Launch
                        │  (no VM)    │
                        └──────┬──────┘
                               │ navigates (pops self)
                        ┌──────▼──────┐
                   ┌────┤   Browse    │◄───────┐
                   │    │  (ViewModel)│        │
                   │    └──────┬──────┘        │
                   │           │               │
         ┌─────────┼───────────┼───────────────┘
         │         │           │
         │    ┌────▼─┐    ┌────▼────────┐
         │    │Gallery│    │ Lesson      │
         │    │(ViewModel) │ /{lessonId} │
         │    └────────┘    │ (ViewModel)│
         │                  └────┬───────┘
         │                       │
         │                  ┌────▼──────┐
         │                  │   Quiz    │
         │                  │ /{quizId} │
         │                  │ (ViewModel)│
         │                  └────┬──────┘
         │                       │
         │                  ┌────▼────────────┐
         │                  │ Quiz Result    │
         │                  │ /{quizId}/     │
         │                  │ {score}/{total}│
         │                  │ (ViewModel)    │
         │                  └────┬───────────┘
         │                       │
         │                  ┌────▼─┐
         └──────────────────┤Browse│
                            └──────┘
                               ▲
                               │
                          ┌────┴───────┐
                          │  Ranks     │
                          │ (ViewModel)│
                          └────────────┘
```

##  ViewModels
 
Each main screen has its dedicated ViewModel that manages its state and talks to `SpaceRepository` for anything it needs from Room.
 
* **`BrowseViewModel`** — used on the **Browse** screen (`BrowseScreen`). Manages the list of available missions (lessons), reacting to changes in their completion status within the database. It exposes the lesson list as a `StateFlow<List<Lesson>>` sourced directly from the `lessons` table, and provides `toggleCompleted()` so checking off a lesson flips `isCompleted` in the database — the list re-sorts itself automatically since the underlying query returns a `Flow`.
* **`LessonViewModel`** — used on the **Lesson Detail** screen (`LessonDetailScreen`). Provides detailed information about the selected lesson and its associated quiz based on the provided ID. Given a `lessonId`, `loadLesson(id)` fetches the matching `Lesson` plus its linked `Quiz` and bundles both into a single `LessonUiState`, which is how the screen knows whether to show a "Start Quiz" button.
* **`QuizViewModel`** — used on the **Quiz** screen (`QuizScreen`). Handles the state of the interactive quiz—tracks the current question, verifies answers, and calculates the final score. Given a `quizId`, it loads the quiz and its `QuizQuestion` list, then tracks the whole session in-memory via `QuizUiState` (current question index, selected option, collected answers). Scoring happens client-side once the last question is answered — no database write occurs in this ViewModel.
* **`QuizResultViewModel`** — used on the **Quiz Result** screen (`QuizResultScreen`). Prepares the data to be displayed after completing the test, informing about success or the need for a retake. It takes the username typed in on that screen along with the `quizId`/`score` passed from Quiz, finds-or-creates the matching row in `users`, then inserts the result into `quiz_results`. A `saved` flag flips once that succeeds, which is what triggers navigation to the leaderboard.
* **`LeaderboardViewModel`** — used on the **Leaderboard / Ranks** screen (`LeaderboardScreen`). Prepares ranking data, aggregating user scores into a clear leaderboard. It exposes the top 10 scores as a `StateFlow<List<LeaderboardItem>>`, backed by a query that joins `quiz_results` with `users` and `quizzes` to attach the username and quiz title to each score.
* **`GalleryViewModel`** — used on the **Gallery** screen (`GalleryScreen`). Responsible for providing multimedia resources (images and videos) to the gallery section. It doesn't touch the database at all — it holds a hard-coded list of NASA image URLs plus an `isPlaying` flag for video state, exposed as `GalleryUiState`.
> Welcome has no ViewModel — it's a static animated composable that navigates straight to Browse.
 

---

## Project Structure

```
CelestialViewport/
├── app/
│   ├── build.gradle.kts                   ← app-level deps & plugins
│   └── src/main/
│       ├── AndroidManifest.xml            ← INTERNET permission, app class, activity
│       └── java/com/celestial/viewport/
│           ├── CelestialApp.kt            ← @HiltAndroidApp
│           ├── MainActivity.kt            ← @AndroidEntryPoint · AppNavHost
│           ├── data/
│           │   ├── entity/Entities.kt     ← Room @Entity: User, Lesson, Quiz, QuizQuestion, QuizResult
│           │   ├── dao/Daos.kt            ← @Dao interfaces (Flow-returning queries)
│           │   ├── database/
│           │   │   └── CelestialDatabase.kt  ← Singleton DB + SeedCallback
│           │   └── repository/
│           │       └── CelestialRepository.kt ← @Singleton, aggregates all DAOs
│           ├── di/
│           │   └── DatabaseModule.kt      ← @Module @InstallIn(SingletonComponent)
│           ├── ui/
│           │   ├── Navigation.kt          ← sealed Screen hierarchy
│           │   ├── components/
│           │   │   └── SharedComponents.kt  ← TopBar, BottomNav, GlassCard, CosmicButton, StatChip
│           │   ├── screens/
│           │   │   ├── WelcomeScreen.kt
│           │   │   ├── BrowseScreen.kt
│           │   │   ├── GalleryScreen.kt
│           │   │   ├── LessonDetailScreen.kt
│           │   │   ├── QuizScreen.kt
│           │   │   ├── QuizResultScreen.kt
│           │   │   └── RanksScreen.kt
│           │   └── theme/
│           │       ├── Color.kt           ← Cosmic palette (Primary cyan, Secondary purple, Tertiary gold)
│           │       ├── Theme.kt           ← CelestialTheme (darkColorScheme)
│           │       └── Type.kt            ← Space Grotesk typography
│           └── viewmodel/
│               ├── BrowseViewModel.kt
│               ├── GalleryViewModel.kt
│               ├── LessonViewModel.kt
│               ├── QuizViewModel.kt
│               ├── QuizResultViewModel.kt
│               ├── LeaderboardViewModel.kt
│               └── AppViewModel.kt
├── gradle/
│   └── libs.versions.toml                 ← Central version catalogue
└── build.gradle.kts                       ← Root build (plugin declarations)
```

---

## Database Design

Room database: **`celestial_viewport.db`** — 5 tables with FK constraints and CASCADE delete.

```
user ──────────────────────────────────────────┐
  id (PK)                                      │
  username                                     │
  xpTotal                                      │
  rank                                         │
                                               │ FK
lessons ──────────────────┐                    │
  id (PK)                 │                    │
  title                   │                    │
  description             │ FK                 │
  imageUrl                │                    │
  category                │                    │
  missionNumber           ▼                    │
                       quizzes                 │
                         id (PK)               │
                         lessonId (FK)         │
                         title            quiz_results
                         passingScore       id (PK)
                         points    ◄────── userId (FK) ──► user
                              │            quizId (FK) ──► quizzes
                              │ FK          score
                              ▼
                       quiz_questions
                         id (PK)
                         quizId (FK)
                         questionText
                         options (JSON → List<String> via Gson TypeConverter)
                         correctOption
```

### Tables ↔ Screens

| Table           | Used on                                | How                                                                                          |
| --------------- | --------------------------------------- | --------------------------------------------------------------------------------------------- |
| `lessons`       | Browse, Lesson Detail                   | Browse reads the full list and toggles `isCompleted`; Lesson Detail reads one row by `id`     |
| `quizzes`       | Lesson Detail, Quiz                     | Lesson Detail looks up the quiz tied to a lesson; Quiz reads the quiz row by `id`             |
| `quiz_questions`| Quiz                                    | Quiz reads every question for the loaded `quizId`                                             |
| `quiz_results`  | Quiz Result (write), Leaderboard (read) | Quiz Result inserts a row after grading; Leaderboard joins it with `users`/`quizzes` for top-10|
| `users`         | Quiz Result (write/lookup), Leaderboard (read) | Quiz Result finds-or-creates a user by username; Leaderboard only reads it via the join |



### Seed Data (auto-inserted on first launch)

- **7 users** — 1 local player + 6 leaderboard rivals with varying XP and ranks
- **5 lessons** — Saturn, Mars, Black Holes, Stars Life Cycle, Dark Matter (Wikipedia images)
- **5 quizzes** — one per lesson with passing thresholds (60–80%) and XP rewards (500–1000)
- **10 quiz questions** — 5 for Saturn, 5 for Mars (remaining lessons seeded in etap3)

---

## Pre-Coding Setup (Before You Start)

Complete these steps **before writing any application code**.

### 1. Install Android Studio

Download **Android Studio Hedgehog (2023.1.1)** or later from [developer.android.com/studio](https://developer.android.com/studio). During setup install the Android SDK, AVD tools, and default SDK packages.

### 2. Install SDK Components

Open **SDK Manager** and install:

- Android SDK Platform **34** (compile target)
- Android SDK Platform **26** (min SDK — for emulator testing)
- Android SDK Build-Tools **34.0.0**
- Android Emulator + HAXM (or equivalent accelerator for your OS)

### 3. Configure JDK 17

The project targets JVM 17. In Android Studio go to **File → Project Structure → SDK Location** and confirm JDK 17 is selected (bundled with Hedgehog+). Both `build.gradle.kts` files must contain:

```kotlin
compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlinOptions { jvmTarget = "17" }
```

### 4. Install Git

Install Git 2.40+ from [git-scm.com](https://git-scm.com), configure your identity, then clone and checkout the branch:

```bash
git clone https://github.com/tomek-019/space-explorer.git
cd space-explorer
```

### 5. Sync Gradle

Open the `CelestialViewport/` subfolder as the project root in Android Studio, then:

```
File → Sync Project with Gradle Files
```

Wait for all dependencies to download. Confirm zero errors in the Build output panel.

> **Note:** All dependency versions are managed centrally in `gradle/libs.versions.toml`. Never hard-code version strings in `build.gradle.kts`.

### 6. Verify KSP

Room and Hilt both require KSP (not KAPT). Confirm the plugin is applied in `app/build.gradle.kts`:

```kotlin
alias(libs.plugins.ksp)
```

Never mix KSP and KAPT in the same module.

### 7. Verify Hilt Application Class

`CelestialApp` must be annotated `@HiltAndroidApp` and registered in `AndroidManifest.xml` under `android:name=".CelestialApp"`. Without this, Hilt throws a runtime exception on launch.

### 8. Verify INTERNET Permission

Lesson images load from Wikipedia CDN via Coil. Confirm this is in `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### 9. Create an AVD

In **Device Manager** create a virtual device:

- **Device:** Pixel 6 (or similar)
- **System Image:** API 34
- **RAM:** 2 GB minimum for smooth Compose rendering

### 10. Review the Design System

Before writing any UI, read `Color.kt` and `Type.kt` to internalise the design tokens:

| Token | Hex | Usage |
|---|---|---|
| `Primary` | `#81ECFF` | Cyan — interactive elements, XP values, highlights |
| `Secondary` | `#CB7BFF` | Purple — category labels, secondary actions |
| `Tertiary` | `#FFB151` | Gold — leaderboard podium, rank badges |
| `Background` | `#0C0E12` | Near-black — all screen backgrounds |
| `GlassPanel` | `#6622262B` | Semi-transparent dark (glass-morphism cards) |
| `OnSurface` | `#F8F9FE` | Primary text |
| `OnSurfaceVariant` | `#A9ABB0` | Muted / secondary text |

---

## Quick Start

```bash
# 1. Clone
git clone https://github.com/tomek-019/space-explorer.git
cd space-explorer

# 2. Open CelestialViewport/ as project root in Android Studio

# 3. Sync Gradle (File → Sync Project with Gradle Files)

# 4. Create AVD (Pixel 6, API 34) in Device Manager

# 5. Run
# Press Shift+F10 — the app installs, launches, and seeds the DB automatically

# 6. Tap "START MISSION" on the Welcome screen
```

> **Resetting data:** The `SeedCallback` runs only on the first database creation (`onCreate`). To reset all data, uninstall and reinstall the app.

---

## Development Roadmap

### ✅ etap1 — Foundation (complete)

- [x] Project scaffold with version catalogue and all plugins
- [x] Design system (Color, Type, Theme)
- [x] Full Room data layer (5 entities, 5 DAOs, repository, DI module)
- [x] Database seeding on first launch
- [x] Sealed `Screen` navigation with typed arguments
- [x] Shared component library (TopBar, BottomNav, GlassCard, CosmicButton, StatChip)
- [x] All screens implemented and connected
- [x] Quiz engine with answer feedback and XP persistence
- [x] ViewModel layer for all screens

### 🔄 etap2 — Persistence & State (planned)

- [ ] `CompletedLesson` junction table to replace hard-coded completion status
- [ ] `DataStore Preferences` for storing current user ID (replace hard-coded `id=1`)
- [ ] Username entry flow on first launch
- [ ] Best-score display on Lesson Detail screen
- [ ] Quiz retry logic that clears `QuizUiState` properly

### 📋 etap3 — Enrichment (planned)

- [ ] Expand to 20+ lessons across 5 categories
- [ ] Category filter chips on Browse screen
- [ ] Progress ring chart on Browse
- [ ] Seed quiz questions for all 5 existing lessons
- [ ] Room database migration strategy (version 2)

### 🎨 etap4 — Polish & Release (planned)

- [ ] Enter/exit screen transitions (`AnimatedContent`)
- [ ] Full accessibility audit (content descriptions, contrast, touch targets)
- [ ] ProGuard / R8 minification in release build
- [ ] Unit tests for `QuizViewModel` (score calculation, state transitions)
- [ ] Room DAO integration tests
- [ ] Play Store listing assets and signed release APK

---

## Known Limitations (etap1)

| Area | Current Behaviour | Planned Fix |
|---|---|---|
| Mission completion | First 2 lessons always show as DONE (hard-coded) | etap2: `CompletedLesson` table |
| User identity | Local user is always `id=1` with seeded username | etap2: DataStore + name entry flow |
| Quiz seeding | Only Saturn and Mars have questions; others are empty | etap3: full question seeding |
| Challenge a Friend | Button is UI-only, no backend | Future phase |
| Rank update cadence | Footer says "24 hours" but updates are instant (local DB) | Future phase: backend sync |
| Image caching | Default Coil in-memory/disk cache; no offline-first strategy | etap3: explicit `DiskCache` config |
| DB migrations | `exportSchema = false`; no migration scripts defined | etap3: add before v2 |

---

## License

This project is for educational purposes. See `LICENSE` for details.
