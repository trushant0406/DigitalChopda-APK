---
name: kmp-testing-and-release
description: Standardizes KMP shared unit testing, PlayStore vs DirectApk flavor builds, Android Compose Previews, and release verification. Activate before finalizing any mobile task, running pre-commit gates, or diagnosing Gradle/flavor build issues.
---

# KMP Testing, Compose Preview & Release Verification

## 1. Mandatory Pre-Commit Gradle Verification
Run from `/home/savan/Desktop/DigitalChopdaAndroid/android`:
```bash
./gradlew :shared:testDebugUnitTest :app:testPlayStoreDebugUnitTest :app:testDirectApkDebugUnitTest
bash ./scripts/check_play_policy.sh
```
Check release APKs when preparing builds:
```bash
./gradlew assemblePlayStoreDebug
./gradlew assembleDirectApkDebug
./gradlew assemblePlayStoreRelease   # Enforces cleartextTrafficPermitted="false"
```

## 2. Visual Compose Previews (`android-cli:compose-preview`)
When tweaking Jetpack Compose `@Preview` composables in `:shared` or `:app`, use the `android-cli:compose-preview` workflow (`android preview render`) to inspect rendered screens directly inside the IDE side pane between edits instead of full APK reinstalls.

## 3. Flavor Hygiene (`playStore` vs `directApk`)
- Never reference Play Billing APIs in `commonMain` or `directApk` source sets without proper flavor abstraction (`BillingCoordinator`).
- Never hardcode LAN IPs in Gradle/Kotlin; `DEV_BASE_URL` comes from uncommitted `local.properties` (fallback `http://10.0.2.2:4000/api/`).
- After edits affecting `ChopdaDatabase`, `Entities`, `AppDaos`, or `AppRepositories`, sync `APP_CONTEXT.md` (and `GEMINI.md` / `AGENTS.md` counts if entity/DAO counts change).
