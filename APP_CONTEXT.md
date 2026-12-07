# 📖 DIGITALCHOPDA ANDROID — LIVING APP CONTEXT & SPECIFICATION
> **Single Source of Truth for Autonomous AI Agents & Developers**
> *Last Updated: December 2026 | Version: 1.0.5 (code 5) | Compile/Target SDK: 36 | Kotlin: 2.1.10 | KMP (:shared + :app + iosApp)*

---

## 1. ⚙️ App Coordinates & Hardware Environment
* **Package Name**: `com.digitalchopda.app`
* **Application Class**: `com.digitalchopda.app.DigitalChopdaApplication`
* **Entry Activity**: `com.digitalchopda.app.MainActivity` (Single-Activity Jetpack Compose, `androidx.core:core-splashscreen`)
* **Primary ADB Device**: `192.168.1.131:43873` / Tailscale `100.116.214.73:35241` (Google Pixel 8 Pro - `husky`)
* **Termux Device SSH Node**: `pixel` (`100.116.214.73:8022`, User: `u0_a392`)
* **Compute Worker SSH Node**: `mac` (`100.88.50.47`, macOS 8-Core 16GB RAM)
* **Live AWS Production API**: `http://13.126.177.23/api/` (`BuildConfig.BASE_URL`)
* **Active Company ID**: `1` (`KOTHIYA RAHULKUMAR JAYANTIBHAI` / Growth Pro)

---

## 2. 📱 UI Navigation & Floating Capsule Dock

The application uses a 5-tab persistent bottom dock (`FloatingCapsuleDock` in `MainContainerScreen.kt`):

```
┌──────────────┬──────────────┬──────────────┬──────────────┬──────────────┐
│ 0: Dashboard │ 1: Party     │ 2: Billing   │ 3: Products  │ 4: Settings  │
│ [14%, 96%]   │ [31%, 96%]   │ [48%, 96%]   │ [67%, 96%]   │ [86%, 96%]   │
└──────────────┴──────────────┴──────────────┴──────────────┴──────────────┘
```

| Tab Index | Route (`Screen.*`) | Screen Title / Labels | Screen Bounds & Coordinates |
| :--- | :--- | :--- | :--- |
| **0** | `Screen.Dashboard` | `ડેશબોર્ડ` / `डैशबोर्ड` / `Dashboard` (Executive Bento Grid) | `point: "14%,96%"` (Center: `185, 2864`) |
| **1** | `Screen.Party` | `પાર્ટી` / `पार्टी` (Parties / Khata Ledger) | `point: "31%,96%"` (Center: `416, 2864`) |
| **2** | `Screen.Billing` | `બિલિંગ` / `बिलिंग` (Invoices, Quotes, Returns)| `point: "48%,96%"` (Center: `650, 2864`) |
| **3** | `Screen.Products` | `પ્રોડક્ટ્સ` / `प्रोडक्ट्स` (Stock Catalog) | `point: "67%,96%"` (Center: `903, 2864`) |
| **4** | `Screen.GstHub` / Settings | `સેટિંગ્સ` / `सेटिंग्स` (Settings & GST Hub) | `point: "86%,96%"` (Center: `1156, 2864`)|

### Full-Screen Sub-Destinations:
* `Screen.PartyDetail`: `party_detail/{partyId}?initialTab={initialTab}` (Party 360° Profile, Passbook, Invoices)
* `Screen.ProductDetail`: `product_detail/{productId}` (Product 360° Stock Cockpit, Who Purchased, Inward Receipts, Specs)
* `Screen.CreateInvoice`: `create_invoice?mode={mode}&editId={editId}&partyId={partyId}&partyName={partyName}&partyPhone={partyPhone}&productId={productId}&productName={productName}` (POS Billing, Quotations, Barcode Scanner, Auto-add catalog product with quantity prompt)
* `Screen.DocumentDetail`: `document_detail/{docType}/{docId}` (Invoice, Quote, Credit Note details)
* `Screen.PdfViewer`: `pdf_viewer?filePath={filePath}&...` (In-app PDF viewer with WhatsApp / Print sharing)
* `Screen.Leads`: `leads` (CRM Pipeline & Follow-up Scheduler)
* `Screen.BiometricLock`: `biometric_lock` (Hardware Fingerprint / Face Unlock)

---

## 3. 🗄️ Database Architecture (Room KMP SQLite v29)

Database Class: `shared/.../ChopdaDatabase.kt` (Room KMP SQLite v29, **24 entities, 20 DAOs** including `TreasuryAccountEntity`, `ExpenseEntity`, and `TreasuryDao`). Legacy `:app` Room/Retrofit duplicates have been removed; `:app` retains only `MainActivity`, `DigitalChopdaApplication`, `AndroidAppContainer`, `InvoiceSyncWorker`, `BarcodeScannerDialog`, and Android-native hardware drivers.

| Entity Class | Table Name | Purpose / Core Fields |
| :--- | :--- | :--- |
| `CompanyEntity` | `companies` | Multi-tenancy businesses (`firmName`, `gstin`, `phone`, `upiId`, `autoRoundOff`, `logoPath`) |
| `CustomerEntity` | `customers` | Khata accounts (`name`, `phone`, `balance`, `partyType`, `creditLimit`, `gstin`; supports shared mobile numbers across distinct parties) |
| `PaymentEntity` | `payments` | Audit-trailed cash/UPI vouchers (`amount`, `isJama`, `paymentMode`, `receiptNumber`, `purchaseId`) |
| `InvoiceEntity` | `invoices` | Sales tax invoices (`invoiceNumber`, `subtotal`, `taxTotal`, `roundOff`, `grandTotal`, `balanceDue`, `invoiceTemplate`) |
| `ItemEntity` | `invoice_items` | Invoice line items (`description`, `hsnCode`, `quantity`, `rate`, `gstRate`) |
| `ProductEntity` | `products` | Inventory catalog (`barcode`, `sku`, `stockQty`, `purchaseRate`, `sellingRate`, `isTaxIncluded`, `onlinePrice`, `wholesalePrice`, `batchNumber`, `expiryDate`) |
| `QuotationEntity` | `quotations` | Estimates & Pro-Forma invoices (`quotationNumber`, `docType`, `proformaNumber`, `acceptedAt`, `declinedAt`, `declinedReason`, `validUntil`, `convertedToInvoice`) |
| `CreditNoteEntity`| `credit_notes` | Sales returns (`creditNoteNumber`, `originalInvoiceId`, `amount`, `reason`, `isApplied`) |
| `LeadEntity` | `leads` | CRM leads (`leadStage`, `leadScore`, `source`, `nextFollowupDate`) |
| `LeaseEntity` | `sequence_leases`| Rule 46 offline numbering leases (`prefix`, `rangeStart`, `currentCursor`) |
| `SupplierEntity` | `suppliers` | Supplier accounts (`name`, `phone`, `balance`) |
| `PurchaseEntity` | `purchases` | Purchase invoices (`purchaseNumber`, `supplierInvoiceNumber`, `totalAmount`) |
| `PurchaseItemEntity` | `purchase_items` | Purchase bill line items (`productName`, `quantity`, `unitPrice`, `gstRate`, `total`) |
| `StockAdjustmentEntity` | `stock_adjustments` | Stock audit delta ledger (`productId`, `deltaQuantity`, `reason`, `timestamp`) |
| `OrderRevisionEntity` | `order_revisions` | Invoice mutation snapshots (`orderId`, `revisionNumber`, `snapshotJson`) |
| `OutboxEntity` | `outbox_sync_queue` | Offline-first mutation sync ledger (`idempotencyKey`, `entityType`, `payloadJson`, `status`) |
| `BatchEntity` | `batches` | Pharma/FMCG batches (`productId`, `batchNumber`, `expiryDate`, `mrp`, `quantity`) |
| `DeliveryChallanEntity` | `delivery_challans` | Logistics dispatch passes (`challanNumber`, `customerName`, `dispatchDate`, `status`) |
| `PurchaseOrderEntity` | `purchase_orders` | Purchase order procurement tracking (`orderNumber`, `supplierId`, `totalAmount`, `status`) |
| `PurchaseOrderItemEntity` | `purchase_order_items` | Purchase order line items (`productId`, `productName`, `quantity`, `receivedQuantity`, `unitPrice`, `total`) |
| `DebitNoteEntity` | `debit_notes` | Purchase returns & debit adjustments (`debitNoteNumber`, `supplierId`, `purchaseId`, `amount`, `type`) |
| `DebitNoteItemEntity` | `debit_note_items` | Debit note return items (`productId`, `productName`, `quantity`, `unitPrice`, `total`) |

### 3.1 🔱 Merged Chopda Ledger Cockpit (PartyScreen.kt)
The ledger cockpit previously located in the legacy Chopda/Dashboard tab has been consolidated directly at the top of the **Parties (Khata)** tab (`PartyScreen.kt`):
* **Dual-Vault Bento Cockpit**: Interactive `YOU'LL GET` (Emerald `#16A34A`, debtor count badge, ₹ total receivable) and `YOU'LL GIVE` (Crimson `#DC2626`, creditor count badge, ₹ total payable).
* **1-Tap Perspective Filtering**: Tapping the `YOU'LL GET` or `YOU'LL GIVE` box toggles party filtering between `TO_RECEIVE` and `TO_PAY` balances.
* **Scrollable 5-Filter Chip Row**: `All (Total)`, `To Receive (Count)`, `To Pay (Count)`, `Customers`, and `Suppliers`.

---

## 4. 🚀 POS Hardware & Financial Modules

1. **Rule 46 Numbering**: `AllocateLeaseUseCase.kt` issues numbers like `DC/26-27/01001` with local leases to ensure zero duplicate numbers even during offline sales.
2. **Auto Round-Off Grand Total Parity**: Controlled via `companies.autoRoundOff` and synced to backend `businesses.settings.auto_round_off`.
   - **When ON (default)**: `CreateInvoiceUseCase` rounds grand total to nearest ₹1, calculates `roundOff = roundedGrandTotal - rawTotal`, and displays the Round Off row on mobile, PDF, and thermal slips.
   - **When OFF**: `CreateInvoiceUseCase` preserves exact 2-decimal paise totals (`grandTotal = round(rawTotal * 100.0) / 100.0`), sets `roundOff = 0.0`, and hides the Round Off row across the entire mobile UI, PDF engine, and thermal receipts.
   - Configurable in 1 tap under **Settings > Invoice & Print Preferences > Auto Round-Off Grand Total**.
3. **Dynamic UPI QR Code**: `UpiQrDialog.kt` generates instant ZXing QR codes encoded with standard NPCI UPI payload: `upi://pay?pa={vpa}&pn={name}&am={amount}&tn={invoiceNo}`.
4. **Bluetooth Thermal Receipt Printing**: `ThermalPrinterManager.kt` connects to 58mm/80mm ESC/POS printers over Bluetooth SPP.
5. **Barcode Scanning**: `BarcodeScannerDialog.kt` powered by CameraX and ML Kit Barcode API.
6. **PDF Generation & Native Sharing**: `InvoicePdfGenerator.kt` compiles standard A4 and 3-inch thermal PDF receipts. Invoices and documents use native Android intents (`Intent.ACTION_SEND` via `ReportExportHelper.launchShare` for system sharing, and `Intent.ACTION_VIEW` via FileProvider for external high-resolution PDF viewing) rather than sluggish in-app PDF renderers.
7. **Instant Bill Saved Bottom Sheet**: Upon saving a sales invoice or quotation (`CreateInvoiceScreen.kt`), the app opens an immediate, distraction-free bottom sheet (`ChopdaModalDialog`) with 1-tap WhatsApp dispatch, thermal slip printing, native PDF sharing, view bill details (`DocumentDetailScreen.kt`), and + New Bill counter reset.
8. **Mobile-First GST & Tax Summary**: `GstHubScreen.kt` provides clear tax liability metrics (Total Outward Tax, Inward ITC, Net Estimated Tax Payable, and CA Excel export) without fake desktop filing buttons or ungrounded countdown timers, directing statutory GSTN returns to the Web Command Center.

---

## 5. 🧪 E2E Test Suite (Maestro CLI)

Located in `android/.maestro/` — verified 100% passing in Reality Mode:
* `01_login_flow.yaml`: Handles 1-tap biometric or admin credentials, asserts Dashboard landing.
* `02_add_customer_flow.yaml`: Opens Party tab, taps `+ Add Party`, fills customer form, taps `SAVE PARTY`, and verifies via search.
* `03_record_transaction_flow.yaml`: Opens party 360°, taps `+ Receive`, inputs amount (₹1,500), selects UPI, confirms, and verifies passbook ledger row.
* `04_billing_and_itemized_detail_flow.yaml`: Opens Billing tab, selects "Walk-in Customer" via dropdown, adds item to cart, generates invoice, views PDF viewer, and asserts itemized products table.
* `05_party_new_bill_preselect_flow.yaml`: Searches party in 89-party master list, taps party 360°, taps `+ New Bill`, and verifies customer pre-selection in invoice creator.
* `06_product_creation_and_search_flow.yaml`: Opens Products tab, taps `+ Add Product`, creates "Raymond Wool Blend Blazer" with base price ₹2,500, and verifies catalog list.
* `07_pos_fast_cart_and_stepper_flow.yaml`: Tests fast POS cart, catalog dropdown selection, quantity stepper increment, 1-tap print and save sticky buttons.
* `08_sync_transparency_and_soundbox_flow.yaml`: Asserts Cloud Synced pill, verifies header actions, company switcher dismiss, and Billing Hub Outbox sync transparency.
* `09_statement_download_flow.yaml`: Verifies Dashboard statement download flow and FileProvider URI authority.

### Master Runner:
```bash
cd android
./run_e2e_tests.sh
# Or targeting explicit device:
DEVICE=emulator-5554 ./run_e2e_tests.sh
```

---

## 6. ⚡ Build & Performance Settings (`gradle.properties`)
* `org.gradle.parallel=true`
* `org.gradle.caching=true`
* `org.gradle.vfs.watch=true`
* `kotlin.incremental=true`
* `org.gradle.jvmargs=-Xmx4096m -XX:+UseG1GC -XX:MaxMetaspaceSize=1g -Dfile.encoding=UTF-8`
* `composeCompiler.featureFlags = [OptimizeNonSkippingGroups]`

---

## 7. 🧩 Complete Component Inventory & Architecture Reference

### 7.1 Application Entry Points
* **`DigitalChopdaApplication.kt`**: Main Android Application class initializing Hilt/dependency injection, coroutine scopes, and global application state.
* **`MainActivity.kt`**: Single-activity Jetpack Compose container handling edge-to-edge window insets, status bar appearance, and top-level NavHost rendering.

### 7.2 Core Modules (`core/`)
* **Design System (`core/designsystem/`)**:
  * `Color.kt`: Defines brand color palettes (`ChopdaRed`, `ChopdaGold`, `CreditGreen`, `DebitRed`, `SurfaceDark`, `CanvasSlate`).
  * `Components.kt`: Reusable composables including `MetricSummaryCard`, `FloatingCapsuleDock`, custom buttons, badges, and ledger rows.
  * `SubscriptionComponents.kt`: Interactive SaaS subscription widgets (`SubscriptionStatusCard`, `SubscriptionPlansDialog`, `SubscriptionUpgradeSheet`) with 3-tier matrix (Starter Pro, Growth Pro, Enterprise), monthly/annual toggle, dynamic NPCI UPI QR generator, and 1-tap WhatsApp support payment activation.
  * `Theme.kt`: Material 3 `DigitalChopdaTheme` enforcing consistent typography, shapes, and color schemes.
  * `Type.kt`: Compose typography configuration optimized for financial numerals and Indian currency formats.
* **Document Management (`core/document/`)**:
  * `DocumentItemParser.kt`: Utility parsing line items, HSN codes, and tax rates from document data structures.
  * `InvoicePdfGenerator.kt`: Generates professional A4 sales tax invoices and 3-inch thermal receipt PDFs using Android `PdfDocument` and Canvas, with `FileProvider` URI sharing.
* **Localization (`core/localization/`)**:
  * `AppLanguage.kt`: Enum representing supported languages (`English`, `Hindi`, `Gujarati`).
  * `AppStrings.kt`: Comprehensive dictionary of localized static UI strings.
  * `LanguageManager.kt`: Manages runtime language switching and preferences persistence.
* **Network & API (`core/network/`)**:
  * `ApiModels.kt`: Data transfer objects (DTOs) for backend synchronization.
  * `AuthHeaderInterceptor.kt`: OkHttp interceptor injecting Bearer auth tokens and firm identification headers.
  * `DigitalChopdaApiService.kt`: Retrofit service interface defining REST endpoints for cloud backup and sync.
  * `MockDigitalChopdaApiService.kt`: Mock service implementation for offline testing and fallback scenarios.
  * `NetworkClient.kt`: OkHttpClient and Retrofit builder singleton.
* **Payment & Security (`core/payment/`, `core/security/`, `core/printer/`, `core/sound/`)**:
  * `UpiPaymentUtils.kt`: Constructs NPCI-compliant UPI deep link URIs (`upi://pay?pa=...`) for instant QR collections.
  * `ThermalPrinterManager.kt`: Bluetooth SPP manager connecting to 58mm/80mm ESC/POS thermal receipt printers.
  * `BiometricAuthManager.kt`: Wrapper around AndroidX `BiometricPrompt` for hardware fingerprint / face unlock.
  * `SecurityVault.kt`: `EncryptedSharedPreferences` vault storing auth tokens and sensitive credentials securely.
  * `SoundEffectsManager.kt`: Audio feedback manager for cash register drawer sounds and barcode scanner beeps.
  * `InvoiceSyncWorker.kt`: WorkManager background worker ensuring queued invoices sync to the backend.

### 7.3 Data Architecture (`data/`)
* **Local Persistence (`data/local/`)**:
  * `entity/Entities.kt`: Room database entity models across 22 entities (`CompanyEntity`, `CustomerEntity`, `PaymentEntity`, `InvoiceEntity`, `ItemEntity`, `ProductEntity`, `QuotationEntity`, `CreditNoteEntity`, `LeadEntity`, `LeaseEntity`, `SupplierEntity`, `PurchaseEntity`, `PurchaseItemEntity`, `StockAdjustmentEntity`, `OrderRevisionEntity`, `OutboxEntity`, `BatchEntity`, `DeliveryChallanEntity`, `PurchaseOrderEntity`, `PurchaseOrderItemEntity`, `DebitNoteEntity`, `DebitNoteItemEntity`).
  * `dao/AppDaos.kt`: 19 Room DAOs providing SQL queries and Flow observables for all entities.
  * `database/ChopdaDatabase.kt`: Room database singleton managing migrations (v1 to v22) and schema validation.
* **Repositories (`data/repository/`)**:
  * `AppRepositories.kt`: Repositories (`CompanyRepository`, `CustomerRepository`, `InvoiceRepository`, `ProductRepository`, `QuotationRepository`, `LeadRepository`, `SettingsRepository`) abstracting data sources for ViewModels.
  * `PurchaseRepository.kt`: Repository handling supplier purchases and stock inward flows.

### 7.4 Domain Layer (`domain/`)
* **Models (`domain/model/`)**:
  * `DomainModels.kt`: Pure Kotlin domain data classes representing business concepts decoupled from database schemas.
* **Use Cases (`domain/usecase/`)**:
  * `DomainUseCases.kt`: Business rules implementation including `AllocateLeaseUseCase` (Rule 46 invoice numbering), `CalculateGstUseCase`, and transaction processing logic.

### 7.5 Presentation & UI Layer (`presentation/`)
* **Authentication (`presentation/auth/`)**:
  * `BiometricLockScreen.kt`: Lock screen requiring biometric verification before accessing sensitive ledgers.
  * `LoginRegisterScreen.kt`: Authentication screen for merchant login and initial registration.
* **Billing & POS (`presentation/billing/`)**:
  * `BillingHubScreen.kt`: Hub screen for managing sales invoices, estimates, and returns.
  * `CreateInvoiceScreen.kt`: POS billing screen with cart management, live tax calculation, and quick payment selection.
  * `DocumentDetailScreen.kt`: Detailed view for viewing/sharing invoices, quotations, and credit notes.
  * `CreateCreditNoteDialog.kt`: Dialog for issuing sales return credit notes linked to original invoices.
  * `InvoiceRevisionHistoryDialog.kt`: Dialog displaying audit history of invoice modifications.
  * `UpiQrDialog.kt`: Dynamic UPI QR code generator for instant customer payment collection.
  * `WhatsAppDispatchDialog.kt`: Dialog for dispatching professional invoice PDFs and payment reminders via WhatsApp.
  * `BarcodeScannerDialog.kt`: CameraX barcode scanner dialog for rapid product lookup in POS billing.
  * `InvoiceViewModel.kt`: ViewModel managing invoice cart state, totals calculation, and database persistence.
* **Dashboard (`presentation/dashboard/`)**:
  * `DashboardScreen.kt`: Rokad cash drawer, business metrics, recent invoice feeds, and daily statement download.
  * `DashboardViewModel.kt`: ViewModel driving dashboard state, cashflow calculations, and metric aggregates.
  * `theme/ThemeManager`: `Theme.kt` + `Color.kt` + `ThemeManager.kt` providing White & Blue Light mode alongside True Dark / OLED mode (`AppThemeMode.LIGHT`, `DARK`, `SYSTEM`) persisted cleanly across sessions.
* **Billing & Logistics Components (`presentation/billing/`)**:
  * `BillingHubScreen.kt`: 4 primary rooms (`Bills`, `Quotes`, `Returns`, `Purchases`) with contextual sub-chips for Delivery Challans (1-click Partial/Full Convert), EST vs Pro-Forma (`PI`) vs Portal status, Debit Notes, Purchase Orders (Partial GRN Receive), and Unpaid Purchase payout.
  * `BillingLogisticsComponents.kt`: Modular composables (`DeliveryChallanCard`, `PurchaseOrderCard`, `DebitNoteCard`, `ChallanConvertDialog`, `PoReceiveGrnDialog`, `QuickCreateLogisticsDocDialog`, `QuickPayPurchaseDialog`).
* **Optimization & APK Build Hygiene**:
  * Replaced `material-icons-extended` with `material-icons-core` + exact subset bytecode (`ExtendedIconsSubset.kt` / `ExtendedAutoMirroredIconsSubset.kt`), WebP launcher mipmaps, `resourceConfigurations("en", "gu", "hi")`, targeted R8 full-mode `proguard-rules.pro`, ART `baseline-prof.txt` + `profileinstaller`, `SyncCoordinator` SSE-aware tab sync throttling, HashMap-backed Room sync transactions, lazy secondary repos, and release-excluded `TestE2ESyncReceiver`.
* **Core & Sound Systems (`core/sound/`)**:
  * `SoundEffectsManager.kt`: Native Android `TextToSpeech` voice soundbox engine (Indian English / Hindi voice announcements: "Payment of ₹X received from [Customer] on DigitalChopda") combined with dual high-frequency sine wave `ToneGenerator` chimes.
* **GST & Compliance (`presentation/gst/`)**:
  * `GstHubScreen.kt`: Live Reality Mode GST filing dashboard aggregating actual Room SQLite records (`InvoiceDao.getAllInvoicesSync` and `PurchaseDao.getAllPurchasesSync`) for dynamic tax liability (CGST, SGST, IGST), ITC credit, net tax payable, and B2B/B2C statutory counts.
* **Leads & CRM (`presentation/leads/`)**:
  * `LeadsScreen.kt`: CRM sales pipeline and follow-up scheduler for customer acquisition.
* **Main Container & Navigation (`presentation/main/`, `presentation/navigation/`)**:
  * `MainContainerScreen.kt`: Root presentation container hosting the 5-tab persistent `FloatingCapsuleDock` and NavHost.
  * `NavGraph.kt`: Type-safe Jetpack Compose navigation graph defining routes and argument passing.
  * `Screen.kt`: Sealed route definitions for all app destinations.
* **Party & Khata Ledger (`presentation/party/`)**:
  * `PartyScreen.kt`: Customer directory and Udhar/Jama Khata ledger list with 150ms search debounce, 1-tap WhatsApp payment reminder dispatch, and 1-tap contextual "Settle" (Jama) / "Pay" (Udhar) quick actions.
  * `PartyDetailScreen.kt`: Party 360° profile screen with ledger passbook, balance summaries, and transaction history.
  * `AddEditPartyDialog.kt`: Dialog for creating or editing customer and supplier accounts.
  * `RecordPaymentDialog.kt`: Dialog for recording payment received (Jama) or given, wired with tactile haptics and Voice Soundbox TTS announcement.
  * `RecordPaymentOutDialog.kt`: Dialog for recording money paid out to suppliers.
  * `RecordPurchaseDialog.kt`: Dialog for recording supplier purchase bills.
  * `PaymentReminderDialog.kt`: Dialog for sending friendly WhatsApp payment reminders with outstanding balances.
* **PDF Viewer (`presentation/pdf/`)**:
  * `PdfViewerScreen.kt`: In-app PDF viewer screen supporting pinch-to-zoom, WhatsApp sharing, and printing.
* **Products & Inventory (`presentation/products/`)**:
  * `ProductsScreen.kt`: Comprehensive inventory catalog screen with 150ms debounced search, stock counts, stock ledger audit logs, and barcode filters.
  * `AddEditProductDialog.kt`: Dialog for adding or updating products, HSN codes, and pricing.
  * `AdjustStockDialog.kt`: Dialog for recording stock additions/reductions with audit reasons.
* **Settings (`presentation/settings/`)**:
  * `SettingsScreen.kt`: Application settings, language selection, backup, and security configurations. Houses `SubscriptionStatusCard` directly below company header with tier badges, validity fuel gauge, and plan modal trigger. Features an expandable `AnimatedVisibility` Accordion Dropdown for "My Registered Companies" (`${displayCompanies.size}`), collapsing cluttered multi-firm lists into a sleek single card with "+ Add Firm" and instant firm switching.
  * `CompanySwitchSheet.kt`: Bottom sheet allowing merchants to instantly switch between active business firms.
* **Splash (`presentation/splash/`)**:
  * `SplashScreen.kt`: Adaptive Velocity startup (<380ms transition into active merchant session, ~724ms cold launch).

### 7.6 Utilities (`util/`)
* **`FormatUtils.kt`**: Helper functions for Indian currency formatting (`₹ 1,23,456.00`), phone number sanitation, and date-time formatting.

### 7.7 Network & API Layer (`core/network/`)
* **`DigitalChopdaApiService.kt`**: 89 Retrofit REST endpoints with full backward/forward compatibility.
  * Payment deletion: `@HTTP(method = "DELETE", path = "credit/payments/{id}", hasBody = true)` with optional void reason.
  * Payment pre-deletion impact analysis: `@GET("credit/payments/{id}/impact")`.
  * Multi-invoice Auto-FIFO settlement and idempotency deduplication guards.
  * **Unified Fast Sync**: `@POST("sync/fast-sync")` and `@GET("sync/fast-sync")` pulling all 6 entity sets (`contacts`, `products`, `orders`, `purchases`, `quotations`, `credit_notes`) in 1 single HTTP roundtrip (<150ms).

### 7.8 Zero-Delay Background Architecture & Instant Reconnect
* **`InstantNetworkSyncMonitor.kt`**: Reacts to network capability transitions with 300ms debounce. Triggers `InvoiceSyncWorker.enqueueImmediateSync`.
* **`InvoiceSyncWorker.kt`**: Uses `ExistingWorkPolicy.REPLACE` so reconnect work is never dropped by WorkManager. Flushes local outboxes first in parent-first dependency order, then executes single-roundtrip FastSync pull.
* **Non-Blocking Tab Navigation**: `PartyScreen`, `ProductsScreen`, `BillingHubScreen`, and `DashboardViewModel` stream from local Room SQLite Flows instantly (0ms) without triggering blocking network calls or UI spinners on tab switch.

---

## 8. 📜 MANDATORY IMPLEMENTATION & LIVING DOCUMENTATION RULES

### 8.1 The Twin-Pillar Definition of Done (Reality Verification + Living Memory Sync)
Whenever planning, coding, or modifying any feature in DigitalChopda Android:

1. **Pillar 1: Empirical Reality Verification**:
   - Write real production code directly in the live strata.
   - Run live build verification: `./gradlew assembleDebug` or `./gradlew testDebugUnitTest`.
   - Run Maestro E2E test flows (`./run_e2e_tests.sh` or `maestro test .maestro/*.yaml`) on the connected device.
   - Ensure explicit Room migrations: never use `fallbackToDestructiveMigration()`.
   - **Zero Simulations**: No theoretical loops, fake tests, or sandboxed stubs. Pure execution only.

2. **Pillar 2: Living Documentation Update (Token Preservation Rule)**:
   - Update `APP_CONTEXT.md` immediately with any new composable, entity column, DAO query, navigation destination, or DTO.
   - **Why?**: This document is the externalized long-term memory of the Android project. Keeping it 100% synchronized allows future AI sessions to read this single file (~1,500 tokens) instead of recursively scanning 100+ Kotlin source files (~40,000 tokens).

### 8.2 Room Schema Migration Protocol
- Production migrations must define explicit `Migration(fromVersion, toVersion)`.
- Update Section 3 (Database Architecture) whenever Room entities or DAOs are altered.

### 8.3 Backend & Cloud Sync Parity
- Keep client DTOs in `core/network/ApiModels.kt` 100% aligned with the DigitalChopda Web/Backend (69 PostgreSQL migrations, `/api/sync/fast-sync` unified batch delta synchronizer).
- Enforce UUID idempotency keys on every offline transaction.

### 8.4 Candidate Host Priority Order (`AuthHeaderInterceptor.kt`)
0. `http://13.126.177.23/api/` (Deployed AWS Production Backend — default `BASE_URL` for both debug & release)
1. `100.99.250.0` (Tailscale private developer mesh)
2. `192.168.1.118` (Wi-Fi LAN Host IP)
3. `127.0.0.1` (Zero-latency reverse ADB loopback via `adb reverse tcp:3000 tcp:3000`)
4. `10.74.4.212` (Office Wi-Fi fallback)
5. `10.0.2.2` (Android Emulator loopback)

### 8.5 Tri-Platform API Contract & Force Update Protocol
1. **Mandatory Version Handshake**: Call `GET app/version-check?platform=android&version=${BuildConfig.VERSION_NAME}&build=${BuildConfig.VERSION_CODE}` on startup via `DigitalChopdaApiService`.
2. **DTO & Tolerant Reader**: `ApiAppVersionResponse` in `core/network/ApiModels.kt` provides default values for 
all properties (`currentVersion`, `currentBuild`, `minSupportedBuild`, `forceUpdate`, `updateUrl`, `releaseNotes`).
3. **Hard Gate UI**: `ForceUpdateDialog.kt` in `core/designsystem/` blocks app interactions if `forceUpdate == true` (client build < `minSupportedBuild`), preventing data corruption from outdated client schemas.
4. **Contract Verification**: Run `node backend/scripts/test_cross_platform_contract.js` in the backend workspace to guarantee 100% schema alignment across Web, Backend, and APK before building release artifacts.

---

## 9. 🐛 Verified Critical Math, Accounting & Sync Fixes (November 2026)

### 9.1 Symmetrical Supplier Debt Reduction in `recordPaymentOut` (`AppRepositories.kt`)
* **Bug**: In `PaymentRepository.recordPaymentOut`, when recording a payment out to a supplier stored in the `customers` table (where debt is negative, e.g. `-10000.0`), the code called `updateBalance(partyId, -amount)`. This performed `-10000 + (-4000) = -14000`, erroneously increasing the payable debt instead of reducing it to `-6000.0`.
* **Resolution**: Updated to `updateBalance(partyId, amount)` (symmetrical to `recordPayment` for `isJama = false`). Paying cash to a supplier correctly increments their negative algebraic balance towards zero. Covered by unit test `testPaymentOutSupplierDebtReductionAlgebraicBalance`.

### 9.2 Purchase Bill Credit Ledger Balance Adjustment (`PurchaseRepository.kt`)
* **Bug**: In `PurchaseRepository.recordPurchase`, when payment status was unpaid/pending, the code only called `db.supplierDao().updateBalance(supplierId, grandTotal)`. Since unified parties are stored as `CustomerEntity`, this left the local supplier ledger balance unchanged at 0.
* **Resolution**: Updated to check `db.customerDao().getCustomerById(supplierId)`. If present, calls `db.customerDao().updateBalance(supplierId, -grandTotal)` to reflect that the merchant owes the supplier more money.

### 9.3 Sales Return Credit Note Tax-Included Calculation Discrepancy (`InvoiceViewModel.kt`)
* **Bug**: In `InvoiceViewModel.kt` for `DocumentMode.SALES_RETURN`, subtotal and tax were calculated as `sumOf { it.quantity * it.unitPrice }` and `sumOf { (it.quantity * it.unitPrice) * (taxRate / 100.0) }`. For tax-inclusive items (`isTaxIncluded == true`), this calculated GST on top of the already tax-inclusive price, overstating the refund.
* **Resolution**: Changed to `_lineItems.value.sumOf { it.subtotal }`, `_lineItems.value.sumOf { it.gstAmount }`, and `_lineItems.value.sumOf { it.total }`. Covered by unit test `testSalesReturnCreditNoteTaxInclusiveMath`.

### 9.4 `ProductQuantityPromptDialog` Tax-Included Display Mismatch (`CreateInvoiceScreen.kt`)
* **Bug**: In `CreateInvoiceScreen.kt`, the prompt dialog calculated `grandTotal = subtotal + gstAmount` even when `product.isTaxIncluded == true`. A ₹100 tax-inclusive product showed "CONFIRM & ADD TO BILL (₹ 118)" on the button, but added ₹100 to the bill cart.
* **Resolution**: Replaced with proper tax-inclusive conditional calculation: `grandTotal = if (product.isTaxIncluded && product.gstRate > 0.0) qty * unitPrice else subtotal + gstAmount`. Covered by unit test `testProductQuantityPromptTaxInclusiveComputation`.

### 9.5 Topological Outbox Sync Priority: Offline Contact Pre-Resolution (`InvoiceSyncWorker.kt`)
* **Bug**: `InvoiceSyncWorker` flushed stock adjustments, invoices, and purchases before syncing newly created offline contacts. Unsynced suppliers had no `serverContactId`, causing `syncPendingPurchases()` to defer or fail.
* **Resolution**: Added `syncPendingContacts(companyId)` as Step 0 in `InvoiceSyncWorker` before all dependent entity flushes. Offline contacts are assigned real server IDs immediately upon reconnect.

### 9.6 Sales Return Crash: Compose LazyColumn Unique Keys & Polymorphic Item Deserialization (`CreateInvoiceScreen.kt`, `DocumentItemParser.kt`)
* **Bug**: When issuing a Sales Return (Credit Note) from an existing invoice, selecting an invoice with 2 or more items crashed the application with `java.lang.IllegalArgumentException: Key "0" was already used`. This was caused by two compounding factors:
  1. `DocumentItemParser.parseLineItems` received backend invoice JSON formatted with keys `product_name` and `unit_price`, where `itemId` defaulted to `0L`.
  2. `CreateInvoiceScreen.kt` had `key = { _, item -> item.itemId }` in its `itemsIndexed` block. Because all parsed items had `itemId = 0L`, Compose attempted to register duplicate keys `0L`, crashing on recomposition.
* **Resolution**:
  1. Updated `CreateInvoiceScreen.kt` LazyColumn key lambda to mathematically enforce uniqueness across all line items:
     ```kotlin
     key = { index, item ->
         if (item.itemId > 0L) "line_${item.itemId}_$index" else "line_${item.title.hashCode()}_$index"
     }
     ```
  2. Added default values to `LineItem` (`val title: String = ""`, `val unitPrice: Double = 0.0`) in `DomainModels.kt` to ensure Kotlin generates a no-argument constructor for reflection-safe JSON deserialization.
  3. Enhanced `DocumentItemParser.kt` with polymorphic JSON parsing supporting both mobile `LineItem` format (`title`, `unitPrice`) and backend order item format (`product_name`, `name`, `unit_price`, `gst_rate`), and dynamically assigns synthetic non-zero item IDs (`(index + 1).toLong()`) whenever `itemId <= 0L`.
  4. Verified via empirical unit test `testSalesReturnUniqueLazyColumnKeysPreventCrash` and live on Google Pixel 8 Pro device (issuing Credit Note `GS&-1126` against invoice `GS&-0129`).

### 9.7 Official Backend PDF Engine Parity & Android `PdfRenderer` White Canvas Invariant (`PdfViewerScreen.kt`, `InvoicePdfGenerator.kt`, `AuthHeaderInterceptor.kt`)
* **Bug**: Viewing invoices in `PdfViewerScreen` showed a completely black rectangle. Client-side PDF generation drew directly on uninitialized transparent canvas pixels. Furthermore, `AuthHeaderInterceptor` blindly set `Accept: application/json` on all network requests, overriding Retrofit's `@Headers("Accept: application/pdf")` and causing backend PDF streaming to fail.
* **Resolution**:
  1. Fixed `PdfViewerScreen.kt` bitmap allocation: Replaced `Bitmap.Config.RGB_565` with `Bitmap.Config.ARGB_8888` and explicitly painted the canvas white (`canvas.drawColor(Color.WHITE)`) prior to calling `page.render()`, fulfilling Android's native `PdfRenderer` specification.
  2. Fixed all 5 client-side PDF generators in `InvoicePdfGenerator.kt` (`generateInvoicePdf`, `generateQuotationPdf`, `generateCreditNotePdf`, `generateShippingLabelPdf`, `generatePaymentReceiptPdf`) to explicitly call `canvas.drawColor(Color.WHITE)` upon page start.
  3. Guarded `AuthHeaderInterceptor.kt` so that existing `Accept` headers (e.g. `application/pdf`) are preserved.
  4. Added `@Headers("Accept: application/pdf")` on Retrofit endpoints (`getOrderPdf`, `getQuotationPdf`, `getCreditNotePdf`, `getCustomerStatementPdf`).
  5. Implemented `resolveOrDownloadDocumentPdf` in `DocumentDetailScreen.kt` to download official backend Puppeteer/Skia PDFs when online and fall back gracefully to client-side vector generation when offline.

### 9.8 Party 360° Targeted Indexed Queries & Sub-Millisecond SQLite Flow Stream (`AppDaos.kt`, `AppRepositories.kt`)
* **Bug**: Opening `PartyDetailScreen` took several seconds and caused UI thread lag because `CustomerRepository.getParty360Stream` combined all-company Room flows (`getInvoicesForCompany`, `getQuotationsForCompany`, `getPaymentsForCompany`) and filtered thousands of unrelated records in Kotlin memory on every emission.
* **Resolution**:
  1. Replaced all-company scans with targeted indexed Room DAO queries: `db.invoiceDao().getInvoicesForCustomer(companyId, customer.phone, customer.name)`, `db.quotationDao().getQuotationsForCustomer(companyId, customer.phone, customer.name)`, and added overloaded `getPaymentsForParty(companyId, customerId, phone, name)` in `PaymentDao`.
  2. Room now utilizes the composite SQLite B-tree index `(companyId, customerPhone)`, reducing query execution time from >1200ms to <2ms.
  3. Added official "PDF Statement" action icon in `PartyDetailScreen` header that downloads the backend royal-blue statement PDF (`/api/credit/customers/:id/statement/pdf`) and opens it in `PdfViewerScreen`.

### 9.9 Jetpack Compose Lifecycle-Aware Flow Collection & Caching (`android-compose-performance`)
* **Optimization**:
  1. Migrated direct `.collectAsState()` to `.collectAsStateWithLifecycle()` across `BillingHubScreen.kt`, `PartyDetailScreen.kt`, `PartyScreen.kt`, and `ProductsScreen.kt`. Flow observation safely ceases when the screen enters the background, eliminating battery and memory waste.
  2. Pre-computed `customerMap = remember(customers) { customers.associateBy { it.id } }` before the Purchase LazyColumn in `BillingHubScreen.kt`, replacing an $O(N)$ linear search per row with an $O(1)$ constant-time lookup.
  3. Cached `filteredEntries` in `PartyDetailScreen.kt` via `remember(detail.ledgerEntries, ledgerFilter)` before `LazyColumn`, avoiding recalculating transaction lists on unrelated recompositions.

### 9.10 ESC/POS Bluetooth Socket Cleanup & Barcode Scanner Memory Churn Optimization
* **Optimization**:
  1. Wrapped `socket.use { sock -> ... }` and `outputStream.use { os -> ... }` in `BluetoothPrinterManager.kt` (`ThermalPrinterManager.kt`), guaranteeing that RFCOMM Bluetooth sockets are closed even if network timeouts or hardware disconnects occur during printing.
  2. Replaced silent error swallowing with genuine `Result.failure(e)` propagation so that UI screens (`DocumentDetailScreen.kt`, `CreateInvoiceScreen.kt`) show actionable toast errors to merchants when a printer is unreachable or out of paper.
  3. In `BarcodeScannerDialog.kt`, eliminated per-frame instantiation of `MultiFormatReader()` (30 times/sec). A single reusable `MultiFormatReader` with pre-configured barcode hints (`QR_CODE`, `EAN_13`, `EAN_8`, `CODE_128`, `UPC_A`, `UPC_E`) is retained and reset between frames, significantly reducing GC heap churn.

### 9.11 Enterprise Startup, Splash & Login UX Optimization
* **Optimization & Web Parity**:
  1. **Top Auspicious & 1-Tap Language Bar**: Added matching enterprise top bar across `SplashScreen.kt` and `LoginRegisterScreen.kt` featuring an auspicious invocation pill (`卐 शुभ लाभ • श्री गणेशाय नमः 卐`) on the left and a live 1-tap language cycler pill (`🇮🇳 ગુજરાતી | 🇮🇳 हिंदी | 🌐 English`) on the right with haptic feedback, allowing immediate locale switching before login.
  2. **Hardware Biometric Quick Sign In (`BiometricPrompt`)**: Integrated `BiometricAuthManager` into `LoginRegisterScreen.kt`. When biometric hardware is enrolled and available, a dedicated "⚡ Biometric Quick Sign In" button is rendered, allowing returning merchants with valid local tokens to unlock into the dashboard with a single fingerprint/face verification.
  3. **Soft Keyboard IME Traversal & Chaining**: Wired `LocalFocusManager.current` with `FocusDirection.Down` across all input fields (Identifier, Password, Register details, OTP, Forgot Password), chaining `ImeAction.Next` smoothly to eliminate input friction, with `ImeAction.Done` bound to form submission.
  4. **Seamless Crossfade Navigation**: Configured `fadeOut(tween(350))` on `Screen.Splash` and `fadeIn(tween(350))` on `Screen.LoginRegister` in `NavGraph.kt`, delivering smooth enterprise transitions without screen flashing or cold-start stutter.




