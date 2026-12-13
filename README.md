# Crown & Gallop

![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20%7C%20Web-emerald)
![Offline](https://img.shields.io/badge/Mode-100%25%20Offline-blue)
![License](https://img.shields.io/badge/License-Apache%202.0-orange)

**Crown & Gallop** is an offline chess-puzzle game built around two classic mathematical challenges: placing queens so none attack each other (**N-Queens**) and moving a knight to visit every square once (**Knight's Tour**). Engineered as a self-contained single HTML file, it runs both directly in any modern browser and as a native Android app packaged with a custom WebView bridge.

Coded by **hsk001**

---

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/01-play-queens.png" width="240" alt="N-Queens Gameplay"/><br /><sub><b>N-Queens</b></sub></td>
    <td align="center"><img src="screenshots/02-knights-tour.png" width="240" alt="Knight's Tour Gameplay"/><br /><sub><b>Knight's Tour</b></sub></td>
    <td align="center"><img src="screenshots/03-themes.png" width="240" alt="Themes Selection"/><br /><sub><b>10 Visual Themes</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/04-settings.png" width="240" alt="Settings Menu"/><br /><sub><b>Settings & Audio</b></sub></td>
    <td align="center"><img src="screenshots/05-victory.png" width="240" alt="Victory Celebration"/><br /><sub><b>Victory Animations</b></sub></td>
    <td align="center"><img src="screenshots/06-pop-bubbles.png" width="240" alt="Pop bubbles victory animation"/><br /><sub><b>Pop Bubbles</b></sub></td>
  </tr>
</table>

---

## Features

### Two Classic Puzzles
- **N-Queens:** Place queens on an $N \times N$ board so that no two attack each other. Supports standard $8 \times 8$ as well as custom board dimensions.
- **Knight's Tour:** Plot a continuous path where the knight visits every valid square on the board exactly once.

### Four Core Sections
- **Play:** Interactive board with smart hints, undo/redo history, and instant solution checking.
- **Learn:** Guided interactive lessons explaining the mathematical concepts and strategies behind each puzzle.
- **Settings:** Organized controls for visual themes, display overlays, procedural audio, custom rules, sharing, exports, and saved progress.
- **Guide:** Quick reference for controls, gestures, and puzzle rules.

### Rules, Overlays & Seeds
- **Board Overlays:** Switch between **Clean**, **Study**, and **Purist** presets, or toggle individual markers for Parity, Exits (Warnsdorff's rule), Danger zones, Cut points, Attack lines, and Legal moves.
- **Custom Board Rules:** Enable toroidal (wrap-around) board edges or use the hole editor to carve out custom board shapes.
- **Reproducible Seeds:** Share exact puzzle configurations with others. Every completed puzzle displays its unique seed (e.g., `CG1-SG-BLYXAX`).

### Procedural Sound & Feedback
- **Tour Sonification:** Turns every Knight's Tour into a live musical sequence, using square parity to alternate between two distinct timbres.
- **Musical Scales:** Customize the root key and scale—including **Sargam**, Pentatonic, Major, Minor, Dorian, and more.
- **Immersive Feedback:** Optional ambient background pad, tactile haptic feedback (on supported devices), and screen narration, plus a quick-mute toggle in the top bar.

### Themes & Motion
- **Ten Curated Themes:** Regal Emerald, Ivory Study Green, Ivory Study Blue, Midnight Neon, Neon Arcade, Classic Walnut, Ocean Deep, Sakura Court, Neon Pink, and Matrix Green.
- **Customizable Motion:** Toggle **Victory animations** off in Settings to keep the celebratory sound and summary without confetti or fireworks, or enable **Calm visuals** to reduce background motion.
- **Pop Bubbles:** bubbles rise from the bottom of the screen, and tapping one pops it. Up to 10 are on screen at once.

### Rich Export Suite
- **PNG Snapshot:** High-resolution image of the current board state.
- **Contact Sheet:** 12-frame step-by-step visual progression of a solution.
- **SVG Poster:** Scalable $1200 \times 1600$ vector layout ready for printing.
- **Worksheet Pack:** Six generated puzzles bundled with an answer key.
- **WebM Video:** Animated replay of a completed tour, with or without the live synthesized soundtrack.

> **Storage Note:** Exports save directly to the public `Downloads` folder on Android 10 and newer, and to the app's scoped `Downloads` directory on Android 7.0–9.0.

### 100% Offline & Private
Everything lives in a single self-contained file—no accounts, no backend servers, and no internet connection required. All streaks and progress stay locally on your device.

---

## Requirements

### Web / HTML Version
Any modern browser (Chrome, Brave, Edge, Firefox, or Safari). Open `app/src/main/assets/index.html` directly.

### Building the Android App
- **Android Studio** (Ladybug 2024.2 or newer), or a GitHub account to build automatically via GitHub Actions
- **JDK 17**
- **Android SDK 35** (Build Tools `35.0.0`)
- **Gradle 8.9** (configured with Android Gradle Plugin `8.7.3`)

### Target Android Device
- **Android 7.0 (API 24)** or newer
- Vibration motor (optional, for haptic feedback)

---

## Project Structure

```text
crown-gallop-android/
├── app/
│   ├── build.gradle.kts          # App build, debug, and release configurations
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/
│       │   ├── index.html        # Complete self-contained game engine
│       │   └── crown_bridge.js   # Native WebView file export & bridge handlers
│       ├── java/com/crowngallop/app/
│       │   └── MainActivity.java # WebView host, MediaStore exports, Back navigation
│       └── res/                  # Adaptive icons, colors, and themes
├── screenshots/                  # App preview screenshots for README
├── store/play_icon_512.png       # High-res store listing icon
├── web/                          # Favicons and icons for standalone web use
├── .github/workflows/android.yml # Automated CI build workflow
├── make_launcher.py              # Launcher icon generator script
├── make_icons_final.py           # Full adaptive icon set generator
├── LICENSE                       # Apache License 2.0
└── NOTICE                        # Attribution notice

```
---

## Licence

Licensed under the Apache License 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE). If you fork or modify this project, keep the copyright notice and the NOTICE file, and state your changes.
