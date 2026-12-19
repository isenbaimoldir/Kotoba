# Kotoba - Japanese Vocabulary Learning App

Kotoba is a modern Android application built for Japanese language learners. It helps users master JLPT vocabulary (N5–N1) with structured decks, real-time Firestore study notes, push notifications, and robust Clean Architecture.

---

## 🚀 App Features
- **Vocabulary Decks:** Browse 50 authentic Japanese words organized across JLPT levels (N5 to N1).
- **Detailed Word Views:** Inspect kanji, kana readings, English meanings, and mark words as learned.
- **Firebase Authentication:** Secure user sign-up and sign-in using university/email credentials with session persistence.
- **Firestore Study Notes:** Real-time cloud synchronization for personal study notes (`users/{uid}/notes`).
- **Push Notifications (FCM):** High-priority study reminders and FCM push message handling.
- **Dependency Injection:** Powered by **Koin** with constructor injection across all layers.

---

## 🏛️ Architecture & Package Tree (AR-1)

Kotoba strictly adheres to **Clean Architecture** and **Unidirectional Data Flow (UDF)**:

```mermaid
graph TD
    UI[Presentation Layer: ui/screens, ui/components] --> VM[Presentation Layer: ui/viewmodel]
    VM --> UC[Domain Layer: domain/usecase]
    UC --> REPO_INT[Domain Layer: domain/repository]
    REPO_INT --> REPO_IMPL[Data Layer: data/repository]
    REPO_IMPL --> API[Data Layer: data/remote: Retrofit / Firestore]
```

### Package Tree Structure:
```text
com.example.kotoba/
├── data/
│   ├── local/              # Room / DataStore (Future local caching)
│   ├── remote/             # Retrofit ApiService, DTOs, PushService (FCM)
│   └── repository/         # WordRepositoryImpl, AuthRepositoryImpl, NotesRepositoryImpl
├── di/                     # Koin Modules (NetworkModule, AppModule, FirebaseModule)
├── domain/
│   ├── model/              # Pure Kotlin domain models (Word, Note)
│   ├── repository/         # Repository interfaces (WordRepository, AuthRepository, NotesRepository)
│   └── usecase/            # Business logic use cases (GetVocabularyUseCase, AddNoteUseCase)
├── ui/
│   ├── components/         # Reusable composables (WordCard, CategoryChip, etc.)
│   ├── navigation/         # KotobaNavGraph & Screen routes
│   ├── screens/            # VocabularyList, WordDetail, Progress, SignUp, Notes
│   ├── theme/              # Material 3 Color, Type, Theme, Spacing
│   └── viewmodel/          # ViewModels & UI States (VocabularyViewModel, AuthViewModel, NotesViewModel)
└── MainActivity.kt
```

---

## ⚙️ Setup Instructions

### 1. Prerequisites
- Android Studio Ladybug / Koala or newer.
- JDK 11 or higher.

### 2. Firebase Setup (SIS 7)
1. Open the [Firebase Console](https://console.firebase.google.com/).
2. Create a project named **Kotoba** and add an Android app with package name `com.example.kotoba`.
3. Download **`google-services.json`** and place it in the `app/` folder:  
   `app/google-services.json`
4. Enable **Authentication (Email/Password)** and **Cloud Firestore Database** (in production or test mode).
5. Publish Firestore Security Rules:
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId}/{document=**} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```

---

## 📋 Skills / Requirements Compliance Table (DD-7)

| ID | Requirement | Implementation File |
| :--- | :--- | :--- |
| **AR-1** | Code split into presentation, domain, data, di | `ui/`, `domain/`, `data/`, `di/` packages |
| **AR-2** | Domain has no Android/Room/Retrofit/Firebase imports | [Word.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/domain/model/Word.kt) |
| **AR-3** | Repository interfaces in domain, implementations in data | [WordRepository.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/domain/repository/WordRepository.kt) & [WordRepositoryImpl.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/data/repository/WordRepositoryImpl.kt) |
| **AR-4** | Use cases hold business logic | [GetVocabularyUseCase.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/domain/usecase/GetVocabularyUseCase.kt) & [AddNoteUseCase.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/domain/usecase/AddNoteUseCase.kt) |
| **AR-5** | One ViewModel per screen with read-only StateFlow | [VocabularyViewModel.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/ui/viewmodel/VocabularyViewModel.kt) |
| **AR-6** | Unidirectional Data Flow (UDF) | [VocabularyListScreen.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/ui/screens/VocabularyListScreen.kt) |
| **AR-7** | All dependencies provided by Koin | [AppModule.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/di/AppModule.kt) |
| **AR-9** | Single-Activity app with NavHost | [MainActivity.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/MainActivity.kt) & [KotobaNavGraph.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/ui/navigation/KotobaNavGraph.kt) |
| **AR-10**| Service registered in manifest | [PushService.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/data/remote/PushService.kt) |
| **FN-4** | Retrofit REST API call | [ApiService.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/data/remote/ApiService.kt) |
| **FN-5** | Loading, Empty, Error + Retry states | [VocabularyListScreen.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/ui/screens/VocabularyListScreen.kt) |
| **FN-12**| Runtime notification permission | [VocabularyListScreen.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/ui/screens/VocabularyListScreen.kt) |
| **FN-13**| Firebase Auth (Sign up/in/out, session kept) | [KotobaNavGraph.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/ui/navigation/KotobaNavGraph.kt) & [SignUpScreen.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/ui/screens/SignUpScreen.kt) |
| **FN-14**| Cloud Firestore under users/{uid} | [NotesRepositoryImpl.kt](file:///C:/Users/isenb/AndroidStudioProjects/Kotoba/app/src/main/java/com/example/kotoba/data/repository/NotesRepositoryImpl.kt) |
