---
name: ios-kmp-xcodegen-workflow
description: Guides Kotlin Multiplatform iOS development, XcodeGen (`project.yml`), `.xcframework` bundling, Kotlin/Native interop boundaries, and Codemagic CI (`mac_mini_m2`) for DigitalChopda iOS. Activate when editing iOS Swift files, KMP expect/actual implementations, `iosApp/project.yml`, or `codemagic.yaml`.
---

# iOS KMP & XcodeGen Workflow

DigitalChopda shares business logic, Ktor networking, Room KMP SQLite, and Compose Multiplatform UI from `:shared` (`android/shared/src/commonMain`) into iOS (`android/iosApp/`). Because development may happen on Linux where Xcode is unavailable, keep iOS compatibility green at every commit.

## 1. Strict `commonMain` KMP Rules (Never Break iOS Compilation)
- **Zero JVM/Android imports in `commonMain`:** Never import `java.*`, `javax.*`, `android.*`, or `androidx.core.*` inside `android/shared/src/commonMain/`. Use Kotlin/kotlinx equivalents (`kotlinx.datetime` / platform `expect`/`actual` in `iosMain` + `androidMain`).
- **Maintain `actual` parity:** Every `expect` declaration added to `commonMain` must have an `actual` implementation in **both** `androidMain` and `iosMain`.
- **Half-up rounding & Currency:** Keep `kotlin.math` / `platformFormatDecimal` helpers in `commonMain` matching `DomainUseCases.kt` without `java.text.DecimalFormat`.

## 2. XcodeGen Source-of-Truth (`android/iosApp/project.yml`)
- Bundle Identifier: `com.digitalchopda.app` | Deployment Target: `iOS 15.0` | Swift: `5.0`
- Targets: `DigitalChopda` (`iosApp/`) and `DigitalChopdaTests` (`DigitalChopdaTests/`)
- Framework dependency: `../shared/build/XCFrameworks/debug/DigitalChopdaShared.xcframework` (`embed: false` in `project.yml`, Release uses `XCFrameworks/release`).
- **Rule:** Update `android/iosApp/project.yml` when adding Swift source folders, capabilities, Info.plist keys, or test targets, then run `xcodegen generate` inside `android/iosApp/` on macOS. Pair with the `firebase:xcode-project-setup` skill if safely adding Swift Package Manager dependencies.

## 3. Codemagic CI & Simulator Verification (`codemagic.yaml`)
Two workflows run on `mac_mini_m2`:
1. **`ios-simulator-e2e`** (triggered on `main` pushes/PRs):
   ```bash
   brew install xcodegen
   cd android
   ./gradlew :shared:iosSimulatorArm64Test --no-daemon
   ./gradlew :shared:assembleDigitalChopdaSharedDebugXCFramework --no-daemon
   cd iosApp && xcodegen generate
   xcodebuild test -project DigitalChopda.xcodeproj -scheme DigitalChopda -configuration Debug -destination "platform=iOS Simulator,id=$SIM_UDID" -derivedDataPath build/DerivedData CODE_SIGNING_ALLOWED=NO
   ```
2. **`ios-testflight-release`**:
   - Runs `:shared:testDebugUnitTest :shared:iosSimulatorArm64Test`
   - Assembles `ReleaseXCFramework` -> copies to `XCFrameworks/debug/` so XcodeGen builds release IPA (`xcode-project build-ipa`).
3. **E2E UI Flows on iOS Simulator:** `./run_e2e_tests.sh --ios [--build]` targets the booted Simulator UDID cleanly via Maestro.
