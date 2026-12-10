# Device QA checklist

Manual / on-device checks for open fix PRs. Tick items after you verify them, then tell the agent (or leave a PR comment).

**Conventions**
- Phone + USB debugging; install the PR branch under test with `./gradlew :app:installDebug`.
- Test mode: Settings → tap version **5×** → Debug → enable **Test mode** → Home shows **Quick test**. Turn off when done.
- **Do not wait a real calendar day** for streak gaps. Day-boundary rules are covered by unit tests on #11; optional system-date spoof is noted below only if you want extra confidence.

---

## PR #10 — Unique puzzle generation

Branch: `fix/unique-puzzle-generation`  
PR: https://github.com/cyan0127/PaiggySudoku/pull/10

Goal: every generated puzzle keeps exactly one solution; generation stays usable on device.

### Checklist

- [ ] **Easy** practice starts without a long freeze (target: under ~2s on OnePlus-class hardware).
- [ ] **Medium** practice starts without a long freeze (same target).
- [ ] **Hard** practice starts; slight delay OK, but not multi-second hang / ANR.
- [ ] (Optional) **Expert** only if exposed later — engine has a branch; UI currently does not offer it.
- [ ] After start, empty-cell count feels ordered: Easy denser clues than Medium; Medium denser than Hard (rough check by eye, or count `0`s in Debug → export board/JSON).
- [ ] Play a short stretch: no “full valid-looking board that never completes against the stored solution” weirdness (pairs with #9 `isSolved`).

### Notes for the tester

- JVM smoke timing on the #10 branch (5 seeds each): Easy ~6 ms / 38 empties, Medium ~1 ms / 46, Hard ~11 ms / 52 — all unique. Compare with what you feel on device.
- If Hard exceeds ~3s cold start on phone, record the device model and approximate time in the PR.

---

## PR #11 — Daily streak by date

Branch: `fix/daily-streak-by-date`  
PR: https://github.com/cyan0127/PaiggySudoku/pull/11

Goal: streak = consecutive **calendar days** with a **daily** clear; practice does not advance it.

### Checklist

- [ ] Complete **Daily** once → Statistics **current streak** becomes `1` (or +1 if you already cleared yesterday under this build).
- [ ] Complete **Daily** again the **same calendar day** (if the app allows a second clear) → streak does **not** increase again.
- [ ] Complete only **Practice** → streak unchanged; puzzle count / time may still update.
- [ ] Upgrade / first run without `lastStreakEpochDay`: current streak may show `0`, **best streak** still present if it existed — acceptable migration.
- [ ] Open Statistics after midnight (or after a long pause): lapsed streak shows `0` without wiping best streak.

### Cross-day / gap (no waiting)

These are **not** blocked on real time passing:

- [x] **Unit-tested on the #11 branch:** same-day no double-count; yesterday → +1; gap > 1 day → reset to `1`; `normalizeStreak` zeroes a lapsed current streak while keeping best.
- [ ] (Optional) Spoof system date: clear daily on “day D”, set clock to `D+1`, clear again → streak +1; set clock to `D+3`, clear → streak `1`. Revert clock afterward.

---

## PR #12 — Saved snapshot validation

Branch: `fix/validate-saved-snapshots`  
PR: https://github.com/cyan0127/PaiggySudoku/pull/12

Goal: corrupt / future-schema saves are rejected safely; normal unfinished games (including conflicts) still restore.

### Checklist

- [ ] Start a practice/daily game, fill some cells + notes, force-stop the app, reopen → progress restores.
- [ ] Create visible conflicts, leave and return → progress **still** restores (conflicts alone must not discard).
- [ ] Unusable matching snapshot falls back to a fresh board without crash.
- [x] **Unit-tested:** current schema accepted; future schema version rejected; schema `< 1` rejected (`GameSnapshotValidatorTest`).

---

## Sign-off

| PR | Your result | Notes |
|----|-------------|--------|
| #10 |  |  |
| #11 |  |  |
| #12 |  |  |

When done, reply in chat or on the PR with which boxes you ticked and anything that failed.
