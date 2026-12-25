# Test yourself

Offline, bilingual (**Bengali / English**) university admission preparation app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, **Coil**, and bundled **ML Kit Text Recognition**.

Designed specifically for **University of Chittagong (CU)** and **GST Cluster** admission candidates — zero Firebase, zero anonymous auth, zero API keys required.

## Highlights

- **Bilingual UI (বাংলা Default / EN)**: 1-tap top bar toggle, localized option markers (`ক, খ, গ, ঘ` / `A, B, C, D`), bundled local fonts (`Bricolage Grotesque`, `Plus Jakarta Sans`, `Hind Siliguri`, `JetBrains Mono` with tabular numerals).
- **7-Theme System (Dark Baby Pink Default)**: Dark Baby Pink, Obsidian Lavender, Black & Maroon, Dark Sky Blue, Light Lavender, Light Sky Blue, and Light Baby Pink — persisted in DataStore and included in JSON backups.
- **Dedicated Admission Hubs**:
  - **CU**: B Unit (Arts & Humanities), C Unit (Business Administration) — portal `admission.cu.ac.bd`
  - **GST**: A Unit (Science), B Unit (Humanities), C Unit (Business Studies) — portal `gstadmission.ac.bd`
  - Every question is transparently tagged `VERIFIED_PAST` or `PATTERN_MODEL`.
- **Smart Book Scanner & 6-Point Validator**:
  - Unlimited multi-image gallery (`PickMultipleVisualMedia`) + `FileProvider` camera capture.
  - On-device preprocessing: EXIF rotation, downscaling to 1800px, white background compositing, toggleable HSV colored pen-mark & highlighter suppression with exact `Ink -X.X%` telemetry, luminance contrast stretch.
  - Honest bundled ML Kit Latin OCR + built-in **Paste / Type Q&A Text (BN & EN)** dialog with all-format example loader.
  - 6-format parser (`Original 4-Opt`, `Q + Answer`, `Q — A`, `Table/Chart`, `Key: Value`, `Fact/Date`) with 13 strict bilingual distractor categories.
  - Pre-save 6-point `ValidationReport` blocking incomplete/flagged unapproved drafts.
- **Custom Mock Exams & Result Analytics**:
  - Source switch (Full Bank / Bookmarks), subject & topic filters, difficulty, question/duration sliders, dynamic Preferred Total Marks scaling (`Auto, 20, 30, 50, 100`), manual mark steppers, shuffle.
  - Persistent `ExamDraft` resume banner, distraction-free runner, auto-submit on timeout, Previous Exam Comparison delta card, and **Retake Wrong Questions**.
- **Offline JSON Backup**: Export & import questions, bookmarks, exam history, active theme, language, and negative marking preset via Android SAF.

## Build & Test

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

## Signing & GitHub Release Workflow

Push a `v*` tag (e.g. `v1.0.0`) or trigger `.github/workflows/release-apk.yml` manually. When `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` secrets are configured, it builds a production signed release APK; otherwise it falls back cleanly and outputs `TestYourself-v<versionName>.apk` with a `.sha256` checksum.
