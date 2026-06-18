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

## 📸 Screenshots

<img width="1080" height="2174" alt="Screenshot_20260618_160612_Expense Tracker" src="https://github.com/user-attachments/assets/653b7c58-1f9f-4e53-b786-d915a3258757" />
<img width="1080" height="2145" alt="Screenshot_20260618_160629_Expense Tracker" src="https://github.com/user-attachments/assets/7f25e064-293d-4e6f-bd72-0ad1da62b599" />


## 📂 Folder Structure

- `data/`: Repositories, DAOs, API Services, and DTOs.
- `domain/`: Business logic, Use Cases, and Domain Models.
- `presentation/`: Compose Screens, ViewModels, and UI components.
- `utils/`: Common helpers and managers (e.g., Preferences).
- `di/`: Hilt Modules for dependency injection.

---
*Developed by Naman Jha*
