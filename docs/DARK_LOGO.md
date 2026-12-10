# Dark logo & launcher

## In-app (home / legacy window background)

| Resource | Use |
|----------|-----|
| `drawable/logo_paiggy.png` | Light home, day `splash_screen` layer-list |
| `drawable/logo_paiggy_dark.png` | Dark home, night `splash_screen` layer-list |

Source candidates: `logo/test/` (including `PaiggySudoku_Drak.png` for dark).

## Cold-start splash (Android 12+)

The system splash shows the **launcher adaptive icon**, not `logo_paiggy*`.
That icon is:

- `drawable/ic_launcher_foreground.png` (light)
- `drawable-night/ic_launcher_foreground.png` (dark)
- Background: `ic_launcher_background` (`#F7F3EB` / night `#1C1820`)

`Theme.PaiggySudoku` is a `Theme.SplashScreen`; Appearance is applied via
`AppCompatDelegate` so the next cold start picks the matching night/day splash.

## Can the home-screen app icon follow light/dark?

**Partly.** Night-qualified adaptive icon resources can switch with **system**
dark mode (and with in-app Appearance once night mode is synced). Launchers
decide when to refresh; many only update after a theme change, reinstall, or
reboot — they do **not** animate with every in-app toggle the way Home does.
