# Contributing

Thanks for your interest in PaiggySudoku.

## Workflow

We use **GitHub Flow**. See [docs/GITHUB_FLOW.md](docs/GITHUB_FLOW.md) for branch names, PR habits, tagging, and releases.

On-device verification checklists for open fix work live in [docs/DEVICE_QA.md](docs/DEVICE_QA.md).

Short version:

1. Branch from `main` (`feat/…`, `fix/…`, `docs/…`, `chore/…`)
2. Open a PR into `main`
3. Keep CI green: GitHub Actions runs `:app:testDebugUnitTest` and compiles `:app:assembleDebugAndroidTest` on pull requests and `main`
4. Run the Compose UI tests with `./gradlew :app:connectedDebugAndroidTest` on an emulator or dedicated test device; they clear in-progress snapshots
5. Releases are git tags (`v0.1.1`, …) plus a GitHub Release with the build artifact

## License reminder

- Code contributions are under the [MIT License](LICENSE)
- Logo and memorial assets are **not** MIT — see [ASSETS.md](ASSETS.md). Do not replace or redistribute those assets in PRs without discussion
