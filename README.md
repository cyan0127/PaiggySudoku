# PaiggySudoku

Quiet offline Sudoku app.

**Slogan:** Remembering a clever heart.

Dedicated to a beloved Border Collie.

## Theme
- Light: `#F7F3EB` (warm cream) + `#7B6B9A` (quiet purple)
- Dark: `#1C1820` background + softer purple
- Conflict colors adapt to the current theme
- Fonts: Literata (titles), DM Sans (UI) — optional, place `.ttf` files in `app/src/main/res/font/`

## Status
Ready for testing.

- [x] Daily puzzle (date-seeded)
- [x] Practice mode with difficulty (Easy / Medium / Hard)
- [x] Light and Dark theme
- [x] Smart highlighting + conflict detection (toggleable)
- [x] Pencil marks (3×3 mini grid)
- [x] Mistake counting
- [x] Timer with Pause
- [x] Completion dialog (time, mistakes, new achievements)
- [x] Statistics (including hard completions and average time)
- [x] 12 achievements
- [x] Settings (dark mode, conflicts, auto-clear pencil)
- [x] Logo provided in `logo/PaiggySudoku.png`
- [ ] Set logo as launcher icon (manual step below)

## Features
- Fully offline (no INTERNET permission)
- Daily puzzles + Practice
- Theme switching
- Undo / Erase
- Statistics & Achievements & Settings

## Build
1. Clone the repo
2. Open in Android Studio (Hedgehog or newer)
3. Sync Gradle
4. (Optional) Add Literata and DM Sans `.ttf` to `app/src/main/res/font/`
5. Set app icon: right-click `app/src/main/res` → **New → Image Asset** → use `logo/PaiggySudoku.png`, background `#F7F3EB`
6. Run on device or emulator (minSdk 26)

## Notes
- Stats currently live in memory (reset on app restart). DataStore file exists for future persistence.
- See `ICON_NOTE.md` for the icon setup details.

## Tech
- Kotlin + Jetpack Compose
- Local only
