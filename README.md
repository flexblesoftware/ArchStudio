# ArchStudio

[![Android CI](https://github.com/flexblesoftware/ArchStudio/actions/workflows/build.yml/badge.svg)](https://github.com/flexblesoftware/ArchStudio/actions/workflows/build.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-10B981.svg)](LICENSE)

**ArchStudio** (`com.archstudio.free`) is a **100% offline, zero-backend Full-Stack App Blueprint & Architecture Studio** for Android developers and software engineers. Instead of scattered plain-text notes, ArchStudio gives every app idea a structured engineering workspace.

## Phase 1 Features (Implemented)

- **Project Blueprint Dashboard** — Live status metrics (`Idea`, `Planning`, `Building`, `Shipped`), instant search, status filters, pinned blueprints, and priority indicators.
- **Pro Starter Templates** — 1-tap scaffolding for *Android Compose App*, *Full-Stack SaaS Web App*, *REST API Microservice*, and *Offline-First AI App*.
- **Project Overview Studio** — Problem statement, target audience, platform tags (`Android`, `Web`, `Full-Stack`, `Backend API`, `Desktop`, `CLI`), status lifecycle, and priority controls.
- **Tech Stack Matrix** — Categorized stack builder (`Frontend`, `Backend`, `Database`, `Auth`, `DevOps & CI`, `APIs & SDKs`) with quick-add presets and custom entries.
- **Developer Markdown Notes** — Split Write/Preview Markdown studio with quick formatting toolbar (`H1`, `H2`, `Bold`, `Bullet`, `Task`, `Code Block`) and live formatted rendering.
- **Light & AMOLED Dark Theme** — Material 3 developer color system with persistent theme preferences via DataStore.
- **100% Offline Local Storage** — Powered by Room Database with reactive Kotlin Coroutines & Flow.

## Roadmap

- **Phase 1 (Current):** Foundation, Theme, Navigation, Dashboard, Starter Templates, Overview, Tech Stack Matrix, Markdown Dev Notes, Room DB, GitHub Actions CI.
- **Phase 2:** Visual Database Schema Designer + Auto Code Generator (`SQL`, `Prisma`, `Room @Entity`, `TypeScript`) & API Contract Designer (`cURL` / `OpenAPI`).
- **Phase 3:** Interactive 2D System Architecture Node Canvas & Kanban MVP Roadmap Board.
- **Phase 4:** 1-Tap Master Export (`PRD.md`, AI Coding Master Prompt, PDF Blueprint, JSON Backup/Restore), FTS5 Global Search, and GitHub Release In-App Updater.

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose (BOM 2024.12.01) + Material 3 |
| Architecture | MVVM + Clean Layers (`ui`, `domain`, `data`, `di`) |
| DI | Dagger Hilt 2.52 (KSP) |
| Persistence | Room 2.6.1 + DataStore Preferences 1.1.1 |
| Navigation | Navigation Compose 2.8.5 |
| Serialization | Kotlinx Serialization JSON 1.7.3 |
| Build & CI | Gradle 8.11.1 (Kotlin DSL + Version Catalog) + GitHub Actions |

## Building via GitHub Actions (No Local Gradle Needed)

Every push to `main` automatically compiles and uploads the APK artifact under the **Actions** tab.

### Optional Release Signing (GitHub Secrets)
Add these repository secrets to automatically build a signed Release APK:
- `KEYSTORE_BASE64` — Base64-encoded `.jks` keystore file
- `KEYSTORE_PASSWORD` — Keystore password
- `KEY_ALIAS` — Key alias
- `KEY_PASSWORD` — Key password

Without secrets, the workflow builds and uploads `ArchStudio-debug.apk`.

## License

Released under the [MIT License](LICENSE).
