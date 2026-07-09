# Expense Tracker — AI-Powered Personal Finance

I built this to solve a real problem — most expense tracker tutorials 
produce apps that work online-only and crash the moment you lose signal. 
This one writes to Room first, syncs to Firestore in the background, 
and works completely offline. The AI insights layer uses Gemini API to 
analyze your actual spending breakdown and return plain-English 
observations — not generic financial advice.

![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpack-compose&logoColor=white)
![Firebase](https://img.shields.io/badge/firebase-%23039BE5.svg?style=for-the-badge&logo=firebase)
![Material 3](https://img.shields.io/badge/Material%203-7D5260?style=for-the-badge)

## What it does

- **Offline-first sync** — Room is the source of truth. Add expenses 
  with no internet; Firestore syncs silently when connection returns.
- **Month filter** — Dashboard filters all stats and charts by selected 
  month. Defaults to current month.
- **Budget tracking** — Set a monthly budget in Settings. Dashboard 
  hero card shows a live progress bar with remaining/over-budget status.
- **AI spending insights** — Sends your category breakdown to Gemini 2.5 
  Flash with prompt-engineered context (percentages, not just amounts) 
  and displays 3 actionable insights.
- **Analytics** — Vico-powered pie chart by category + bar chart for 
  6-month spending trend.
- **Material 3 UI** — Violet branding, dark mode with DataStore 
  persistence, smooth screen transitions, shimmer loading states.

## 🏗️ Architecture

The app follows **Clean Architecture** combined with **MVVM** and **MVI-lite** (StateFlow) patterns:

`Presentation Layer (UI/ViewModel)` -> `Domain Layer (Use Cases/Models)` -> `Data Layer (Repository/API/DB)`

- **Dependency Injection**: Hilt
- **Local DB**: Room
- **Networking**: Retrofit + OkHttp
- **Concurrency**: Kotlin Coroutines & Flow

## 📸 Screenshots

<p align="center">
  <img src="https://github.com/user-attachments/assets/535c7362-9168-46e5-822f-32246417f1ec" width="30%" />
  <img src="https://github.com/user-attachments/assets/df44039d-096c-456b-a956-87e2fe1e0015" width="30%" />
</p>


## 📂 Folder Structure

- `data/`: Repositories, DAOs, API Services, and DTOs.
- `domain/`: Business logic, Use Cases, and Domain Models.
- `presentation/`: Compose Screens, ViewModels, and UI components.
- `utils/`: Common helpers and managers (e.g., Preferences).
- `di/`: Hilt Modules for dependency injection.

---
## Known limitations / what I'd improve next

- Firestore writes are fire-and-forget — WorkManager retry queue 
  would make sync bulletproof
- No conflict resolution on multi-device offline edits — a 
  `lastModified` timestamp comparison would fix this
- Expense list has no pagination — Jetpack Paging 3 needed for 
  large histories

---

Built by [Naman Jha](mailto:namanjha.2407@gmail.com) · 
[LinkedIn](https://www.linkedin.com/in/naman-jha-220743285)
