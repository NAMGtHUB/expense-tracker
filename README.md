# Expense Tracker

A professional, offline-first personal finance management app built with modern Android development practices.

![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpack-compose&logoColor=white)
![Firebase](https://img.shields.io/badge/firebase-%23039BE5.svg?style=for-the-badge&logo=firebase)
![Material 3](https://img.shields.io/badge/Material%203-7D5260?style=for-the-badge)

## 🚀 Features

- **Authentication**: Secure Login and Signup using Firebase Auth.
- **CRUD Operations**: Effortlessly add, edit, and delete expenses.
- **Offline Sync**: Local storage with Room and real-time cloud sync with Firestore.
- **Analytics**: Deep spending insights with interactive Pie and Bar charts (Vico).
- **AI Insights**: Intelligent spending summaries powered by Gemini AI.
- **Modern UI**: Polished Material 3 design with Dark Mode support and smooth transitions.

## 🏗️ Architecture

The app follows **Clean Architecture** combined with **MVVM** and **MVI-lite** (StateFlow) patterns:

`Presentation Layer (UI/ViewModel)` -> `Domain Layer (Use Cases/Models)` -> `Data Layer (Repository/API/DB)`

- **Dependency Injection**: Hilt
- **Local DB**: Room
- **Networking**: Retrofit + OkHttp
- **Concurrency**: Kotlin Coroutines & Flow

## 🛠️ Setup Instructions

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/your-username/ExpenseTracker.git
    ```
2.  **Firebase Setup**:
    -   Create a project in [Firebase Console](https://console.firebase.google.com/).
    -   Add an Android app with package name `com.nj2407.expensetracker`.
    -   Download `google-services.json` and place it in the `app/` directory.
3.  **Gemini AI Setup**:
    -   Get an API key from [Google AI Studio](https://aistudio.google.com/).
    -   Open `local.properties` and add:
        ```properties
        GEMINI_API_KEY=your_actual_key_here
        ```
4.  **Run**: Open in Android Studio and click **Run**.

## 📸 Screenshots

[Add screenshots here]

## 📂 Folder Structure

- `data/`: Repositories, DAOs, API Services, and DTOs.
- `domain/`: Business logic, Use Cases, and Domain Models.
- `presentation/`: Compose Screens, ViewModels, and UI components.
- `utils/`: Common helpers and managers (e.g., Preferences).
- `di/`: Hilt Modules for dependency injection.

---
*Developed by Naman Jha*
