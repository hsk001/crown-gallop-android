# Crown & Gallop

**Crown & Gallop** is an offline chess-puzzle game about two classic problems: placing queens so none attack each other (N-Queens) and moving a knight to visit every square once (the Knight's Tour). It is built as a single HTML file and packaged as an Android app that runs the same game in a WebView.

Coded by **hsk001** 

---

## Features

### Two games
- **N-Queens:** place queens on an N×N board so that no two attack each other. Works on the classic 8×8 and other board sizes.
- **Knight's Tour:** find a path where the knight visits every square exactly once.

### Four sections
- **Play:** the board, hints, undo and redo, and a check button.
- **Learn:** guided lessons on the ideas behind each puzzle.
- **Settings:** look, display, sound, rules, share, export and progress, each in its own section.
- **Guide:** a quick reference for the controls and the rules.

### Rules and overlays
- **Overlays** highlight the board in different ways: Clean, Study and Purist modes, plus Parity, Exits, Danger, Cut points, Attack and Legal markers.
- **Rules** include toroidal (wrap-around) edges and a hole editor, to make custom boards.
- **Seeds** let you share a specific puzzle. Each completed game shows its seed, for example `CG1-SG-BLYXAX`.

### Sound
- **Sonification:** a Knight's Tour becomes a melody. Parity picks the timbre, so each knight move alternates two voices.
- **Musical scales:** choose the key and scale (Sargam, pentatonic, major, minor, dorian and others).
- **Ambient pad**, **haptic feedback** (vibration on supported devices) and **screen narration** are optional.
- A mute button in the top bar silences everything at once.

### Themes and look
- Ten themes, including Regal Emerald, Ivory Study Green and Blue, Midnight Neon, Neon Arcade, Classic Walnut, Ocean Deep, Sakura Court, Neon Pink and Matrix Green.
- Animated background and celebrations. Turn **Victory animations** off in Settings to keep the win sound and popup without the confetti and fireworks. **Calm visuals** reduces all motion.

### Exports
- **PNG** image of the current board.
- **Contact sheet:** 12 frames of a solution.
- **SVG poster** (1200×1600) for printing.
- **Worksheet pack:** six puzzles with an answer key.
- **WebM video** of a tour, with or without the live soundtrack.

Exports save to Downloads on Android 10 and newer. On Android 7 to 9 they go to the app's own Downloads folder.

### Works offline
Everything is in one file. There's no account, no server and no internet connection needed. Progress is stored on the device.

---

## Requirements

### To play the HTML version
Any modern browser (Chrome, Edge, Firefox, Safari or Brave). Open `index.html` directly.

### To build the Android app
- **Android Studio** (Ladybug 2024.2 or newer), or a GitHub account to build in the cloud
- **JDK 17**
- **Android SDK 35** with build tools 35.0.0
- **Gradle 8.9** (the included Gradle configuration uses Android Gradle Plugin 8.7.3)

### Android device
- Android 7.0 (API 24) or newer
- Vibration needs a device with a vibration motor (optional)

---

## Project structure

```
crown-gallop-android/
├── app/
│   ├── build.gradle.kts          app build, debug and release settings
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/
│       │   ├── index.html        the game (single file)
│       │   └── crown_bridge.js   browser behaviour for the WebView
│       ├── java/com/crowngallop/app/
│       │   └── MainActivity.java hosts the game, saves exports, handles Back
│       └── res/                  icons, colours, themes
├── store/play_icon_512.png       Google Play listing icon
├── web/                          icons for the standalone HTML
├── .github/workflows/android.yml automatic builds on GitHub
├── make_launcher.py              icon generator
└── make_icons_final.py           full icon set generator
```

---

## Build

### On GitHub (no computer needed)
1. Push the project to a repository.
2. Open **Actions** → **Android build**. It runs on every push.
3. Download **crown-gallop-debug-apk** from the finished run and install `app-debug.apk`.

To build a signed release APK, open **Actions** → **Android build** → **Run workflow**, then download **crown-gallop-release-apk**.

### On your computer
```
./gradlew :app:assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease    # app/build/outputs/apk/release/app-release.apk
```

Or open the folder in Android Studio and press Run.

---

## Release signing

Release builds are signed with your own keystore. The keystore file and its passwords are stored as GitHub repository secrets, never in the code:

| Secret | Contents |
|---|---|
| `KEYSTORE_BASE64` | The keystore file, base64-encoded |
| `KEYSTORE_PASSWORD` | The keystore password |
| `KEY_ALIAS` | The key alias |
| `KEY_PASSWORD` | The key password |

**Keep a backup of the keystore file and its passwords.** If they are lost, you cannot publish updates to the same app. Increase `versionCode` in `app/build.gradle.kts` before every new release.

---

## Permissions

The app asks for one permission:
- **VIBRATE**, for haptic feedback. It has no internet access and no storage permission.

---
## Licence

Crown & Gallop is licensed under the Apache License 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

If you fork or modify this project, keep the copyright notice and the NOTICE file, and state the changes you made.

