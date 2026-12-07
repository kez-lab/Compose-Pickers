# Contributing to Compose-Pickers

Thank you for your interest in contributing to **Compose-Pickers**! Whether you are reporting a bug, proposing an API improvement, improving documentation, or opening a pull request, your contributions are welcome.

By participating in this project, you agree to abide by our [Code of Conduct](CODE_OF_CONDUCT.md).

## Ways to Contribute

- **Report a bug** using the [Bug Report](https://github.com/kez-lab/Compose-Pickers/issues/new?template=bug_report.yml) template.
- **Propose a feature or API change** using the [Feature Request](https://github.com/kez-lab/Compose-Pickers/issues/new?template=feature_request.yml) template. For larger changes or breaking API ideas, open an issue first so we can align on design before implementation.
- **Improve documentation or samples** in `README.md`, `README_KO.md`, `docs/`, or `:sample`.
- **Submit a pull request** for open issues or improvements.

## Repository Structure

| Module / Path | Purpose |
| :--- | :--- |
| `:pickers` | Published Compose Multiplatform library (`commonMain`, `commonTest`, `androidUnitTest`). |
| `:sample` | Multiplatform sample app (Android, Desktop, iOS, Wasm) demonstrating all pickers and styles. |
| `:screenshot-tests` | Compose preview visual regression tests (Android host module, validated on macOS CI). |
| `:benchmark` / `:benchmark-app` | Android Macrobenchmark suite. |
| `pickers/api/` | Committed Kotlin public API/ABI reference dumps (`android`, `desktop`, `klib`). |
| `docs/` | API stability policy, migration guides, integration recipes, and testing notes. |

## Development Setup

- **JDK 17** (Temurin recommended)
- **Android SDK** (for Android compilation, Robolectric tests, and screenshot tests)
- **Xcode 26+** (optional — only needed to link/run iOS simulator tests locally; klib compilation and ABI checks work on older Xcode)

Clone the repository and verify your setup:

```bash
git clone https://github.com/kez-lab/Compose-Pickers.git
cd Compose-Pickers
./gradlew :pickers:desktopTest :pickers:testDebugUnitTest --no-daemon
```

To run the sample app locally:

```bash
# Desktop
./gradlew :sample:desktopRun

# Android
./gradlew :sample:installDebug
```

## Coding & API Guidelines

Please follow these library conventions when modifying `:pickers`:

1. **Kotlin Explicit API Mode**: `:pickers` compiles with explicit API mode enabled. Every public declaration must explicitly specify `public` and its return type.
2. **Binary-Compatible Public Types**: Do not introduce public `data class`es for configuration or model types. Use `@Immutable` regular classes with explicit `equals`, `hashCode`, `toString`, and `copy(...)` methods so future optional properties do not break binary compatibility. See [docs/product/api-stability-policy.md](docs/product/api-stability-policy.md).
3. **Shared `commonMain` First**: All library implementation lives in `pickers/src/commonMain/kotlin/`. Keep `@Preview` composables `private` so tooling previews never leak into the public ABI.
4. **Grouped Options**: Prefer extending existing option objects (`PickerStyle`, `PickerSemantics`, `*Items`, `*Format`, `*Layout`) rather than expanding composable parameter lists. Keep `enabled` as a top-level parameter.
5. **KDoc & Documentation**: Add KDoc (`@param`) for all public APIs. When public behavior, validation rules, or APIs change, update `README.md`, `README_KO.md`, and `CHANGELOG.md` in the same PR.
6. **Code Style**: Follow official Kotlin code style (`kotlin.code.style=official`).

## Verification Before Opening a PR

Run the same checks that CI enforces on every pull request:

```bash
# 1. Diff hygiene (trailing whitespace / conflict markers)
git diff --check origin/main...HEAD

# 2. Library unit tests (Desktop JVM + Android Robolectric)
./gradlew :pickers:desktopTest :pickers:testDebugUnitTest --no-daemon

# 3. Sample compilation
./gradlew :sample:compileDebugKotlinAndroid :sample:compileKotlinDesktop --no-daemon

# 4. Public Kotlin ABI check
./gradlew :pickers:checkKotlinAbi --no-daemon
```

### Updating Public API/ABI Dumps

If your PR intentionally adds or changes public APIs in `:pickers`:

```bash
./gradlew :pickers:updateKotlinAbi --no-daemon
./gradlew :pickers:checkKotlinAbi --no-daemon
```

Commit the updated files under `pickers/api/` and summarize the API change in your PR description.

### Visual / Screenshot Tests

If your PR changes how any picker renders:

```bash
# Validate existing screenshot references
./gradlew :screenshot-tests:validateDebugScreenshotTest --no-daemon

# Re-record references after an intentional visual change
./gradlew :screenshot-tests:updateDebugScreenshotTest --no-daemon
```

> **Note:** Compose screenshot references are recorded and validated on macOS (`screenshot-test.yml`). If you develop on Linux or Windows, pixel anti-aliasing may differ locally; CI on macOS is the source of truth. See [docs/testing/compose-screenshot-tests.md](docs/testing/compose-screenshot-tests.md).

## Pull Request Workflow

1. Branch from `main` using a descriptive prefix (`feature/*`, `fix/*`, or `docs/*`).
2. Keep pull requests focused on a single logical change.
3. Fill out the [Pull Request template](.github/PULL_REQUEST_TEMPLATE.md), including before/after screenshots for UI changes.
4. Ensure both required CI workflows pass:
   - `PR verification` (diff hygiene, Desktop/Robolectric tests, sample compilation, Kotlin ABI check)
   - `CI - Compose Screenshot` (when `pickers/`, `screenshot-tests/`, or Gradle files change)

## Security

Do not report security vulnerabilities in public GitHub issues. See [SECURITY.md](SECURITY.md) for private reporting instructions.
