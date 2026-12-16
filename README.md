# 🎡 Spin Decision Wheel — Random Decision Maker

> **A native Kotlin Android application that makes everyday decisions easier with interactive spinning wheels, customizable choices, ready-made presets, and locally saved custom wheels.**

[![Android](https://img.shields.io/badge/Platform-Native%20Android-3DDC84?style=flat-square&logo=android)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-6750A4?style=flat-square)](https://m3.material.io/)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM-blue?style=flat-square)](https://developer.android.com/topic/architecture)

---

## 🎥 Live App Demo

> **Clients & Recruiters:** Watch a walkthrough demonstrating preset wheels, custom wheel creation, editing saved wheels, animated spinning, and random result selection.

<p align="center">
  <img src="docs/demo.gif" alt="Spin Decision Wheel Android application demo" width="280"/>
</p>

---

## 📸 App Screenshots

Explore the main screens and interactive features of Spin Decision Wheel.

| Home & Quick Picks | My Wheels | Create Wheel |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="220" alt="Home screen and Quick Picks"/> | <img src="docs/screenshots/my-wheels.png" width="220" alt="Saved custom wheels"/> | <img src="docs/screenshots/editor.png" width="220" alt="Create wheel editor"/> |

| Edit Wheel | Interactive Spinner | Winning Result |
|:---:|:---:|:---:|
| <img src="docs/screenshots/edit.png" width="220" alt="Edit saved wheel"/> | <img src="docs/screenshots/wheel.png" width="220" alt="Animated spinning wheel"/> | <img src="docs/screenshots/result.png" width="220" alt="Winning result screen"/> |

---

## 💡 Business Use Case & Problem Solved

### The Problem

- **Decision Fatigue:** People frequently spend unnecessary time choosing between everyday options.
- **Repetitive Choices:** Users repeatedly make similar decisions about food, entertainment, activities, and group plans.
- **Lack of Personalization:** Generic random selection tools often lack reusable custom lists and personalized decision wheels.
- **Managing Multiple Choices:** Keeping track of different decision lists manually can become inconvenient.

### The Solution

Spin Decision Wheel provides an interactive decision-making experience through customizable spinning wheels and ready-made presets.

- **Quick Decisions:** Use predefined wheels to make everyday choices instantly.
- **Custom Wheel Creation:** Build personalized wheels with 2–12 choices.
- **Reusable Custom Wheels:** Save, edit, reopen, and delete wheels locally.
- **Interactive Experience:** Enjoy smooth wheel animations and visually highlighted winning segments.
- **Clear Results:** Display the complete winning choice in a dedicated result sheet.

**Target Users:** Students, friends, families, teams, and anyone who wants a simple and engaging way to make random decisions.

---

## ✨ Key Features

### 🎯 Ready-Made Quick Picks

- Choose from predefined decision categories:
  - What should we eat?
  - Movie night
  - Date night
  - Weekend plan
  - Friends challenge
  - Who does it?
- Open a ready-made wheel without manually entering choices.

### 🎨 Custom Wheel Creation

- Create personalized wheels with 2–12 choices.
- Set a custom wheel name.
- Add and remove individual options.
- Preview the wheel while editing.
- Save custom wheels for future use.
- Choose between **Save** and **Save & Open Wheel** actions.

### 💾 My Wheels — Local Wheel Management

- View all previously saved custom wheels.
- Reopen saved wheels.
- Edit existing wheel names and choices.
- Delete unwanted custom wheels.
- Display individual thumbnails based on wheel choices.

### 🎡 Interactive Spinning Experience

- Custom orbital spinning wheel rendered using Jetpack Compose Canvas.
- Smooth animated wheel rotation.
- Start spinning using the center control or Spin button.
- Highlight the winning segment beneath the pointer.
- Display the full winning choice in a dedicated result sheet.
- Keep the previous result visible under Last Pick.
- Support longer choice labels through numbered segments and a corresponding choice key when necessary.

### 🧠 Reliable Selection & State Management

- Select the winning entry before starting the animation.
- Calculate the final rotation angle using the selected entry index.
- Maintain stable entry IDs, including when multiple choices have identical labels.
- Restore editor drafts through SavedStateHandle.

### 🌌 Modern UI & Design

- Custom Cosmic Aurora Fusion backgrounds.
- Aurora Orbital Fusion card styling.
- Material Design 3 components.
- Reusable Compose UI components.
- Animated visual feedback and responsive screen layouts.

---

## 🛠️ Tech Stack & Architecture

### Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Kotlin |
| Platform | Native Android |
| Minimum SDK | API 24 (Android 7.0) |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| UI Framework | Jetpack Compose |
| Design System | Material Design 3 |
| Custom Graphics | Compose Canvas |
| State Management | ViewModel, StateFlow |
| Asynchronous Programming | Kotlin Coroutines |
| Navigation | Navigation Compose |
| State Restoration | SavedStateHandle |
| Dependency Injection | Koin |
| Local Persistence | Preferences DataStore |
| Testing | JUnit, Compose UI Testing |

### Architecture Overview

The application uses an MVVM-oriented architecture with Jetpack Compose for declarative UI development and observable state management.

- **UI Layer:** Compose screens and reusable Material 3 components display application content.
- **ViewModel Layer:** Manages screen state, user interactions, and wheel-related operations.
- **State Management:** StateFlow provides observable state updates to Compose screens.
- **Navigation:** Navigation Compose manages transitions between Home, My Wheels, Editor, Spinner, and Result screens.
- **Data Layer:** Preferences DataStore handles local custom-wheel persistence.
- **Dependency Injection:** Koin manages application dependencies.
- **Rendering & Animation:** Compose Canvas draws the orbital wheel and handles animated rotation and winner highlighting.

### Custom Wheel Selection Logic

The application selects the winning entry index before starting the wheel animation.

The animation calculates its final stopping angle using the selected index, ensuring that the visually highlighted segment corresponds to the actual selected result.

Stable entry IDs distinguish choices even when their display labels are identical.

---

## 🏗️ Project Structure

The application follows a single-module Android project structure.

Main source package:

`com.example.spindecisionwheel`

| Package | Responsibility |
|---|---|
| `ui/home` | Quick Picks and saved custom-wheel management |
| `ui/editor` | Create and Edit Wheel screens and editor state |
| `ui/wheel` | Canvas rendering, spin state, results, and wheel previews |
| `ui/theme` | Shared styles, colors, and custom background drawing |
| `ui/navigation` | Navigation routes and screen transitions |
| `model` | Wheel and entry data models |
| `data` | Selection rules and local persistence |

---

## 🧠 Technical Challenges Faced & Solutions

| # | Engineering Challenge | Technical Solution |
|---|---|---|
| 1 | **Custom Wheel Rendering** | Used Jetpack Compose Canvas to draw an orbital wheel with dynamically generated segments and highlighted winning choices. |
| 2 | **Accurate Animation & Winner Selection** | Selected the winning entry before animation and calculated the final rotation angle using its index. |
| 3 | **Duplicate Choice Labels** | Implemented stable entry IDs to distinguish choices even when their display labels are identical. |
| 4 | **Editor State Restoration** | Used ViewModel and SavedStateHandle to restore editor drafts and maintain state across supported recreation scenarios. |
| 5 | **Reusable Custom Wheels** | Integrated Preferences DataStore to save, retrieve, edit, and delete custom wheels locally. |
| 6 | **Long Choice Labels** | Implemented numbered wheel segments with a corresponding number key when full labels cannot fit inside the wheel. |
| 7 | **Consistent Save Actions** | Implemented separate Save and Save & Open Wheel actions to support different navigation destinations after saving. |

---

## 🚀 How to Build & Run

### Prerequisites

- Android Studio with support for the project's Gradle and Android Gradle Plugin versions.
- Android SDK Platform 37.
- A compatible Gradle JDK.
- Android emulator or physical device running Android 7.0 (API 24) or later.

### Clone the Repository

```bash
git clone https://github.com/malikawaisabbas7/SpinDecisionWheel.git

cd SpinDecisionWheel
```

### Open in Android Studio

1. Open the project root directory.
2. Allow Gradle to synchronize dependencies.
3. Ensure Android SDK Platform 37 is installed.
4. Select the `app` run configuration.
5. Launch the application on an emulator or connected Android device.

### Build Debug APK

**Windows PowerShell:**

```powershell
.\gradlew.bat :app:assembleDebug
```

**macOS / Linux:**

```bash
./gradlew :app:assembleDebug
```

The generated APK is available at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🧪 Testing & Quality Assurance

The project includes JVM unit tests and Compose UI instrumentation tests.

### Run Unit Tests & Lint

**Windows:**

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```

**macOS / Linux:**

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug
```

### Run Instrumentation Tests

Requires a connected Android device or running emulator.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Verified Test Coverage

The test suite covers:

- Preset navigation.
- Spinner and result behavior.
- Editor validation.
- Editor state restoration.
- Save action destinations.
- Fixed Save-button positioning when the number of options changes.

**Latest reported test result:** All 11 instrumentation tests passed on a TECNO LD7 device for the Save-action build.

---

## 🤝 Need a Custom Android App Built?

I help startups, businesses, and individuals build native Android applications using Kotlin, Jetpack Compose, and modern Android development practices.

Available for:

- Custom Android application development.
- Jetpack Compose UI development.
- Interactive UI and animation implementation.
- Local database and DataStore integration.
- Android application maintenance and improvements.

- 💼 **LinkedIn:** [Awais Abbas](https://www.linkedin.com/in/awaisabbas7/)
- 💻 **GitHub:** [malikawaisabbas7](https://github.com/malikawaisabbas7)
- 🌐 **Portfolio:** [awaisabbas.vercel.app](https://awaisabbas.vercel.app/)

---

<p align="center">
  <b>Built with Kotlin ❤️ to make everyday decisions easier and more fun.</b>
</p>
