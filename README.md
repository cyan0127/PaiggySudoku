# PaiggySudoku

Quiet offline Sudoku app.

**Slogan:** Remembering a clever heart.  
**Version:** 0.1.2  
**License:** MIT (code) — see [ASSETS.md](ASSETS.md) for logo / memorial imagery  
**Release:** [v0.1.2](https://github.com/cyan0127/PaiggySudoku/releases/tag/v0.1.2)

Dedicated to a beloved Border Collie.

## What’s new in 0.1.2

Gameplay correctness and save robustness on top of 0.1.1:

- **Completion:** a board must match the puzzle solution before it counts as solved
- **Generation:** practice / daily puzzles are uniqueness-checked (exactly one solution)
- **Streaks:** daily streak advances by calendar day, not by puzzle completion count
- **Saves:** snapshots are structurally validated on restore; load path has a schema migration entry point (schema still v1)
- **QA / repo:** on-device checklist (`docs/DEVICE_QA.md`), issue templates, core unit tests for engine / codec / migrations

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

- Light: `#F7F3EB` (warm cream) + `#7B6B9A` (quiet purple)
- Dark: `#1C1820` background + softer purple
- Conflict colors adapt to the current theme
- Fonts: Literata (titles), DM Sans (UI) — optional; see `docs/FONT_README.md`

## Status

**0.1.2 — tagged test build** for multi-day device soak and further UI iteration.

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

## Features

- Offline daily + practice Sudoku
- Notes, conflicts highlight, auto-clear peers
- Appearance & language in Settings
- Stats, achievements, quiet haptic feedback
- Resume unfinished daily (and same-difficulty practice) after kill / leave

## Build

1. Clone the repo  
2. Open in Android Studio (Hedgehog or newer)  
3. Sync Gradle (`gradle-wrapper` + local SDK)  
4. (Optional) Add Literata / DM Sans `.ttf` under `app/src/main/res/font/`  
5. Run on device or emulator (**minSdk 26**)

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

- `ICON_NOTE.md` — launcher icon notes  
- `docs/FONT_README.md` — optional fonts  
- `docs/DARK_LOGO.md` — drop in `logo_paiggy_dark.png` for night splash / home  
- `ASSETS.md` — logo & memorial asset terms  
- Logo source: `logo/PaiggySudoku.png`
