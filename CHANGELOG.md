# Changelog

All notable changes to **Test yourself** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-25

### Added
- Bilingual Bengali (`bn`, default) and English (`en`) UI with 1-tap toggle and local bundled Google Fonts (`Bricolage Grotesque`, `Plus Jakarta Sans`, `Hind Siliguri`, `JetBrains Mono`).
- 7-theme `AppPalette` system defaulting to **Dark Baby Pink**, persisted via DataStore and JSON backups, with live preview cards in the Appearance & Settings modal bottom sheet.
- Offline **Room (v1)** database for Questions, Bookmarks, Exam Results, and resumable `ExamDraft`.
- Dedicated **CU (B & C Units)** and **GST (A, B & C Units)** admission hubs with official portal links, rules, mock presets, and honest `VERIFIED_PAST` / `PATTERN_MODEL` labeling.
- **Smart Book Scanner** with multi-image Photo Picker, `FileProvider` camera capture, EXIF rotation correction, HSV pen-mark & highlighter suppression with telemetry, contrast stretching, bundled ML Kit Latin OCR, and bilingual Paste/Type Q&A dialog.
- **SmartMcqEngine** supporting 6 formats, 13 strict bilingual distractor categories, time-sensitive fact detection, pen-mark warning propagation, and 6-point pre-save `ValidationReport`.
- Custom Mock Exam Setup with Preferred Total Marks dynamic scaling, distraction-free Live Exam runner with countdown auto-submit, and Result Detail screen with Previous Exam Comparison and Retake Wrong Questions.
- SAF-based JSON Backup Export/Import preserving theme, language, marking scheme, questions, and history with user-visible status feedback.
- Separate GitHub Actions workflows: `.github/workflows/android.yml` (Debug APK CI with strict `aapt`/`aapt2`/`apksigner` verification and optional signed Release artifact when secrets exist) and `.github/workflows/release.yml` (explicit manual `workflow_dispatch` signed-only GitHub Release publishing producing `TestYourself-v<versionName>.apk` plus SHA-256 checksum, never falling back to a Debug APK).

### Fixed
- Prevented full-text answer keys starting with `A`/`B`/`C`/`D` (e.g. `Carbon`, `Berlin`) from falsely matching single-letter option markers in `SmartMcqEngine`.
- Fixed `ph` subject-inference substring bug (now uses word boundary `\bph\b`).
- Fixed table parser row consumption rollback when encountering single header-only lines.
- Cleared `needsManual` and resolved flag reasons before re-running 6-point validation when users pick an answer key or edit a draft.
- Replaced implicit device-locale `String.format` calls with explicit `Locale.US` and `LocalLocale.current.platformLocale` for consistent formatting across locales.
- Replaced deprecated `Icons.Rounded.TrendingUp` / `TrendingDown` with `AutoMirrored` variants and guarded numeric backup/scoring helpers against `NaN`/`Infinity`.
- Removed unused template `Color.kt`.
