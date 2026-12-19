# Kotoba — Japanese Vocabulary Learning App

Kotoba is a modern Android application for learning Japanese vocabulary (JLPT N5–N1) built with **Kotlin**, **Jetpack Compose (Material 3)**, **Clean Architecture**, **MVVM**, **Koin**, **Room**, **Retrofit**, **DataStore**, and **Firebase (Auth, Firestore, Cloud Messaging)**.

---

## ✨ Features

- **JLPT Vocabulary Browser & Search:** Browse vocabulary across all JLPT levels (`All`, `N5`–`N1`) with live search supporting English, Kanji, Hiragana, and Katakana (with automatic Katakana ↔ Hiragana normalization).
- **Anki-Style Flashcard Study Mode:** Reusable `StudyScreen` supporting both **JLPT decks** and **custom user decks** with tap-to-flip cards and 4 rating actions (**Again**, **Hard**, **Good**, **Easy**).
- **Custom Decks (Full CRUD):** Create, view, expand, study, and delete custom decks synced per user in Cloud Firestore. Add or remove words directly from the word detail screen.
- **Progress & Statistics:** Track total words, learned words, unlearned words, and per-JLPT-level completion percentages. Tap any JLPT deck card to jump straight into a study session.
- **Authentication & Cloud Sync:** Email/password sign-up, sign-in, and sign-out via Firebase Auth with persistent sessions and owner-only Firestore security rules (`users/{uid}`).
- **Offline Persistence & Settings:** Local caching with Room (`KotobaDatabase`) and persistent user preferences with DataStore (`SettingsDataStore`).
- **Notifications:** Runtime `POST_NOTIFICATIONS` permission handling and reminder notifications (`NotificationHelper`, `WorkManager`, and FCM `PushService`).
- **Light & Dark Theme:** Custom Material 3 theme (`KotobaTheme`) with full dark mode support.

---

## 🏗️ Architecture

Kotoba follows **Clean Architecture** with **MVVM** and **Unidirectional Data Flow (UDF)**:

```text
┌──────────────────────────────────────────────────────────┐
│                 UI / Presentation Layer                  │
│   Jetpack Compose Screens + Material 3 + Navigation      │
│   ViewModels expose read-only StateFlow<UiState>         │
└────────────────────────────┬─────────────────────────────┘
                             │ events / StateFlow
                             ▼
┌──────────────────────────────────────────────────────────┐
│                      Domain Layer                        │
│   Pure Kotlin Models (Word, Deck)                        │
│   Repository Interfaces & Use Cases                      │
│   (No Android / Room / Retrofit / Firebase imports)      │
└────────────────────────────┬─────────────────────────────┘
                             │ implemented by
                             ▼
┌──────────────────────────────────────────────────────────┐
│                       Data Layer                         │
│   Repository Implementations (Word, Decks, Auth)         │
│   Local: Room (KotobaDatabase) + DataStore               │
│   Remote: Retrofit (kanjiapi.dev) + Firebase Firestore   │
└──────────────────────────────────────────────────────────┘
```

All dependencies are wired using **Koin** inside `di/`.

### Package Structure

```text
com.example.kotoba/
├── data/
│   ├── local/
│   │   ├── KotobaDatabase.kt
│   │   ├── WordDao.kt
│   │   └── SettingsDataStore.kt
│   ├── remote/
│   │   ├── ApiService.kt
│   │   └── WordDto.kt
│   └── repository/
│       ├── AuthRepositoryImpl.kt
│       ├── DecksRepositoryImpl.kt
│       └── WordRepositoryImpl.kt
├── di/
│   ├── AppModule.kt
│   ├── DatabaseModule.kt
│   ├── FirebaseModule.kt
│   └── NetworkModule.kt
├── domain/
│   ├── model/
│   │   ├── Deck.kt
│   │   └── Word.kt
│   ├── repository/
│   │   ├── AuthRepository.kt
│   │   ├── DecksRepository.kt
│   │   └── WordRepository.kt
│   └── usecase/
│       └── GetVocabularyUseCase.kt
├── ui/
│   ├── components/
│   │   ├── CategoryChip.kt
│   │   ├── EmptyState.kt
│   │   ├── SectionHeader.kt
│   │   └── WordCard.kt
│   ├── navigation/
│   │   └── KotobaNavGraph.kt
│   ├── screens/
│   │   ├── DecksScreen.kt
│   │   ├── ProgressScreen.kt
│   │   ├── SignUpScreen.kt
│   │   ├── StudyScreen.kt
│   │   ├── VocabularyListScreen.kt
│   │   └── WordDetailScreen.kt
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Spacing.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodel/
│       ├── AuthViewModel.kt
│       ├── DecksViewModel.kt
│       ├── VocabularyViewModel.kt
│       └── WordDetailViewModel.kt
├── KotobaApp.kt
├── MainActivity.kt
└── PushService.kt
```

---

## 🛠️ Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd Kotoba
   ```
2. **Firebase Configuration**
   - Create a Firebase project (or use `kotoba-fc99b`) and register an Android app with package name `com.example.kotoba`.
   - Download `google-services.json` and place it inside `app/`.
   - Enable **Email/Password** in **Firebase Console → Authentication → Sign-in method**.
   - Create a **Cloud Firestore** database and publish owner-only security rules:
     ```javascript
     rules_version = '2';
     service cloud.firestore {
       match /databases/{database}/documents {
         match /users/{uid}/{document=**} {
           allow read, write: if request.auth != null && request.auth.uid == uid;
         }
       }
     }
     ```
3. **API**
   - Uses the public `https://kanjiapi.dev/v1/` API via Retrofit (no API key required).
4. **Build & Run**
   - Open the project in **Android Studio**, let Gradle sync, and run on an emulator or physical device.

---

## 📚 Libraries Used

- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **DI:** Koin 4.0.0
- **Networking:** Retrofit, OkHttp 4.12.0, Gson
- **Local Storage:** Room, DataStore Preferences
- **Async:** Kotlin Coroutines & Flow (`StateFlow`)
- **Backend & Auth:** Firebase Authentication, Cloud Firestore, Firebase Cloud Messaging, Firebase Analytics
- **Background Tasks:** WorkManager

---

## 📸 Screenshots

| Vocabulary (Light) | Progress & JLPT Decks | My Decks (Dark Mode) | Study Mode |
| :---: | :---: | :---: | :---: |
| ![Vocabulary](screenshots/vocabulary_light.png) | ![Progress](screenshots/progress.png) | ![Decks Dark](screenshots/decks_dark.png) | ![Study](screenshots/study.png) |

---

## 🎥 Demo Video & Release

- **Demo Video (4 min(Please watch in 2x speed)):** [Watch Demo](<https://youtu.be/vv0XZXtP29g?si=Ri5AAVyFi3iwkXKh>)
- **Debug APK:** Download from the [GitHub Releases](<https://github.com/isenbaimoldir/Kotoba/releases/tag/v1.0.0>) page.

---

## ✅ Requirements Verification (Skills Table)

| ID | Requirement | Where Implemented |
| :--- | :--- | :--- |
| **AR-1** | Layered packages (`data/`, `domain/`, `ui/`, `di/`) | Project package structure |
| **AR-2** | Clean `domain/` (no Android/Room/Retrofit/Firebase imports) | `domain/model/Word.kt`, `domain/model/Deck.kt` |
| **AR-3** | Repository interfaces in `domain/`, implementations in `data/` | `domain/repository/*`, `data/repository/*` |
| **AR-5** | ViewModels expose read-only `StateFlow<UiState>` | `ui/viewmodel/VocabularyViewModel.kt`, `DecksViewModel.kt` |
| **AR-6** | Unidirectional Data Flow (UDF) | All composables in `ui/screens/` |
| **AR-7** | Koin dependency injection | `di/AppModule.kt`, `DatabaseModule.kt`, `FirebaseModule.kt`, `NetworkModule.kt`, `KotobaApp.kt` |
| **AR-9** | Single-Activity app hosting `NavHost` | `MainActivity.kt`, `ui/navigation/KotobaNavGraph.kt` |
| **FN-2** | Full CRUD on custom decks & learned status | `DecksRepositoryImpl.kt`, `DecksScreen.kt`, `WordDetailScreen.kt` |
| **FN-3** | 4+ screens with Navigation Compose + route arguments | `KotobaNavGraph.kt` (`detail/{wordId}`, `study/{sourceKey}`) |
| **FN-4** | REST API call via Retrofit | `data/remote/ApiService.kt`, `di/NetworkModule.kt` |
| **FN-5** | Loading, Empty, and Error + Retry states | `VocabularyListScreen.kt`, `DecksScreen.kt` |
| **FN-6** | Room local database & DAO | `data/local/KotobaDatabase.kt`, `di/DatabaseModule.kt` |
| **FN-7** | DataStore preferences | `data/local/SettingsDataStore.kt`, `di/DatabaseModule.kt` |
| **FN-9** | State survives rotation/lifecycle | ViewModels + `rememberSaveable` |
| **FN-10/11** | Coroutines in `viewModelScope`, no `GlobalScope`/`runBlocking` | `ui/viewmodel/*`, `data/repository/*` |
| **FN-12** | Runtime permission feature (`POST_NOTIFICATIONS`) | `VocabularyListScreen.kt`, `NotificationHelper` |
| **FN-13** | Firebase Auth (persistent session) | `AuthRepositoryImpl.kt`, `SignUpScreen.kt`, `KotobaNavGraph.kt` |
| **FN-14** | Firestore under `users/{uid}` with owner-only rules | `DecksRepositoryImpl.kt` + Firebase Console Rules |
| **UI-1/2/3** | Jetpack Compose, `LazyColumn`/`LazyRow` with keys, custom M3 theme | `ui/screens/*`, `ui/theme/Theme.kt` |
| **UI-10** | Correct Compose state & state hoisting | `ui/screens/*` |
| **CQ-1/2** | Idiomatic Kotlin, zero `!!` operators in Kotlin code | Verified project-wide |
| **CQ-4** | Passing lint check (`./gradlew lint`) | `BUILD SUCCESSFUL` on `:app:lintReportDebug` |