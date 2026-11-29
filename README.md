# 📚 BookBuddy - Personal Reading Tracker for Android

**BookBuddy** is a modern, native Android application built with **Jetpack Compose** and **Room SQLite Database**, designed for book enthusiasts to track reading progress, manage multi-genre libraries, organize chapters, and analyze reading statistics.

---

## 🌟 Features & Highlights

- 🏠 **Home Dashboard & Summary Cards**:
  - Top summary rectangles displaying total books read, total pages read, and top genre for the selected year.
  - Status carousels categorizing books by reading state: **Reading**, **To Be Read (TBR)**, **Finished**, **Did Not Finish (DNF)**, and **Favourites**.

- 📖 **Library & Expanded List Views**:
  - **3-Column Grid View** displaying downloaded library books with cover images and genre labels.
  - Enlarged list view rows (1.5x wider/taller) for status filters with favourite heart indicators.
  - ReadEra-inspired full-screen **Book Detail View** featuring star rating selectors, page counts, multi-genre tags, last edited date, and reviews.

- 📊 **Statistics & Data Analytics Tab**:
  - **Year Selector**: Switch reading analytics between any recorded year.
  - **Diagram 1 (Genre Distribution Pie Chart)**: Custom Jetpack Compose Canvas-rendered Pie Chart showing proportional genre distribution with color legend and monthly top genres.
  - **Diagram 2 (Monthly Breakdown Bar Graph)**: Column bar chart with an interactive **Books vs. Pages** toggle button.
  - **Calculated Insights**:
    - **Reading Velocity**: Average pages read per day and estimated completion time for a 300-page book.
    - **Author Diversity Index**: Unique authors read and average books read per author.
    - **Completion vs DNF Rate**: Exact completion percentage and finished vs abandoned counts.
    - **Genre Rating Correlation**: Average star ratings calculated strictly for rated books (> 0 stars).

- 🏷️ **Multi-Genre Cross-Referencing & Expandable Grids**:
  - Support for assigning **multiple genres** to a single book via a `book_genres` cross-reference table.
  - **Expandable Authors & Genres Views**: Click any author or genre card to reveal a 3-column book grid.
  - Full **Edit & Delete** capabilities for both Authors and Genres with duplicate detection safeguards.

- 🌙 **Wine Red Theme & Persistent Dark Mode**:
  - Custom Material 3 Blood Red / Wine Red theme palette.
  - Moon/Sun dark mode toggle in the TopAppBar persisted permanently across app restarts via `SharedPreferences`.

- 📱 **System Back Gesture Integration**:
  - Built-in `BackHandler` responding to physical/gesture phone back button presses to exit detail views smoothly.

---

## 🏗️ Architecture & Tech Stack

The application follows the recommended **Android MVVM (Model-View-ViewModel)** architectural pattern:

```
                  ┌───────────────────────────┐
                  │    Jetpack Compose UI     │
                  │ (MainScreen, HomeScreen,  │
                  │   StatisticsScreen...)    │
                  └─────────────┬─────────────┘
                                │ StateFlow / Events
                                ▼
                  ┌───────────────────────────┐
                  │       BookViewModel       │
                  │   (AndroidViewModel)      │
                  └─────────────┬─────────────┘
                                │ Reactive Flows
                                ▼
                  ┌───────────────────────────┐
                  │   Room SQLite Database    │
                  │ (BookDao, AuthorDao,      │
                  │  GenreDao, BookGenreDao)  │
                  └───────────────────────────┘
```

### Core Libraries & Frameworks:
- **Language**: 100% Idiomatic Kotlin
- **UI Framework**: Jetpack Compose Material 3
- **Local Database**: Room SQLite ORM (v5 with KSP code generation)
- **Asynchronous Flow**: Kotlin Coroutines & `StateFlow`
- **Data Analytics**: Pure Kotlin Collection Analytics & Jetpack Compose Canvas charting
- **Image Loading**: Coil (`io.coil-kt:coil-compose`)
- **Persistence**: `SharedPreferences` for dark mode persistence & internal storage for offline book covers

---

## 🚀 Getting Started & Installation

### Prerequisites:
- **Android Studio**: Ladybug / 2024.2+ or Android Studio Hedgehog+
- **JDK**: Java 17
- **Android SDK**: Min SDK 24 (Android 7.0), Target SDK 35 (Android 15)

### Building & Running:
1. Clone or open the project in Android Studio.
2. Build the debug APK via Gradle:
   ```bash
   ./gradlew assembleDebug
   ```
3. Install and run on a connected device or emulator:
   ```bash
   ./gradlew installDebug
   ```

---

## 📦 APK Location

The pre-built APK file is located at:
```
apk/app-release.apk
```
