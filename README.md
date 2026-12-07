# 📱 DIGITALCHOPDA ANDROID — SOVEREIGN NATIVE BILLING & KHATA PLATFORM

> **Enterprise GST Invoicing, Cashbook (Rokad), Party Ledger, Products & Offline-First POS**  
> *Target SDK: 36 (Android 16) | Kotlin: 2.1.10 | Compose Multiplatform: 1.7.3 | Ktor: 3.0.1 | Room KMP v29 (24 entities, 20 DAOs)*

---

## 1. ⚙️ App Architecture & Stack

DigitalChopda Mobile is a **Kotlin Multiplatform (KMP)** application (`:shared` + thin `:app` Android shell + `iosApp` SwiftUI host) built with Compose Multiplatform and Room KMP SQLite for offline-first GST billing and khata.

* **Package**: `com.digitalchopda.app` (Play Store flavor `playStore`, direct APK flavor `directApk`)
* **Entry Activity**: `com.digitalchopda.app.MainActivity` (renders `DigitalChopdaRootApp` from `:shared`)
* **Application Class**: `com.digitalchopda.app.DigitalChopdaApplication` (exposes `sharedContainer: ChopdaAppContainer` + Android hardware drivers)
* **Local Database**: Room KMP SQLite v29 (`shared/.../ChopdaDatabase.kt`, 24 entities, 20 DAOs)
* **Network Client**: Ktor `3.0.1` (`shared/.../ChopdaApiService.kt` + `ChopdaHttpClient.kt`)
* **Design System**: Enterprise White & Blue (`#1D4ED8` / `#F8FAFC`) + True Dark OLED (`#111318`) via `ThemeManager`
* **Security**: Android Keystore AES-256-GCM (`SecurityVault.kt`), `BiometricPrompt` hardware auth

---

## 2. 🧭 UI Navigation & 5-Tab Floating Capsule Dock

Persistent bottom navigation via `FloatingCapsuleDock`:

* **Tab 0: Chopda / Dashboard (`Screen.Dashboard`)**: Dual-perspective Rokad cash drawer, Web-aligned 6-metric orders overview, live recent invoices feed, daily statement PDF download.
* **Tab 1: Party / Khata Ledger (`Screen.Party`)**: Customer directory, Udhar/Jama balances, 360° party passbook, credit limits.
* **Tab 2: Billing Hub (`Screen.Billing`)**: Quick POS billing, GST tax invoices, quotation estimates, sales return credit notes.
* **Tab 3: Products Catalog (`Screen.Products`)**: Barcode inventory, HSN codes, GST tax slabs (0%, 5%, 12%, 18%, 28%), stock adjustments.
* **Tab 4: Settings & GST Hub (`Screen.Settings` / `Screen.GstHub`)**: Business switcher, UPI VPA configuration, language switching (English, Hindi, Gujarati), biometric lock.

---

## 3. 🛠️ Build & Verification Commands

### Run Unit Tests
```bash
cd android
./gradlew :shared:testDebugUnitTest :app:testPlayStoreDebugUnitTest :app:testDirectApkDebugUnitTest
```

### Build Debug APKs
```bash
cd android
./gradlew :app:assemblePlayStoreDebug :app:assembleDirectApkDebug
```

### Build Minified Release APKs / Play Bundles
```bash
cd android
./gradlew :app:assemblePlayStoreRelease :app:bundlePlayStoreRelease
```

### Run Maestro E2E Flows
```bash
cd android
./run_e2e_tests.sh
# Or run individual flow
maestro test .maestro/01_login_flow.yaml
```

---

## 4. 🔒 Release Signing & Environment

Release signing is configured in `app/build.gradle.kts` to pull from system environment variables with a clean fallback to the debug keystore for development:

* `KEYSTORE_PATH`: Path to production `.keystore` / `.jks` file
* `KEYSTORE_PASSWORD`: Keystore password
* `KEY_ALIAS`: Key alias name
* `KEY_PASSWORD`: Key password
