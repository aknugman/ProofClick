# ProofClick MVP (KMP Cross-Platform)

ProofClick is a Kotlin Multiplatform MVP to reduce home-safety anxiety with a rapid 10-second proof flow.

## Stack

- Kotlin Multiplatform 2.1+
- Compose Multiplatform + Material 3
- Clean-ish architecture with shared domain/data/presentation store (MVI-style intents + state)
- SQLDelight local database
- Shared expect/actual wrappers for SSID, camera initialization, and biometric lock
- Android edge-to-edge + predictive back callback + permission rationale gate

## Project Structure

- `composeApp`: shared KMP module (UI + business logic + SQLDelight + platform expect/actual)
- `androidApp`: Android host app and platform integrations
- `iosApp`: iOS host placeholder and integration notes

## MVP Features Implemented (First Iteration)

- Initial setup flow (save Home SSID + geofence pin coordinates in local DB)
- Default safety checklist (Stove, Iron, Door, Windows)
- 10-second flow with sequential capture scaffolding and manual confirmation mode
- Proof dashboard with latest SAFE session + photo metadata overlay text
- Photo cards with thumbnail preview and metadata overlay (Android and iOS load local file thumbnails)
- Auto-purge hooks:
  - On Wi-Fi reconnect (Android receiver)
  - Every 24 hours (Android WorkManager periodic worker)
- High-priority leave reminder notification on Wi-Fi loss (Android receiver)
- Lock app with biometric gate (BiometricPrompt on Android)
- Permission rationale dialog before requesting location + nearby Wi-Fi permissions (Android)

## Notes on Native Media + Triggers

This first iteration includes production-ready architecture and interfaces, plus Android runtime hooks. Camera and iOS background/trigger integrations are scaffolded and simplified as placeholders:

- Android camera actual currently writes placeholder files in cache (`cache/proofclick`) to validate end-to-end session and purge logic.
- iOS actuals are lightweight stubs for SSID/camera/biometric behavior.

## Build

Use standard Gradle commands from the project root:

- Android debug build: `./gradlew :androidApp:assembleDebug`
- Shared compile check: `./gradlew :composeApp:compileKotlinAndroid`

If your environment lacks a local Gradle installation, generate a wrapper first.
