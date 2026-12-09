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
- [x] Home screen (with subtle decoration)
- [x] Daily puzzle generation (date-seeded)
- [x] Playable board with smart highlighting + conflict detection
- [x] Rounded number pad + action buttons
- [x] Pencil marks (3×3 mini grid)
- [x] Polished statistics screen
- [x] Achievements system
- [x] Custom fonts placeholder
- [x] Timer
- [x] Subtle completion animation
- [x] Quiet conflict indicator
- [x] Logo ready in `logo/PaiggySudoku.png`
- [ ] Set logo as launcher icon (use Image Asset)
- [ ] Further polish

## Features
- Fully offline (no INTERNET permission)
- Daily puzzles
- Smart row/column/box + same-number highlighting
- Conflict highlighting (soft red) + quiet indicator
- Pencil marks in 3×3 mini grid
- Rounded number pad and buttons
- Undo / Erase
- Timer
- Subtle completion animation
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
