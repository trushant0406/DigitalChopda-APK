---
name: mobile-maestro-e2e
description: Runs and maintains DigitalChopda Maestro UI E2E flows across Android devices and iOS Simulators, plus Play Store compliance checks. Activate when adding screens, updating Compose testTags/labels, verifying Web-to-Mobile sync E2E, or running release gates.
---

# Mobile Maestro E2E & Play Compliance Skill

## 1. Automated Verification Commands
Run from `/home/savan/Desktop/DigitalChopdaAndroid/android`:

```bash
# 1. Play Store Policy Audit (Zero Violations Required)
bash ./scripts/check_play_policy.sh

# 2. Forward Local USB Device -> Host Backend (:4000)
adb reverse tcp:4000 tcp:4000

# 3. Run All 9 Core Maestro Flows (Android)
./run_e2e_tests.sh --android [--build]

# 4. Run Single Maestro Flow
maestro test .maestro/04_billing_and_itemized_detail_flow.yaml

# 5. Run Cross-Platform Web <-> APK Sync E2E Flows
maestro test .maestro/test_e2e_invoice_apk_to_web.yaml
maestro test .maestro/test_e2e_invoice_web_to_apk.yaml

# 6. iOS Simulator Flows (macOS)
./run_e2e_tests.sh --ios [--build]
```

## 2. Existing Flow Inventory (`android/.maestro/`)
- Core flows (`run_e2e_tests.sh`): `01_login_flow.yaml` through `09_statement_download_flow.yaml`
- Play Billing / Multi-Account E2E: `10_play_multi_account_plan_e2e.yaml`
- Cross-Platform Parity Flows: `test_e2e_party_apk_to_web.yaml`, `test_e2e_party_web_to_apk.yaml`, `test_e2e_invoice_apk_to_web.yaml`, `test_e2e_invoice_web_to_apk.yaml`, `test_e2e_payment_apk_to_web.yaml`

## 3. Rules When Modifying Compose UI
- Preserve existing accessibility labels, visible button text, or `testTag` identifiers targeted by `.maestro/*.yaml`.
- When introducing new user flows (e.g., invoice-wise Before/After-Tax discount toggles or credit note returns), add assertions to the relevant `.maestro/*.yaml` flow rather than creating fragile one-off test harnesses.
- Keep `check_play_policy.sh` green (no prohibited permissions, cleartext URLs in release, or restricted SDKs).
