# Finance Tracker

A modern Finance Manager and Expense Tracker Android app built with Jetpack Compose.

## Overview
MyExpenseTracker helps users track income and expenses, monitor category-wise spending, and view monthly financial summaries with an intuitive fintech-style UI.

## Links
- Links (APK/Screen Recording): [drive-link](https://drive.google.com/drive/folders/1aR3d8_lu6m44umM8JYTUjjK--6QKk8b-?usp=drive_link)


## Screenshots

<img width="1920" height="1080" alt="Splash and Login Screens" src="https://github.com/user-attachments/assets/22d4d93c-cf4c-4a8d-8347-ab89aaad73f9" />

<img width="1920" height="1080" alt="Splash and Login Screens (1)" src="https://github.com/user-attachments/assets/f1f67633-0db2-422a-9f1b-27f3cf5daf10" />

## Features

### Transactions
- Add income and expense entries
- Edit existing transactions
- Delete transactions
- Transaction fields:
  - Amount
  - Category
  - Date
  - Note
- Form validation for required and invalid inputs

### Category-Based Tracking
- Predefined finance categories
- Visual distinction using emoji/icons and category colors
- Category-wise breakdown in analytics

### Monthly Summary
- Total monthly income
- Total monthly expenses
- Remaining balance
- Month-wise filtering

### UI and UX
- Gradient-based cards and CTA elements
- Light and Dark theme support with persistent toggle
- Bottom tab navigation (Home, Stats, Profile)
- Smooth screen transitions and micro-interactions
- Keyboard-aware transaction form UX
- Smart empty states for better user guidance

### Analytics
- Pie chart for category split
- Expense vs savings chart views (bar and line)

### Data and Architecture
- Local-first storage using Room (no backend required)
- MVVM architecture
- Clean separation of UI, domain, and data layers
- Dependency injection with Hilt

## Tech Stack
- Kotlin
- Jetpack Compose (Material 3)
- Room Database
- Hilt
- Navigation Compose
- DataStore Preferences
- Coroutines and Flow

## Setup Instructions

### Prerequisites
- Android Studio (latest stable recommended)
- Android SDK 24+
- JDK 11

### Clone and Run
1. Clone the repository:
   git clone [https://github.com/<your-username>/MyExpenseTracker.git](https://github.com/Ashish-1020/FinanceManagerApp)
2. Open the project in Android Studio.
3. Let Gradle sync complete.
4. Run the app on emulator or physical Android device.

### Build APK
Use one of the following commands from project root:

Windows:
- gradlew.bat assembleDebug

macOS/Linux:
- ./gradlew assembleDebug

Generated APK location:
- app/build/outputs/apk/debug/

## Project Structure
- app/src/main/java/com/ashish/myexpensetracker/
  - ui/
  - domain/
  - data/
  - di/


