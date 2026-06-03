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
| **Member 1** | Arlo (Abby) Staples | ST10404431 | Authentication, UI/UX & Calendar Feature | Firebase Authentication, session management, UI improvements, Calendar View |
| **Member 2** | Denzel Pawandiwa | ST10457186 | Categories & Firebase Database| Firebase Storage integration, category management, expense syncing, Shared Budgeting|
| **Member 3** | Khumo Machoga | ST10396677 | Budget Goals, Graphs & Analysis | Dashboard analytics, graphs, spending reports, gamification |
| **Member 4** | Naomie Elimie | ST10303069 | Data Persistence, Shared Budgeting & Documentation | Firestore database design, synchronization logic, RoomDB integration, documentation |
| **Member 5** | Tinotenda Nyakatsari | ST10437488 | Testing, GitHub Actions & Video Demo | Automated testing, CI/CD, APK generation, final demonstration |

---

## 🚀 Features Implemented

### Core Features (Part 3)

| Feature | Status | 
|---------|--------|
| User Login & Registration | ✅ Complete |
| Create Expense Categories | ✅ Complete |
| Expense Entry | ✅ Complete |
| Receipt Photo Attachment (Camera/Gallery) | ✅ Complete |
| Set Minimum & Maximum Monthly Budget Goals | ✅ Complete |
| Category Spending Limits | ✅ Complete | 
| Expense FilteringView All Expenses | ✅ Complete | 
| Spending Reports | ✅ Complete | 
| Donut Chart Visualization | ✅ Complete | 
| Room Database Persistence | ✅ Complete | 
| Receipt Viewer | ✅ Complete |

---

### Firebase Features

- Firebase Authentication
- Firestore Database Integration
- Online Expense Synchronization
- Online Budget Synchronization 
- Online Category Synchronization
- Cross-Device Data Access
- Offline-First Support (RoomDB + Firebase)

---

Custom Feature 1: Calendar View 📅

Developed by: Arlo Staples

Functionality
Monthly calendar display
View expenses by selected date
Highlight dates containing expenses
Filter expense history by date
Quick navigation between months
Benefits
Easier expense tracking
Improved financial visibility
Faster date-based searches

---
Custom Feature 2: Shared Budgeting 👥

Developed by: Denzel Pawandiwa & Naomie Elimie

Functionality
Create shared budgeting groups
Join budgeting groups
Add shared expenses
View group spending
Shared budget tracking
Real-time synchronization through Firebase
Benefits
Family budgeting
Household expense tracking
Group financial planning

---

Gamification Features 🏆

Developed by: Khumo Machoga

Functionality
Spending achievement badges
Budget goal rewards
Consistency tracking
User motivation indicators

---
Analytics & Dashboard 📊

Developed by: Khumo Machoga

Functionality
Category spending charts
Daily spending analysis
Weekly spending analysis
Monthly spending analysis
Budget performance dashboard
Spending trend visualization

---
## 📸 Screens Included

| Screen | Description | 
|--------|-------------|
| 01 - Splash Screen | Application startup |
| 02 - Register | User account creation | 
| 03 - Login | User authentication | 
| 04 - Dashboard | Spending overview |
| 05 - Add Expense | Create expense entry | 
| 06 - Expense List | View all expenses | 
| 07 - Category Management | Manage categories |
| 08 - Budget Goals | Set monthly budget and category limits | 
| 09 - Reports | Analytics and charts |
| 10 - Receipt Viewer | Full-screen receipt image viewing | 
| 11 - Shared Budgeting | Group budget management | 
| 12 - Receipt Viewer | View attached receipts | 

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
| **Coroutines** | Asynchronous operations |
| **Firebase Storage** | Receipt storage |
| **Firebase Authentication** | User authentication |
| **Cloud Firestore** | Cloud database |

---

## 🔧 Setup Instructions

### Prerequisites

- Android Studio Narwhal or later
- Minimum SDK: API 26 (Android 7.0)
- Target SDK: API 36 
- Room Version: 2.7.0
- Gradle 9.4.1
- Firebase Project configured
- Google Services Plugin enabled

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

Testing coordinated by Tinotenda Nyakatsari.

| Test Type | 
|-----------|
| Authentication tests | 
| Expense CRUD tests | 
| Budget calculation tests |
| Firebase synchronization tests | 
| Graph generation tests | 
| Shared budgeting tests |
| Gamification tests |
| Room Database tests |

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
- Firebase Documentation (2026)
- Android Developers Documentation (2026)
- Material Design Guidelines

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