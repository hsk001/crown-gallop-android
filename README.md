# Crown & Gallop: Android

Android wrapper for `crown_gallop_v8_7` (Teaching Edition). The game runs unchanged
from `app/src/main/assets/index.html` inside a WebView, with a small bridge script
for the browser behaviors a WebView doesn't provide by default.

## Build

1. Install Android Studio (Ladybug 2024.2 or newer) with the Android SDK, API 35.
2. Open this folder in Android Studio. It will offer to create the Gradle wrapper; accept.
   (The wrapper isn't included because it has to be generated on your machine.)
3. Run on a device or emulator (minSdk 24 / Android 7.0+).
   For a release build: Build > Generate Signed App Bundle, using your own keystore.
   The release build type currently signs with the debug key as a placeholder.

## What makes it behave like the browser version

| Browser feature | How it's handled |
|---|---|
| Serving the page | `WebViewAssetLoader` at `https://appassets.androidplatform.net`, so Web Workers, localStorage and clipboard work as on a secure origin. |
| PNG / SVG / WebM exports | The game saves blobs through a link with `download`. `crown_bridge.js` catches that click and passes the bytes to `CrownBridge.saveFile`, which writes to **Downloads** (MediaStore on Android 10+). |
| Soundtrack (Web Audio) | `mediaPlaybackRequiresUserGesture = false`. |
| WebM with live soundtrack | `MediaRecorder` and `captureStream` are enabled by the WebView; the game's own fallbacks still apply. |
| Vibration / haptics | `VIBRATE` permission added in the manifest. |
| Back button | Closes an open dialog first, then exits, like Escape in a browser. |
| Saved progress | `localStorage` is persisted by the WebView. |
| Rotation | Handled in place (`configChanges`), so the game doesn't reload and lose state. |
| Pause | Animations and timers pause when the app is backgrounded, like a hidden tab. |

## Flicker and layering

- The game's HTML (v8.9) carries its own GPU-layer and stacking fixes: the board's transform layers, the animated trail, the floating background and the knight piece are each promoted. The Android bridge adds no CSS of its own, so it can't fight those rules.
- Board stacking order (inside `.binner`, which is its own stacking context): squares and queens at z-index 2, the trail `.bsvg` at 3, step numbers `.nm` at 5, the knight `.rider` at 6. `.bgrid` has no transform, so it doesn't trap the step numbers.
- Android-side: hardware acceleration is set explicitly, the WebView background is the game's dark colour (no white flash), rotation doesn't recreate the Activity (no reload flicker), and `adjustPan` avoids a relayout when the keyboard opens.

If you still see flicker, please send the device model, Android version, the Android System WebView version (Settings > Apps > Android System WebView), and the theme and screen where it appears.

## Known differences

- Android 7 to 9: exports go to the app's Downloads folder (`Android/data/com.crowngallop.app/files/Download`), not the public Downloads folder, because that needs a runtime permission. Android 10 and newer use the public Downloads folder.
- Hardware-specific things that a real browser exposes (`navigator.share`, file pickers) are not used by the game and are not added.

## Icons

Final icon: **R1 Regal Emerald, rounded square** (queen in the background, knight on top, gold border).

- `app/src/main/res/mipmap-*/ic_launcher.png` and `ic_launcher_round.png`: legacy launcher icons, 48 to 192 px (Android 7.1 and older).
- `ic_launcher_background.png` and `ic_launcher_foreground.png`, with `mipmap-anydpi-v26/ic_launcher*.xml`: adaptive icon, 108 to 432 px. The background carries the border so the system mask clips it cleanly. The foreground keeps the artwork inside the 66dp safe circle.
- `store/play_icon_512.png`: Google Play listing icon (square, 512 px).
- `web/icon-16.png`, `icon-32.png`, `icon-48.png`, `icon-180.png`, `icon-192.png`, `icon-512.png`: favicon, Apple touch and PWA sizes for the standalone HTML (rounded square).

Regenerate with `python3 make_icons_final.py <project-dir>`.

## Checks done in this environment

- The bridge script and the game's inline scripts pass `node --check`.
- `MainActivity.java` parses (javalang). A full Gradle/Android build was not run here because the Android SDK isn't available in this environment.

## Test checklist (on a device)

- [ ] App launches to the menu without a white flash
- [ ] Both games play, undo/redo, hints and solve work
- [ ] Theme switching and settings persist after closing and reopening the app
- [ ] Sound on/off and soundtrack play
- [ ] Export PNG, SVG poster, worksheet pack and WebM save to Downloads and show a toast
- [ ] Vibration works on a phone that has a motor
- [ ] Settings: the highlighted tab always matches the section on screen, both when tapping a tab and when scrolling (including the last section at the bottom)
- [ ] Settings > Victory animations off: a win still counts and plays the sound, but no confetti, fireworks or board effects appear
- [ ] Back closes an open dialog, then exits
- [ ] Rotating the device keeps the board and timer
- [ ] Step numbers show above the trail line and the knight sits on top of everything
- [ ] Animations run smoothly on the background and in the play area
