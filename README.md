# Spin Decision Wheel

Spin Decision Wheel is a native Android app for choosing between everyday options. Open a ready-made wheel or build one from your own list, then spin to pick one choice at random. Custom wheels are saved on your device and can be edited and reused from **My Wheels**.

## Screenshots

| Home | My Wheels | Create Wheel |
| :---: | :---: | :---: |
| <img src="docs/screenshots/home.png" alt="Home screen with the Create my own wheel action and Quick Picks cards" width="220"> | <img src="docs/screenshots/my-wheels.png" alt="My Wheels section with saved custom wheels and their action menus" width="220"> | <img src="docs/screenshots/editor.png" alt="Create Wheel editor with a live preview, option inputs, and both save actions" width="220"> |

| Edit Wheel | Spinner | Result |
| :---: | :---: | :---: |
| <img src="docs/screenshots/edit.png" alt="Edit Wheel screen with a saved wheel and its editable choices" width="220"> | <img src="docs/screenshots/wheel.png" alt="Orbital spinner with the winning segment highlighted, the Last pick card, and the Spin button" width="220"> | <img src="docs/screenshots/result.png" alt="Result sheet showing the full winning choice and its confirmation button" width="220"> |

## What you can do

- **Start with a Quick Pick.** Choose *What should we eat?*, *Movie night*, *Date night*, *Weekend plan*, *Friends challenge*, or *Who does it?*
- **Build a wheel with 2–12 choices.** Name the wheel, add or remove options, and see a live preview as you edit.
- **Choose what happens after saving.** In Create Wheel, **Save** returns to Home and adds the wheel to **My Wheels**. **Save & open wheel** saves it and opens the spinner immediately.
- **Manage saved wheels.** Reopen, edit, or delete custom wheels from **My Wheels**. Each saved wheel has a thumbnail that reflects its choices.
- **Spin from either control.** Tap the wheel center or **Spin the wheel**. The winning segment stops under the pointer, and the result sheet shows the full choice. The previous result remains visible under **Last pick** during the next spin.
- **Read longer choices.** The wheel fits and wraps labels where space permits. When a label cannot fit, the wheel uses numbered segments and provides a number key with the full choices.

## Built with

| Technology | Role |
| --- | --- |
| Kotlin, Coroutines, and StateFlow | App logic and observable screen state |
| Jetpack Compose and Material 3 | Screens, controls, and shared design components |
| Compose Canvas | Orbital wheel, animated rotation, winner highlight, and previews |
| AndroidX ViewModel, SavedStateHandle, and Navigation Compose | Screen state, editor draft restoration, and navigation |
| Koin | Dependency injection |
| Preferences DataStore | Local custom-wheel storage |
| JUnit and Compose UI testing | Unit and Android instrumentation tests |

The app is a single Android module. Its **Cosmic Aurora Fusion** backgrounds and **Aurora Orbital Fusion** cards are drawn in Compose. The wheel selects an entry index before it animates and calculates the stop angle from that index. Stable entry IDs keep choices distinct even when their labels are identical.

## Run locally

The app runs on **Android 7.0 (API 24) or later**. The project compiles against and targets **API 37**.

1. Clone the repository and open its root in Android Studio.
2. Install the Android SDK Platform for API 37 through SDK Manager and sync the project. Use a Gradle JDK compatible with the checked-in wrapper and Android Gradle Plugin.
3. Select the `app` configuration and run it on an emulator or a connected Android device.

To build the debug APK from the repository root:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. On macOS or Linux, use `./gradlew` in place of `.\gradlew.bat`.

## Testing

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

The connected test command requires an emulator or Android device. The suite covers preset navigation, spinner and result behavior, editor validation and restoration, save destinations, and fixed Save-button positioning as the number of options changes. The latest Save-action build passed all **11 instrumentation tests** on a **TECNO LD7**.

## Source layout

| Package under `app/src/main/java/com/example/spindecisionwheel/` | Contents |
| --- | --- |
| `ui/home` | Quick Picks and custom-wheel management |
| `ui/editor` | Create and Edit Wheel screens and editor state |
| `ui/wheel` | Canvas renderer, spin state, results, and wheel previews |
| `ui/theme` | Shared styles, colors, and background drawing |
| `ui/navigation` | Screen routes |
| `model` and `data` | Wheel and entry models, selection rules, and persistence |
