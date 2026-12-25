# Test yourself

[![Android CI](https://github.com/tanmoy022/Test-yourself/actions/workflows/android.yml/badge.svg)](.github/workflows/android.yml)

Offline, bilingual (**Bengali / English**) university admission preparation app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room (v1)**, **DataStore**, **Coil**, and bundled **ML Kit Text Recognition (`16.0.1`)**.

Designed for **University of Chittagong (CU)** and **GST Cluster** admission candidates — zero Firebase, zero anonymous auth, and zero API keys required.

## Core Features

- **Bilingual UI (বাংলা Default / EN)**: 1-tap top bar language toggle, localized option markers (`ক, খ, গ, ঘ` / `A, B, C, D`), and locally bundled Google Fonts (`Bricolage Grotesque`, `Plus Jakarta Sans`, `Hind Siliguri`, `JetBrains Mono` with tabular numerals).
- **7-Theme System (Dark Baby Pink Default)**: Dark Baby Pink, Obsidian Lavender, Black & Maroon, Dark Sky Blue, Light Lavender, Light Sky Blue, and Light Baby Pink — persisted in DataStore and included in JSON backups.
- **Dedicated Admission Hubs**:
  - **CU**: B Unit (Arts & Humanities), C Unit (Business Administration) — portal: `admission.cu.ac.bd`
  - **GST**: A Unit (Science), B Unit (Humanities), C Unit (Business Studies) — portal: `gstadmission.ac.bd`
  - Every question is transparently tagged `VERIFIED_PAST` or `PATTERN_MODEL`.
- **Smart Book Scanner & 6-Point Validator**:
  - Unlimited multi-image gallery (`PickMultipleVisualMedia`) + `FileProvider` camera capture (runtime `CAMERA` permission).
  - On-device preprocessing: EXIF rotation correction, downscaling to 1800px, white compositing, toggleable HSV colored pen-mark & highlighter suppression with exact `Ink -X.X%` telemetry, and luminance contrast stretch.
  - Honest bundled ML Kit Latin OCR + built-in **Paste / Type Q&A Text (BN & EN)** dialog with an all-format example loader.
  - 6-format parser (`Original 4-Opt`, `Q + Answer`, `Q — A`, `Table/Chart`, `Key: Value`, `Fact/Date`) with 13 strict bilingual distractor categories.
  - Pre-save 6-point `ValidationReport` blocking incomplete or flagged unapproved drafts.
- **Custom Mock Exams & Result Analysis**:
  - Full Bank vs Bookmarks source, subject & topic multi-select, difficulty filter, question/duration sliders, dynamic Preferred Total Marks scaling (`Auto, 20, 30, 50, 100`), manual mark steppers, and shuffle toggle.
  - Resumable `ExamDraft`, distraction-free runner, countdown auto-submit, Previous Exam Comparison delta card, and **Retake Wrong Questions**.
- **Offline JSON Backup**: Export & import questions, bookmarks, exam history, active theme, language, and negative marking preset via Android SAF (no broad storage permissions).

## Versioning

Version metadata is synchronized from a single source of truth:
- `VERSION` — plain semantic version (currently `1.0.0`)
- `version.properties` — `VERSION_MAJOR`, `VERSION_MINOR`, `VERSION_PATCH`, `VERSION_CODE`, `VERSION_NAME` (read directly by `app/build.gradle.kts`)
- `CHANGELOG.md` — release notes in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) format

## Local Build & Verification

Requires **JDK 21** (required for Gradle `9.3.1` / AGP `9.1.1`) and Android SDK (API 37). `app/google-services.json` is not required because the app is offline-first (`googleServices.missing.passthrough=true`).

```bash
chmod +x ./gradlew
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

## GitHub Actions CI/CD Workflows

The project uses two separate workflows (no Google Play Store publishing):

1. **`.github/workflows/android.yml` (`Android CI`)**
   - Triggers on `push` to `main`, `pull_request` to `main`, and manual `workflow_dispatch`.
   - **`debug-build` job**: Runs on `ubuntu-latest` with JDK 21 (Temurin), generates a temporary `debug.keystore` if absent (or decodes optional `DEBUG_KEYSTORE_BASE64`), runs `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`, strictly verifies `app/build/outputs/apk/debug/app-debug.apk` using `aapt`/`aapt2` and `apksigner`, uploads artifact **`Test-Yourself-Debug-APK`**, and removes any temporary keystore in `if: always()`.
   - **`release-build-if-configured` job**: Runs only when all 4 release signing secrets are set; otherwise skips cleanly with a clear job summary. Verifies the release APK is not signed with a Debug certificate and uploads artifact **`Test-Yourself-Release-APK`**.

2. **`.github/workflows/release.yml` (`Publish Signed Release APK`)**
   - Triggers **only** on explicit manual `workflow_dispatch` (inputs: `release_tag`, optional `release_title`, `prerelease`).
   - Requires all 4 signing secrets and **refuses to fall back to a Debug APK**.
   - Validates `VERSION`, `version.properties`, and `release_tag` (`v<VERSION>`), runs unit tests and Lint, builds `:app:assembleRelease`, verifies package `com.testyourself.admission` and a non-debug certificate, produces `TestYourself-v<versionName>.apk` (verified not to contain `"debug"`) + `.sha256`, extracts release notes from `CHANGELOG.md`, and publishes a GitHub Release.

### Required GitHub Secrets for Signed Release APKs

Add these in **GitHub Repository → Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Required | Description |
| :--- | :--- | :--- |
| `KEYSTORE_BASE64` | Yes (for Release) | Base64-encoded release `.jks` keystore (`base64 -w 0 my-upload-key.jks`) |
| `STORE_PASSWORD` | Yes (for Release) | Release keystore password |
| `KEY_PASSWORD` | Yes (for Release) | Key alias password |
| `KEY_ALIAS` | Yes (for Release) | Key alias — must be `upload` to match `app/build.gradle.kts` `signingConfigs.release` |
| `DEBUG_KEYSTORE_BASE64` | Optional | Base64-encoded persistent `debug.keystore` for consistent debug signatures across CI runs |

### Downloading the Debug APK

1. Open the repository on GitHub and click **Actions**.
2. Select **Android CI (Debug & Optional Release)** and open the latest successful run.
3. Under **Artifacts**, download **`Test-Yourself-Debug-APK`**.

### Publishing a Signed GitHub Release

1. Ensure all 4 required release secrets are configured in GitHub Actions Secrets.
2. Update `VERSION`, `version.properties` (increment `VERSION_CODE`), and add a matching section in `CHANGELOG.md`.
3. Commit and push to `main`.
4. Go to **Actions → Publish Signed Release APK → Run workflow**.
5. Enter `release_tag` matching `v<VERSION>` (for example, `v1.0.0`), optional title, and click **Run workflow**.
