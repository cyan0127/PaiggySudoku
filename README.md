# PaiggySudoku

Quiet offline Sudoku app.

**Slogan:** Remembering a clever heart.

Dedicated to a beloved Border Collie.

## Theme
- Background: `#F7F3EB` (warm cream)
- Accent: `#7B6B9A` (quiet purple)
- Fonts: Literata (titles), DM Sans (UI) — place .ttf files in `app/src/main/res/font/`

## Current Status
- [x] Project skeleton (Kotlin + Jetpack Compose)
- [x] Theme colors locked
- [x] Home screen (refined decoration + rounded buttons)
- [x] Daily puzzle + Practice mode (with difficulty)
- [x] Board with thinner lines, smart highlighting + conflict
- [x] Rounded number pad + action buttons
- [x] Pencil marks (3×3 mini grid)
- [x] Polished statistics (with average time)
- [x] Achievements (12 items) + unlock display on completion
- [x] Custom fonts placeholder
- [x] Timer with Pause (works for daily too)
- [x] Refined completion animation
- [x] Quiet conflict indicator
- [x] Logo ready in `logo/PaiggySudoku.png`
- [ ] Set logo as launcher icon (use Image Asset)
- [ ] Further polish

## Achievements
- First Step / Three in a Row / Week of Quiet / Two Weeks
- Ten / Twenty-Five / Fifty / Hundred puzzles
- Quick Mind (under 5 min) / Patient (1 hour total)
- Hard Mode / Hard Five

## Features
- Fully offline (no INTERNET permission)
- Daily puzzles + Practice (Easy / Medium / Hard)
- Smart highlighting + conflict detection
- Pencil marks in 3×3 mini grid
- Rounded buttons throughout
- Timer with Pause
- Completion shows newly unlocked achievements
- Statistics & Achievements

## Build
1. Clone the repo
2. Open in Android Studio (Hedgehog or newer)
3. Sync Gradle
4. (Optional) Add Literata and DM Sans .ttf to `res/font/`
5. Set app icon: right-click `res` → New → Image Asset → use `logo/PaiggySudoku.png`, background `#F7F3EB`
6. Run on device or emulator (minSdk 26)

## Tech
- Kotlin + Jetpack Compose
- Local only (DataStore for persistence)
