# ADHD self-check

A calm Android app for noticing ADHD-like traits and finding strategies that fit. Personal-use beta, English only.

**This is a self-check, not a diagnosis.** Only a doctor or psychologist can diagnose ADHD.

- Optional 2-minute quick check (based on the WHO adult screener, ASRS part A)
- 10-minute self-check of 32 traits in 4 areas, with a level for each area
- Optional lifestyle check
- 34 practical strategies matched to the traits that affect you most
- History with a chart per area, and an optional monthly retake reminder
- Fully offline: no internet permission, no account, no analytics. Results stay on the phone.

If you're struggling: 116 123 (Hungarian emotional support line, free, 24/7). Emergency: 112.

## Install on your phone

1. Open the [Releases](../../releases) page on your phone and download the latest `adhd-self-check-beta.apk`.
2. Open the file. Android will ask you to allow installs from your browser or file manager; allow it for this install.

## Build it yourself (Windows)

From this folder, in PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File .\setup-and-build.ps1
```

The script downloads JDK 17, the Android SDK 35 tools and Gradle 8.11 into `%USERPROFILE%\dev-tools` (no admin rights), shows the Android SDK licence prompts, runs the unit tests and writes `adhd-self-check-beta.apk` to this folder.

## Where things are

- `design-spec.md`: questions, scoring rules, strategies and safety rules (source of truth)
- `design-system.md`: colours, type, spacing and components
- `app/src/main/java/app/selfcheck/adhd/data/Content.kt`: all wording in one file
- `app/src/main/java/app/selfcheck/adhd/domain/Scoring.kt`: scoring rules
- `app/src/test/.../ScoringTest.kt`: unit tests for the scoring rules

Strategies adapted from Alice Gendron, *The Mini ADHD Coach* (2023) and Jaclyn Paul, *Order from Chaos* (2018).
