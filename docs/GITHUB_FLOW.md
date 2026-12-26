# GitHub Flow

This repo uses **GitHub Flow**: one long-lived branch (`main`), short-lived topic branches, pull requests, and version tags for releases.

## Branches

| Branch | Role |
|--------|------|
| `main` | Always buildable / installable. Default branch. |
| `feat/…` | New feature or UX work |
| `fix/…` | Bug fix |
| `docs/…` | Docs-only changes |
| `chore/…` | Build, tooling, repo hygiene |

Do **not** keep a permanent `develop` or Git-Flow-style `release/*` line unless we later need parallel store version lines.

## Day-to-day

1. Start from an up-to-date `main`:
   ```bash
   git checkout main
   git pull origin main
   ```
2. Create a short-lived branch:
   ```bash
   git checkout -b feat/short-description
   ```
3. Commit in small, focused chunks.
4. Open a PR into `main` (self-review is fine for solo work — the PR is the record).
5. Keep CI green: GitHub Actions runs `:app:testDebugUnitTest` and compiles `:app:assembleDebugAndroidTest` on pull requests and `main`.
6. Merge when green / reviewed, then delete the topic branch.

Keep branches short-lived. Prefer several small PRs over one long-running branch.

## Releases

1. Bump `versionName` / `versionCode` in `app/build.gradle.kts` when shipping a user-facing build.
2. Merge the release-ready work to `main`.
3. Tag from `main`:
   ```bash
   git tag -a v0.1.2 -m "v0.1.2"
   git push origin v0.1.2
   ```
4. Publish a GitHub Release for that tag and attach the APK (or AAB) used for testing/distribution.

Tag format: `vMAJOR.MINOR.PATCH` (example: `v0.1.1`).

## Hotfixes

Use a `fix/…` branch off `main`, PR back to `main`, then tag a patch release if the build is distributed.

## What we are not doing (for now)

- Git Flow (`develop` / `release` / long-lived `hotfix`)
- Strict trunk-based development with mandatory feature flags and continuous deploy

Revisit if multiple maintainers or parallel production version lines appear.
