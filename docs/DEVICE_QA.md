# Device QA checklist

Manual / on-device checks for fix PRs. Tick items after you verify them, then tell the agent (or leave a PR comment).

**Conventions**
- Phone + USB debugging; install the build under test with `./gradlew :app:installDebug`.
- Test mode: Settings → tap version **5×** → Debug → enable **Test mode** → Home shows **Quick test**. Turn off when done.
- **Do not wait a real calendar day** for streak gaps. Day-boundary rules are covered by unit tests on #11; optional system-date spoof is noted below only if you want extra confidence.

**Last device pass:** 2026-12-26 on OnePlus 8T KB2000 (1080×2400), `main` debug `0.2.4` at `75af544`. Later passes covered Easy / Medium start timing, clue-count order, Daily streak, notes restore, corrupt-snapshot fallback, streak lapse, optional date spoof, and 0.1.1 → 0.2.4 migration. Settings **離開時不保留進度** was turned off for restore checks, then restored to on. After the remaining tests the phone was restored to completed `6`, current streak `2`, discard on, and the real calendar date. First-pass screenshots remain on [PR #42 Artifacts](https://github.com/cyan0127/PaiggySudoku/pull/42/artifacts/1).

---

## PR #10 — Unique puzzle generation

Branch: `fix/unique-puzzle-generation`  
PR: https://github.com/cyan0127/PaiggySudoku/pull/10

Goal: every generated puzzle keeps exactly one solution; generation stays usable on device.

### Checklist

- [x] **Easy** practice starts without a long freeze (target: under ~2s on OnePlus-class hardware).
- [x] **Medium** practice starts without a long freeze (same target).
- [x] **Hard** practice starts; slight delay OK, but not multi-second hang / ANR.
- **Expert** — out of scope for the current version (0.2.5), not a pending check. The engine keeps an Expert branch, but the UI does not offer it. Whether to expose it is pending a development-plan decision; add a device check here if it is approved.
- [x] After start, empty-cell count feels ordered: Easy denser clues than Medium; Medium denser than Hard (rough check by eye, or count `0`s in Debug → export board/JSON).
- [x] Play a short stretch: no “full valid-looking board that never completes against the stored solution” weirdness (pairs with #9 `isSolved`).

### Notes for the tester

- JVM smoke timing on the #10 branch (5 seeds each): Easy ~6 ms / 38 empties, Medium ~1 ms / 46, Hard ~11 ms / 52 — all unique. Compare with what you feel on device.
- If Hard exceeds ~3s cold start on phone, record the device model and approximate time in the PR.
- 2026-12-26: Easy, Medium, and Hard all opened a board with no ANR. One Easy practice was played to completion (`用時 03:17`, `錯誤 0`).
- 2026-12-26 later pass: after tapping Start, Easy and Medium boards were fully drawn at about 2 seconds, with the timer already at `00:01`. Empty-cell counts on that pass were Easy 37, Medium 46, Hard 52. Home difficulty offers Easy / Medium / Hard only, so Expert was not tested.

---

## PR #11 — Daily streak by date

Branch: `fix/daily-streak-by-date`  
PR: https://github.com/cyan0127/PaiggySudoku/pull/11

Goal: streak = consecutive **calendar days** with a **daily** clear; practice does not advance it.

### Checklist

- [x] Complete **Daily** once → Statistics **current streak** becomes `1` (or +1 if you already cleared yesterday under this build).
- [x] Complete **Daily** again the **same calendar day** (if the app allows a second clear) → streak does **not** increase again.
- [x] Complete only **Practice** → streak unchanged; puzzle count / time may still update.
- [x] Upgrade / first run without `lastStreakEpochDay`: current streak may show `0`, **best streak** still present if it existed — acceptable migration.
- [x] Open Statistics after midnight (or after a long pause): lapsed streak shows `0` without wiping best streak.

### Cross-day / gap (no waiting)

These are **not** blocked on real time passing:

- [x] **Unit-tested on the #11 branch:** same-day no double-count; yesterday → +1; gap > 1 day → reset to `1`; `normalizeStreak` zeroes a lapsed current streak while keeping best.
- [x] (Optional) Spoof system date: clear daily on “day D”, set clock to `D+1`, clear again → streak +1; set clock to `D+3`, clear → streak `1`. Revert clock afterward.

### Notes for the tester

- 2026-12-26: after the Easy practice clear, Home showed **已完成 4** and **目前連勝 1 天**. Streak was already `1` before that clear.
- 2026-12-26 later pass: completing that day’s Daily raised completed `4 → 5` and current streak `1 → 2`. A same-day Daily replay raised completed to `6` and left the streak at `2`.
- 2026-12-26 remaining pass: with last real Daily clear on Dec 26 and streak `2`, spoofing the clock to Dec 28 showed current streak `0` and best streak `2`. Clearing Daily on Dec 28 set streak to `1`; clearing Dec 29 raised it to `2`. Spoofing Jan 1 again showed current streak `0`; clearing Jan 1 Daily set current streak to `1` and kept best streak `2`. Clock was restored afterward.
- 2026-12-26 migration: 0.1.1 first run after `pm clear` stored completed `1`, current streak `1`, best streak `1`. Installing 0.2.4 over that data kept completed `1` and best streak `1`, and current streak showed `0`.

---

## PR #12 — Saved snapshot validation

Branch: `fix/validate-saved-snapshots`  
PR: https://github.com/cyan0127/PaiggySudoku/pull/12

Goal: corrupt / future-schema saves are rejected safely; normal unfinished games (including conflicts) still restore.

### Checklist

- [x] Start a practice/daily game, fill some cells + notes, force-stop the app, reopen → progress restores.
- [x] Create visible conflicts, leave and return → progress **still** restores (conflicts alone must not discard).
- [x] Unusable matching snapshot falls back to a fresh board without crash.
- [x] **Unit-tested:** current schema accepted; future schema version rejected; schema `< 1` rejected (`GameSnapshotValidatorTest`).

### Notes for the tester

- 2026-12-26: filled Easy cells survived `am force-stop` and reopen. Conflict restore kept the red cells and **存在衝突** after leave and return.
- 2026-12-26 later pass: one filled cell plus notes `3` and `6` survived force-stop and reopen.
- 2026-12-26 remaining pass: replacing the matching Easy snapshot with unusable contents did not crash the app. Opening Easy started a fresh board at `00:01` / mistakes `0`, and the previous conflict board did not return.

---

## PR #42 — Snapshot save/clear order

Branch: `fix/snapshot-save-clear-order`  
PR: https://github.com/cyan0127/PaiggySudoku/pull/42

Goal: a later save or clear wins, so finished, discarded, or switched games do not bring back leftover progress.

### Checklist

- [x] Finish a practice puzzle → snapshot clears; restart does not restore the solved board.
- [x] Turn on **離開時不保留進度**, leave an unfinished game → old progress does not return.
- [x] Leave Easy practice, open Daily, leave and reopen → Daily board restores, not the previous Easy grid.
- [x] Fill a cell, force-stop, reopen the same difficulty → unfinished progress restores.

### Notes for the tester

- 2026-12-26 device pass on `main` `2b1d307` (includes `ddf8514`). After the Easy clear, the on-device snapshot file was 0 bytes and the next Easy start was a fresh board. JVM coverage is `SnapshotWriteCoordinatorTest`.

---

## Sign-off

| PR | Result | Notes |
|----|--------|--------|
| #10 | Pass | Easy / Medium boards were up at about 2s; empty cells were 37 / 46 / 52. Expert is out of scope for 0.2.5, pending a development-plan decision. |
| #11 | Pass | Daily clear, same-day replay, practice-only, lapse, date spoof, and 0.1.1 → 0.2.4 migration all matched the calendar-day rules. |
| #12 | Pass | Notes restore, conflict restore, and corrupt-snapshot fallback all passed on device. |
| #42 | Pass | Complete clear, discard exit, Easy→Daily switch, and force-stop restore passed on `2b1d307`. |

When done, reply in chat or on the PR with which boxes you ticked and anything that failed.
