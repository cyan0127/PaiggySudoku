# PaiggySudoku

Quiet offline Sudoku app.

**Slogan:** Remembering a clever heart.

Dedicated to a beloved Border Collie.

## Theme
- Light: `#F7F3EB` background + `#7B6B9A` accent
- Dark: `#1C1820` background + softer purple
- Conflict colors adapt to theme
- Fonts: Literata (titles), DM Sans (UI) — place .ttf files in `app/src/main/res/font/`

## Current Status
- [x] Project skeleton (Kotlin + Jetpack Compose)
- [x] Light + Dark theme (board, home, conflict all adapt)
- [x] Home screen (theme-aware decoration + rounded buttons)
- [x] Daily puzzle + Practice mode (with difficulty)
- [x] Board with thinner lines, smart highlighting + conflict
- [x] Rounded number pad + action buttons
- [x] Pencil marks (3×3 mini grid)
- [x] Polished statistics (with average time + hard count)
- [x] Achievements (12 items)
- [x] Settings screen (dark mode, conflicts, pencil)
- [x] Mistake counting
- [x] Completion dialog with fade-in + theme-aware button
- [x] Timer with Pause
- [x] Logo ready in `logo/PaiggySudoku.png`
- [ ] Set logo as launcher icon (use Image Asset)
- [ ] Further polish

## Features
- Fully offline (no INTERNET permission)
- Daily puzzles + Practice (Easy / Medium / Hard)
- Light / Dark theme
- Smart highlighting + conflict detection (toggleable)
- Mistake counting
- Pencil marks in 3×3 mini grid
- Auto-clear pencil (toggleable)
- Rounded buttons throughout
- Timer with Pause
- Completion dialog (time, mistakes, new achievements)
- Statistics (including hard completions) & Achievements & Settings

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
