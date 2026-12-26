# PaiggySudoku

Quiet offline Sudoku app.

**Slogan:** Remembering a clever heart.  
**Version:** 0.2.5  
**License:** MIT (code) — see [ASSETS.md](ASSETS.md) for logo / memorial imagery  
**Release:** [v0.2.5](https://github.com/cyan0127/PaiggySudoku/releases/tag/v0.2.5)

Dedicated to a beloved Border Collie.

## What’s new in 0.2.5

Saved-progress fix on top of 0.2.4:

- **Saves:** saving and clearing progress now run in order, so the latest action always wins
- **Finished or discarded games:** old progress no longer risks coming back after a puzzle is solved or left without saving
- **Switching games:** moving between practice and the daily keeps the newer board

Daily challenge rules and the 12 achievements are unchanged.

## What’s new in 0.2.4

Solve-time fix on top of 0.2.3:

- **Completion:** the finish dialog keeps the time from the moment the puzzle is solved
- **Stats:** that same time is what Home and Statistics record, so the dialog and the average stay on the same second
- **Pause:** pausing still stops the timer on the current second

Daily challenge rules and the 12 achievements are unchanged.

## What’s new in 0.2.3

Daily Challenge card follow-up on top of 0.2.2:

- **Home:** after today’s daily is solved, the card keeps the Done badge and shows only the difficulty on the third line
- **Start / Continue:** still show difficulty plus the action, such as Medium · Start
- **Short screens:** the home header tightens so the daily card title can peek above the stats, while Practice stays first

Daily challenge rules and the 12 achievements are unchanged.

## What’s new in 0.2.2

Daily Challenge card information on top of 0.2.1:

- **Home:** under the date, the daily card shows Medium and Start / Continue / Done
- **Continue:** shown when today’s daily board was saved, including a board that was only opened
- **Done:** completing today’s daily still marks the card Done
- **Status pill:** Unfinished is now Ready / 可挑戰 / プレイ可 / 플레이 가능

Daily challenge rules and the 12 achievements are unchanged.

## What’s new in 0.2.1

Quiet visual polish on top of 0.2.0:

- **Home / stats:** the three summary columns share one baseline in English, 繁體中文, 日本語, and 한국어
- **Home:** 「日常練習」 and 「每日挑戰」 share the same left edge
- **Readability:** light conflict digits and the home / splash slogan sit a little deeper, still close to the 0.2.0 look
- **Touch:** home, in-game icon buttons, and the settings haptic test button are 48dp
- **Board:** grid lines are slightly stronger and stay light
- **Motion:** splash fade and the completion dialog skip animation when system animations are off
- **Large type:** the stats summary card grows instead of clipping wrapped labels

Daily challenge rules and the 12 achievements are unchanged.

## What’s new in 0.2.0

Light and dark UI refresh on top of 0.1.2:

- **Home:** practice card with an in-place difficulty menu, Start practice, daily challenge kept below, and a compact stats strip
- **Play:** given digits and player digits are visually distinct; pause overlay covers the board; theme toggle stays available during a game
- **Appearance:** unified light / dark palette, updated home and splash artwork, and a light launcher icon
- **Splash:** light and dark launch screens follow the in-app theme, with one recorded system-splash exception when the app is Light and the device is Dark
- **Test mode:** enabling it shows Quick test on Home; only that session uses the test board, and regular games stay unchanged
- **Language:** dropdowns and dialogs follow the in-app language

Daily challenge rules and the 12 achievements are unchanged.

## What’s new in 0.1.2

Gameplay correctness and save robustness on top of 0.1.1:

- **Completion:** a board must match the puzzle solution before it counts as solved
- **Generation:** practice / daily puzzles are uniqueness-checked (exactly one solution)
- **Streaks:** daily streak advances by calendar day, not by puzzle completion count
- **Saves:** snapshots are structurally validated on restore; load path has a schema migration entry point (schema still v1)
- **QA / repo:** on-device checklist (`docs/DEVICE_QA.md`), issue templates, core unit tests for engine / codec / migrations, and a first Compose UI test pass for start / fill / notes / restore

## What’s new in 0.1.1

Playable polish and persistence on top of the 0.1.0 core:

- **i18n:** English, 繁體中文, 日本語, 한국어 + in-app language list (no flash on switch)
- **Appearance:** System / Light / Dark (default: follow system)
- **Persistence (DataStore):**
  - Preferences (conflicts, auto-clear notes, haptics)
  - Statistics & achievements progress
  - In-progress game snapshot (board, notes, time, mistakes; daily uses `lastDailyDate`)
- **Gameplay UX:** Reset / Check, opaque pause, haptics, auto-clear peer pencil marks, exit confirm with saved progress
- **UI:** Safe insets, unified home menu buttons, logo on home, launcher icon assets

## Theme

- Light: `#F7F3EB` (warm cream) + `#6D5D8C` (primary)
- Dark: `#1C1820` background + `#8E82A8` (primary)
- Conflict colors adapt to the current theme
- Fonts: system serif / sans-serif; Literata and DM Sans remain optional — see `docs/FONT_README.md`

## Status

**0.2.5 — tagged test build** for the save / clear order so finished or discarded progress stays gone.

### Core (from 0.1.0)

- [x] Daily puzzle (date-seeded)
- [x] Practice mode (Easy / Medium / Hard)
- [x] Pencil marks, undo / erase, timer + pause
- [x] Mistake counting, completion dialog
- [x] Statistics & 12 achievements
- [x] Fully offline (VIBRATE only; no INTERNET)

### Added / improved in 0.1.1

- [x] Multi-language + appearance modes
- [x] Settings / stats / game progress persistence
- [x] Haptics, Check / Reset, peer note auto-clear
- [x] Launcher icon + home logo
- [x] Hidden debug panel (tap version 5× in Settings): copy seed/board, export save JSON

### Added / improved in 0.1.2

- [x] Solution-matched completion + unique puzzle generation
- [x] Calendar-day streak counting
- [x] Snapshot validation + schema migration entry point on load
- [x] Core JVM unit tests (engine, codec, migrations)
- [ ] Longer soak testing (daily continue, prefs across restarts)
- [ ] Further UI adjustments as needed

### Added / improved in 0.2.0

- [x] Light and dark V2 layouts for home, play, pause, stats, achievements, and settings
- [x] Splash screen and launcher icon refresh
- [x] Isolated Quick test session
- [x] In-app language applied inside dropdowns and dialogs

### Added / improved in 0.2.1

- [x] Home and stats summary columns aligned across locales
- [x] Daily-challenge card inset matched to the practice card
- [x] Quiet contrast, 48dp controls, and large-type stats card fixes

### Added / improved in 0.2.2

- [x] Daily card shows difficulty and Start / Continue / Done
- [x] Continue follows a same-day daily save
- [x] Status pill wording softened in all four languages

### Added / improved in 0.2.3

- [x] Solved daily card keeps the Done badge and shows difficulty only
- [x] Short home screens peek the daily card title under Practice

### Added / improved in 0.2.4

- [x] Finish dialog time frozen at the solved second
- [x] Home and Statistics record that same solved time

### Added / improved in 0.2.5

- [x] Snapshot saves and clears run in order, so the latest one wins
- [x] First Compose UI tests, plus CI for JVM tests and UI-test compilation

## Features

- Offline daily + practice Sudoku
- Notes, conflicts highlight, auto-clear peers
- Appearance & language in Settings
- Stats, achievements, quiet haptic feedback
- Resume unfinished daily (and same-difficulty practice) after kill / leave
- Light and dark splash screens

## Build

1. Clone the repo  
2. Open in Android Studio (Hedgehog or newer)  
3. Sync Gradle (`gradle-wrapper` + local SDK)  
4. (Optional) Add Literata / DM Sans `.ttf` under `app/src/main/res/font/`  
5. Run on device or emulator (**minSdk 26**)

JVM unit tests: `./gradlew :app:testDebugUnitTest` (Windows: `gradlew.bat :app:testDebugUnitTest`)  
Instrumented UI tests: `./gradlew :app:connectedDebugAndroidTest` (run on an emulator or dedicated test device; the tests clear in-progress snapshots)

Debug APK (when built): `app/build/outputs/apk/debug/app-debug.apk`

## Persistence notes

Three Preferences DataStores (`schema_version` = 1):

| Store | Contents |
|-------|----------|
| `app_prefs` | Conflict highlight, auto-clear pencil, haptics |
| `stats` | Completions, streaks, total/avg time, hard clears |
| `game_snapshot` | In-progress board, marks, timer, mistakes, daily date / seed |

Language and appearance also persist (SharedPreferences).

On load, `game_snapshot` is migrated by schema version (untagged legacy → v1) and then structurally validated; failed loads leave the stored blob untouched.

## Tech

- Kotlin + Jetpack Compose + Material 3  
- DataStore Preferences  
- Local only  

## License

- **Code & docs:** [MIT](LICENSE)  
- **Logo / Paiggy memorial assets:** not under MIT — all rights reserved; see [ASSETS.md](ASSETS.md)

## Docs

- [CONTRIBUTING.md](CONTRIBUTING.md) — how to contribute  
- [docs/GITHUB_FLOW.md](docs/GITHUB_FLOW.md) — branch / PR / tag / release rules  
- [docs/DEVICE_QA.md](docs/DEVICE_QA.md) — on-device QA checklists for open fix PRs  
- Instrumented UI tests: `./gradlew :app:connectedDebugAndroidTest` (emulator or dedicated test device)  
- [docs/V2/PaiggySudoku-v0.2.0-ui-spec.md](docs/V2/PaiggySudoku-v0.2.0-ui-spec.md) — 0.2.0 UI specification  

- `ICON_NOTE.md` — launcher icon notes  
- `docs/FONT_README.md` — optional fonts  
- `docs/DARK_LOGO.md` — dark home and splash artwork  
- `ASSETS.md` — logo & memorial asset terms  
- Logo source: `logo/test/PaiggySudoku.png`
