# BudgetTrack+ README.md

# BudgetTrack+ 💰

**Personal Budget Tracker for Android**

> A feature-rich budget tracking application that helps users manage expenses, set financial goals, and gain insights into spending habits.

---

## 📱 App Overview

BudgetTrack+ is an Android application designed to help users take control of their personal finances. Users can log expenses with receipt photos, create custom spending categories, set monthly budget goals (min/max), and visualize spending patterns through interactive charts and reports.

---

## 👥 Team Members & Responsibilities

| Member | Name | Student Number | Role | Responsibilities |
|--------|------|----------------|------|------------------|
| **Member 1** | Arlo (Abby) Staples | ST10404431 | Authentication & User Management | Login/Register screens, input validation, biometric authentication, error handling |
| **Member 2** | Denzel Pawandiwa | ST10457186 | Categories & Expense Entry | Category creation, expense entry form, receipt photo attachment, expense list view |
| **Member 3** | Khumo Machoga | ST10396677 | Budget Goals & Tracking | Monthly budget goals (min/max), category limits, spending reports, donut chart visualization |
| **Member 4** | Naomie Elimie | ST10303069 | Data Persistence & Database | RoomDB schema setup, CRUD operations, offline functionality, photo storage references |
| **Member 5** | Tinotenda Nyakatsari | ST10437488 | GitHub, Testing & Video Demo | Repository setup, GitHub Actions, unit tests, demo video, APK generation |

---

## 🚀 Features Implemented

### Core Features (Part 2)

| Feature | Status | Owner |
|---------|--------|-------|
| User Login & Registration | ✅ Complete | Member 1 |
| Create Expense Categories | ✅ Complete | Member 2 |
| Add Expense Entry (with date, amount, description, category) | ✅ Complete | Member 2 |
| Receipt Photo Attachment (Camera/Gallery) | ✅ Complete | Member 2 |
| Set Minimum & Maximum Monthly Budget Goals | ✅ Complete | Member 3 |
| Set Category-Specific Spending Limits | ✅ Complete | Member 3 |
| View All Expenses (with period filters) | ✅ Complete | Member 2 |
| View Category Totals by Selected Period | ✅ Complete | Member 3 |
| Donut Chart Visualization | ✅ Complete | Member 3 |
| Local Database Storage (RoomDB) | ✅ Complete | Member 4 |
| Receipt Full-Screen Viewer | ✅ Complete | Member 2 |

---

## 📸 Screens Included

| Screen | Description | Owner |
|--------|-------------|-------|
| 01 - Splash | Brand introduction | Member 1 |
| 02 - Register | New user account creation | Member 1 |
| 03 - Login | Existing user authentication | Member 1 |
| 04 - Home Dashboard | Central financial overview | Member 3 |
| 05 - Add Expense | Log a new expense quickly | Member 2 |
| 06 - Expense List | View and filter all logged expenses | Member 2 |
| 07 - Category Management | Create and manage expense categories | Member 2 |
| 08 - Budget Goals | Set monthly budget and category limits | Member 3 |
| 09-10 - Reports | Category spending breakdown & donut chart | Member 3 |
| 18 - Receipt Viewer | Full-screen receipt image viewing | Member 2 |

---

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| **Kotlin** | Primary programming language |
| **Android SDK** | UI framework and components |
| **Room Database** | Local data persistence (SQLite) |
| **RecyclerView** | Display lists of expenses and categories |
| **ViewModels** | UI data management |
| **LiveData** | Observable data holders |
| **Camera/Gallery Intents** | Receipt photo capture |
| **MPAndroidChart** | Donut chart and visualizations |
| **Material Design** | UI components and theming |


---

## 🔧 Setup Instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Minimum SDK: API 26 (Android 7.0)
- Target SDK: API 36 (Android 14)
- Room Version: 2.7.0
- Gradle 9.4.1

### Clone & Build

```bash
# Clone the repository
git clone https://github.com/EMGPRS/PROG7313-Part3-BudgetTrackPlus.git

# Open in Android Studio
File → Open → Select BudgetTrackPlus folder

# Sync Gradle
File → Sync Project with Gradle Files

# Build APK
Build → Build Bundle(s)/APK(s) → Build APK(s)

# Run on device/emulator
Run → Run 'app'
```

---

## 🧪 Testing

GitHub Actions automatically runs tests on every push. Run locally with:

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest
```

### Test Coverage

All done by Tinotenda Nyakatsari

| Test Type | Owner |
|-----------|-------|
| Login validation tests | Member 5 |
| Expense CRUD tests | Member 5 |
| Budget calculation tests | Member 5 |
| RoomDB query tests | Member 5 |
| Integration tests | Member 5 |

---

## 📹 Demo Video

[**Watch the Demo Video Here**](https://www.youtube.com/watch?v=FpOK2eO2cR0)

> *Link to unlisted YouTube video demonstrating all app features with voiceover*

---

## 📦 APK Download

[**Download BudgetTrack+.apk**](https://github.com/Group2/BudgetTrackPlus/releases/download/v1.0/app-debug.apk)

---

## 📝 References

- Cashew Budget Tracker (2024) - Calendar view inspiration
- Honeydue (2025) - Shared budgeting concept
- 22seven by Old Mutual - Spending insights
- MPAndroidChart Library - Chart visualizations

---

## 📧 Contact

| Member | Email |
|--------|-------|
| Arlo (Abby) Staples | ST10404431@myemeris.edu.za |
| Denzel Pawandiwa | ST10457186@myemeris.edu.za |
| Khumo Machoga | ST10396677@myemeris.edu.za |
| Naomie Elimie | ST10303069@myemeris.edu.za |
| Tinotenda Nyakatsari | ST10437488@myemeris.edu.za |

---

**© 2026 Group 2 - BudgetTrack+ | PROG7313 Programming 3C**
```
