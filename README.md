# 🚀 Celestial Viewport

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

Celestial Viewport is a native Android application built entirely in **Kotlin** with **Jetpack Compose**. It turns astronomy education into a gamified mission-based experience — users read lessons, take quizzes, earn XP, and compete on a leaderboard.

| Property | Value |
|---|---|
| Package ID | `com.celestial.viewport` |
| Version | `4.2.0` (versionCode 1) |
| Min SDK | Android 8.0 (API 26) |
| Target SDK | Android 14 (API 34) |
| Language | Kotlin 2.0.0 |
| UI Framework | Jetpack Compose |
| Architecture | MVVM + Repository + Hilt DI |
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
| Material 3 | BOM-managed |
| Navigation Compose | 2.7.7 |
| Activity Compose | 1.9.1 |
| Material Icons Extended | BOM-managed |

### Architecture & DI

| Library | Version |
|---|---|
| Hilt Android | 2.51.1 |
| Hilt Navigation Compose | 1.2.0 |
| Lifecycle ViewModel Compose | 2.8.4 |
| Lifecycle Runtime KTX | 2.8.4 |

### Data

| Library | Version |
|---|---|
| Room Runtime | 2.6.1 |
| Room KTX | 2.6.1 |
| Room Compiler (KSP) | 2.6.1 |
| Kotlinx Coroutines Android | 1.8.1 |
| Gson | 2.10.1 |

### Media & Other

| Library | Version |
|---|---|
| Coil Compose | 2.6.0 |
| KSP | 2.0.0-1.0.21 |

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
             ▲
             │ @Provides via Hilt
┌───────────┴─────────────────────────────┐
│          DI Layer (Hilt)                │
│  DatabaseModule · SingletonComponent    │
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

**Navigation Details:**

```kotlin
sealed class Screen(val route: String) {
    object Welcome      : Screen("welcome")
    object Browse       : Screen("browse")
    object Gallery      : Screen("gallery")
    object Ranks        : Screen("ranks")
    
    object LessonDetail : Screen("lesson/{lessonId}") {
        fun createRoute(id: Int) = "lesson/$id"
    }
    object Quiz         : Screen("quiz/{quizId}") {
        fun createRoute(id: Int) = "quiz/$id"
    }
    object QuizResult   : Screen("quiz_result/{quizId}/{score}/{total}") {
        fun createRoute(quizId: Int, score: Int, total: Int) = "quiz_result/$quizId/$score/$total"
    }
}
```

**Key Points:**
- **Welcome** → automatic navigation to **Browse** (pops itself from back stack)
- **Browse** → entry point for all major user flows
- **Browse** ↔ **Gallery** — tab-like navigation
- **Browse** → **Lesson Detail** → **Quiz** → **Quiz Result** → **Browse** (main lesson flow)
- **Browse** → **Ranks** — leaderboard access from any screen
- All typed arguments prevent runtime navigation errors

---

## Data Layer & Repository Pattern

The **Repository Pattern** serves as the single source of truth for all data access. It aggregates multiple DAOs and provides clean APIs to ViewModels, abstracting away Room implementation details.

### CelestialRepository

Located in `data/repository/CelestialRepository.kt`

```kotlin
@Singleton
class CelestialRepository @Inject constructor(
    private val userDao: UserDao,
    private val lessonDao: LessonDao,
    private val quizDao: QuizDao,
    private val quizQuestionDao: QuizQuestionDao,
    private val quizResultDao: QuizResultDao
) {
    // User operations
    fun getCurrentUser(): Flow<User> = userDao.getCurrentUser()
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    suspend fun updateUserXp(userId: Int, xpGain: Int) = userDao.updateUserXp(userId, xpGain)

    // Lesson operations
    fun getAllLessons(): Flow<List<Lesson>> = lessonDao.getAllLessons()
    fun getLessonById(id: Int): Flow<Lesson> = lessonDao.getLessonById(id)
    fun getLessonsByCategory(category: String): Flow<List<Lesson>> = lessonDao.getLessonsByCategory(category)

    // Quiz operations
    fun getQuizWithQuestions(quizId: Int): Flow<QuizWithQuestions> = 
        quizDao.getQuizWithQuestions(quizId)
    suspend fun saveQuizResult(result: QuizResult) = quizResultDao.insert(result)
    fun getUserBestScore(userId: Int, quizId: Int): Flow<Int?> = 
        quizResultDao.getBestScore(userId, quizId)

    // Combined queries
    fun getLessonWithQuiz(lessonId: Int): Flow<LessonWithQuiz> = 
        lessonDao.getLessonWithQuiz(lessonId)
}
```

### Data Access Objects (DAOs)

Each DAO provides CRUD operations and Flow-based queries for reactive updates:

- **UserDao** — user profile, XP, and rank operations
- **LessonDao** — lesson retrieval, filtering, and relationships with quizzes
- **QuizDao** — quiz details and associated questions
- **QuizQuestionDao** — individual quiz questions with multiple-choice options
- **QuizResultDao** — quiz attempt history and score tracking

### State Management

All UI state flows as `StateFlow<T>` using `SharingStarted.WhileSubscribed(5000)` — keeps flows alive for 5 seconds after the last subscriber disconnects, preventing unnecessary re-queries on config changes.

---

## ViewModel Catalogue

Each ViewModel is responsible for managing UI state for one or more screens and communicating with the Repository.

### 1. **BrowseViewModel**

**Screens:** Browse (main lesson feed)  
**Responsibility:** Load and display lessons, manage search/filter state

```kotlin
@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val repository: CelestialRepository
) : ViewModel() {
    // StateFlows
    private val _uiState = MutableStateFlow<BrowseUiState>(BrowseUiState.Loading)
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Combined flow for filtered lessons
    val filteredLessons: StateFlow<List<Lesson>> = combine(
        repository.getAllLessons(),
        _searchQuery
    ) { lessons, query ->
        if (query.isBlank()) lessons 
        else lessons.filter { it.title.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
```

**Key Methods:**
- `updateSearchQuery(query: String)` — real-time lesson filtering
- `uiState: StateFlow<BrowseUiState>` — exposes loading/success/error states
- `filteredLessons: StateFlow<List<Lesson>>` — automatically updates when search or data changes

---

### 2. **GalleryViewModel**

**Screens:** Gallery (video + image gallery)  
**Responsibility:** Load and manage gallery content (videos, images, descriptions)

```kotlin
@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val repository: CelestialRepository
) : ViewModel() {
    
    private val _galleryItems = MutableStateFlow<List<GalleryItem>>(emptyList())
    val galleryItems: StateFlow<List<GalleryItem>> = _galleryItems.asStateFlow()

    private val _selectedItem = MutableStateFlow<GalleryItem?>(null)
    val selectedItem: StateFlow<GalleryItem?> = _selectedItem.asStateFlow()

    init {
        loadGalleryContent()
    }

    private fun loadGalleryContent() {
        viewModelScope.launch {
            // Load curated gallery items (videos, images, descriptions)
            _galleryItems.value = repository.getGalleryContent()
        }
    }

    fun selectItem(item: GalleryItem) {
        _selectedItem.value = item
    }

    fun clearSelection() {
        _selectedItem.value = null
    }
}
```

**Key Methods:**
- `loadGalleryContent()` — fetch video/image gallery from repository
- `selectItem(item: GalleryItem)` — update selected gallery item for detail view
- `clearSelection()` — reset selection

---

### 3. **LessonViewModel**

**Screens:** Lesson Detail (`lesson/{lessonId}`)  
**Responsibility:** Load lesson details, display description/image, show quiz availability

```kotlin
@HiltViewModel
class LessonViewModel @Inject constructor(
    private val repository: CelestialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val lessonId: Int = savedStateHandle.get<Int>("lessonId") ?: -1

    private val _uiState = MutableStateFlow<LessonUiState>(LessonUiState.Loading)
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    val lesson: StateFlow<Lesson?> = repository.getLessonById(lessonId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val quiz: StateFlow<Quiz?> = repository.getQuizForLesson(lessonId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userBestScore: StateFlow<Int?> = combine(
        repository.getCurrentUser(),
        quiz
    ) { user, quiz ->
        quiz?.let { repository.getUserBestScore(user.id, it.id).first() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        loadLessonDetail()
    }

    private fun loadLessonDetail() {
        viewModelScope.launch {
            _uiState.value = LessonUiState.Loaded
        }
    }

    fun navigateToQuiz(quizId: Int) {
        // Signal navigation to Quiz screen (handled by screen)
    }
}
```

**Key Properties:**
- `lesson: StateFlow<Lesson?>` — reactive lesson data
- `quiz: StateFlow<Quiz?>` — linked quiz (if exists)
- `userBestScore: StateFlow<Int?>` — user's best quiz score for this lesson
- Extracted from `SavedStateHandle` for configuration change resilience

---

### 4. **QuizViewModel**

**Screens:** Quiz (`quiz/{quizId}`)  
**Responsibility:** Quiz engine, answer tracking, score calculation, XP awarding

```kotlin
@HiltViewModel
class QuizViewModel @Inject constructor(
    private val repository: CelestialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val quizId: Int = savedStateHandle.get<Int>("quizId") ?: -1

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val selectedAnswers: StateFlow<Map<Int, Int>> = _selectedAnswers.asStateFlow()

    init {
        loadQuiz()
    }

    private fun loadQuiz() {
        viewModelScope.launch {
            repository.getQuizWithQuestions(quizId)
                .collect { quizData ->
                    _uiState.value = QuizUiState.Loaded(quizData)
                }
        }
    }

    fun selectAnswer(questionId: Int, optionIndex: Int) {
        val current = _selectedAnswers.value.toMutableMap()
        current[questionId] = optionIndex
        _selectedAnswers.value = current
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (state is QuizUiState.Loaded) {
            val nextIndex = _currentQuestionIndex.value + 1
            if (nextIndex < state.quiz.questions.size) {
                _currentQuestionIndex.value = nextIndex
            }
        }
    }

    fun previousQuestion() {
        val current = _currentQuestionIndex.value
        if (current > 0) {
            _currentQuestionIndex.value = current - 1
        }
    }

    fun submitQuiz() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state is QuizUiState.Loaded) {
                val score = calculateScore(state.quiz, _selectedAnswers.value)
                val totalQuestions = state.quiz.questions.size
                val currentUser = repository.getCurrentUser().first()
                
                // Award XP if passed
                if (score >= state.quiz.passingScore) {
                    repository.updateUserXp(currentUser.id, state.quiz.points)
                }

                // Save result
                val result = QuizResult(
                    userId = currentUser.id,
                    quizId = quizId,
                    score = score,
                    totalQuestions = totalQuestions,
                    timestamp = System.currentTimeMillis()
                )
                repository.saveQuizResult(result)

                _uiState.value = QuizUiState.Result(score, totalQuestions, state.quiz.points)
            }
        }
    }

    private fun calculateScore(quiz: Quiz, answers: Map<Int, Int>): Int {
        var correctCount = 0
        quiz.questions.forEach { question ->
            val selectedOptionIndex = answers[question.id]
            if (selectedOptionIndex == question.correctOption) {
                correctCount++
            }
        }
        return (correctCount.toDouble() / quiz.questions.size * 100).toInt()
    }
}
```

**Key Methods:**
- `selectAnswer(questionId, optionIndex)` — track user's answer
- `nextQuestion() / previousQuestion()` — navigate quiz questions
- `submitQuiz()` — calculate score, award XP, save result, transition to result screen
- `calculateScore()` — score calculation logic (0-100%)

**Key StateFlows:**
- `uiState` — Loading/Loaded/Result states
- `currentQuestionIndex` — tracks current question position
- `selectedAnswers` — map of question ID to selected option index

---

### 5. **QuizResultViewModel**

**Screens:** Quiz Result (`quiz_result/{quizId}/{score}/{total}`)  
**Responsibility:** Display quiz outcome, XP earned, navigate to retry or return

```kotlin
@HiltViewModel
class QuizResultViewModel @Inject constructor(
    private val repository: CelestialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val quizId: Int = savedStateHandle.get<Int>("quizId") ?: -1
    private val score: Int = savedStateHandle.get<Int>("score") ?: 0
    private val totalQuestions: Int = savedStateHandle.get<Int>("total") ?: 1

    val quiz: StateFlow<Quiz?> = repository.getQuizById(quizId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isPassed: Boolean get() {
        val q = quiz.value ?: return false
        return score >= q.passingScore
    }

    val xpEarned: Int get() {
        return if (isPassed) quiz.value?.points ?: 0 else 0
    }

    val resultMessage: String get() {
        return if (isPassed) "🎉 Quiz Passed! You earned $xpEarned XP"
        else "Try Again! You scored $score%"
    }

    fun retryQuiz() {
        // Signal navigation back to Quiz screen
    }

    fun returnToDashboard() {
        // Signal navigation back to Browse
    }
}
```

**Key Properties:**
- `score, totalQuestions` — extracted from navigation arguments
- `isPassed` — computed from score vs. quiz passing threshold
- `xpEarned` — XP awarded (0 if failed)
- `resultMessage` — user-facing result text

---

### 6. **LeaderboardViewModel**

**Screens:** Ranks (leaderboard)  
**Responsibility:** Load and display ranked users, highlight current user

```kotlin
@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val repository: CelestialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LeaderboardUiState>(LeaderboardUiState.Loading)
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    val allUsers: StateFlow<List<User>> = repository.getAllUsers()
        .map { users -> users.sortedByDescending { it.xpTotal } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topThree: StateFlow<List<User>> = allUsers
        .map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<User?> = repository.getCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUserRank: StateFlow<Int> = combine(allUsers, currentUser) { users, current ->
        if (current != null) {
            users.indexOfFirst { it.id == current.id } + 1
        } else 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        loadLeaderboard()
    }

    private fun loadLeaderboard() {
        viewModelScope.launch {
            _uiState.value = LeaderboardUiState.Loaded
        }
    }
}
```

**Key StateFlows:**
- `allUsers` — full leaderboard sorted by XP (descending)
- `topThree` — podium winners (1st, 2nd, 3rd)
- `currentUser` — logged-in player data
- `currentUserRank` — computed rank (1-based index in sorted list)

---

### 7. **Root Navigation ViewModel (Optional)**

For app-wide state (e.g., theme, user session):

```kotlin
@HiltViewModel
class AppViewModel @Inject constructor(
    private val repository: CelestialRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.getCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isDarkTheme: StateFlow<Boolean> = MutableStateFlow(true)
        .asStateFlow()
}
```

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
