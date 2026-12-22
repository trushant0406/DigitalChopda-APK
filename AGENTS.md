# DigitalChopda Mobile (KMP Android & iOS) — Agent Reference

> Token-efficient source-of-truth for Kotlin Multiplatform (`:shared`), Android (`:app`), iOS (`iosApp` + `codemagic.yaml`), and Room KMP.

## 1. Exact Workspace Paths
- **Repo Root:** `/home/savan/Desktop/DigitalChopdaAndroid`
- **Gradle Root:** `/home/savan/Desktop/DigitalChopdaAndroid/android`
- **Shared KMP Module (`commonMain` — Android + iOS):** `android/shared/src/commonMain/kotlin/com/digitalchopda/shared/`
  - Network (Ktor `3.0.1`): `network/ChopdaHttpClient.kt`, `network/ChopdaApiService.kt`, `network/ApiModels.kt`
  - Room KMP v29 (24 entities, 20 DAOs): `data/local/database/ChopdaDatabase.kt`, `data/local/entity/Entities.kt`, `data/local/dao/AppDaos.kt`
  - Repositories & UseCases: `data/repository/AppRepositories.kt`, `domain/usecase/DomainUseCases.kt`, `domain/model/DomainModels.kt`
  - Compose Multiplatform UI: `presentation/`, `core/designsystem/`
- **Android Shell (`android/app/src/main/java/com/digitalchopda/app/`):**
  - Thin drivers only: `MainActivity.kt`, `AndroidAppContainer.kt`, `core/document/InvoicePdfGenerator.kt`, `core/printer/ThermalPrinterManager.kt`, `data/work/InvoiceSyncWorker.kt`
- **iOS Target (`android/iosApp/`):**
  - XcodeGen spec: `android/iosApp/project.yml` -> generates `DigitalChopda.xcodeproj` (Bundle ID `com.digitalchopda.app`, min iOS `15.0`, links `DigitalChopdaShared.xcframework`)
  - Swift shell: `android/iosApp/iosApp/`, Tests: `android/iosApp/DigitalChopdaTests/`
  - Cloud CI (Mac mini M2): `codemagic.yaml` (`ios-simulator-e2e`, `ios-testflight-release`)

## 2. Build, Test & Verification Commands
```bash
cd /home/savan/Desktop/DigitalChopdaAndroid/android
./gradlew :shared:testDebugUnitTest :app:testPlayStoreDebugUnitTest :app:testDirectApkDebugUnitTest
./gradlew assemblePlayStoreDebug       # Play Store debug APK
./gradlew assembleDirectApkDebug       # Direct APK debug flavor
bash ./scripts/check_play_policy.sh    # Mandatory Play compliance gate (0 violations)
adb reverse tcp:4000 tcp:4000          # Forward USB device traffic to local backend
```
*(iOS XCFramework & simulator builds run on macOS / Codemagic `mac_mini_m2`: `./gradlew :shared:iosSimulatorArm64Test :shared:assembleDigitalChopdaSharedDebugXCFramework` then `xcodegen generate` in `android/iosApp/`.)*

## 3. Custom Skills & AI Toolchain Routing
Activate the matching skill before modifying specialized modules:
- **iOS / KMP / XcodeGen / Codemagic:** `.agents/skills/ios-kmp-xcodegen-workflow/SKILL.md` (+ `firebase:xcode-project-setup` if editing iOS packages)
- **API / Sync / Discount / Room Migrations:** `.agents/skills/kmp-api-sync-contract/SKILL.md` + `android-offline-sync-engine`
- **Unit Tests / Flavors / Compose Previews:** `.agents/skills/kmp-testing-and-release/SKILL.md` + `android-compose-performance` + `android-cli:compose-preview`
- **Hardware & PDF Drivers:** `android-pdf-engine`, `android-thermal-escpos-printer`, `android-camerax-barcode-scanner`
- **Library Lookup (Ktor 3, Room KMP, Compose 1.7.3):** `context7` (`context7-mcp`)
- **Pre-Commit Review:** `coderabbit:code-review` (`code-reviewer` subagent)
- **Mandatory Cross-Platform E2E Parity Check (Web Dashboard ↔ APK):** After ANY change affecting data, KPIs, totals, counts, filters, charts, or API contracts, ALWAYS cross-check **E2E on both Web Dashboard and APK** against the live backend/DB (same `business_id`, same filters) to confirm exact parity of every value, field mapping, filter parameter, and count before reporting done. Never rely on offline/cached fallback screenshots as proof of parity.
