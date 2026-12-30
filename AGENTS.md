# AGENTS.md

## Project Overview

- **App**: OShin (`com.suqi8.oshin`), a ColorOS Xposed/LSPosed module.
- **Stack**: Kotlin `2.2.20`, AGP `8.12.3`, KSP `2.2.20-2.0.3`, Jetpack Compose + Miuix `0.5.2`, Hilt `2.57.2`, YukiHookAPI `1.3.1`, DexKit `2.0.7`, MMKV `2.2.4`.
- **Android SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 35`, JDK 21.

## Build & CI

- **Local environment**: No Android SDK is installed on this host. Do not run `./gradlew` locally unless an SDK is configured.
- **CI compiler**: `.github/workflows/android.yml` (`Android CI`) runs `./gradlew assembleRelease` on push to `master` (ignoring `*.md`, `*.txt`, `.gitignore`) and uploads signed/release APKs (`arm64-v8a`, `armeabi-v7a`, `all`) as Actions artifact `OShin-Build-<sha>`.
- **Automated CI verification loop**: `GH_TOKEN` (or `GITHUB_TOKEN`) with `Actions: Read-only` is available in the shell environment. After pushing code changes, poll the latest run and fetch full logs on failure:
  - Latest run: `GET https://api.github.com/repos/krrr/OShin/actions/runs?per_page=1`
  - Job list: `GET https://api.github.com/repos/krrr/OShin/actions/runs/<run_id>/jobs`
  - Full job log: `curl -sL -H "Authorization: Bearer ${GH_TOKEN:-$GITHUB_TOKEN}" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/krrr/OShin/actions/jobs/<job_id>/logs"` (never print or log the token value).
- **Pre-push checks**: Double-check imports, nullability, and Miuix `0.5.2` component signatures before pushing. Watch out for YukiHookAPI extension imports (e.g. `com.highcapable.yukihookapi.hook.factory.prefs`) when cleaning imports.

## Architecture & Key Paths

All Kotlin/Java sources live under `app/src/main/java/com/suqi8/oshin/`:

- `models/` — Declarative UI data models (`PageDefinition`, `PageItem`, `ScreenItem`, `Condition`, `ModuleEntry`, `Title`). Restored from upstream `d729ffa` with `Slider.unit: String = ""` (non-nullable to match `FunSlider.kt`).
- `features/` — Declarative per-app feature definitions (`PageDefinition`) and `FeatureRegistry.kt` (`screenMap` & module list).
- `hook/` — `HookEntry.kt` (YukiHookAPI entry) and per-package hook implementations (`android`, `systemui`, `launcher`, `phone`, `settings`, `battery`, etc.) plus `utils/DexKitCacheManager.kt`.
- `ui/`
  - `home/MainHome.kt`, `module/Main_Module.kt`, `about/Main_About.kt` — Top-level tabs.
  - `activity/feature/featureScreen.kt` & `featureViewModel.kt` — Generic renderer/state manager for `PageDefinition`.
  - `activity/components/` — Shared Miuix-style components (`Card`, `FunSwitch`, `FunSlider`, `FunDropdown`, `FunArrow`, `SuperArrow`, `addline`, etc.).
  - `main/` — `MainScreen.kt`, `AppNavHost.kt`.
- `data/repository/FeatureRepository.kt` — Builds the searchable feature index from `FeatureRegistry`.

## Adding a Feature

1. Add the UI item in `features/<target>/` under its `PageDefinition` (register new pages in `FeatureRegistry.kt`).
2. Add strings to `app/src/main/res/values*/strings.xml`.
3. Implement the hook in `hook/<target>/` reading the same `SharedPreferences` category and key, and register in `HookEntry.kt` if new.

## Fork Conventions

- **UI style**: Use Miuix styles / components.
