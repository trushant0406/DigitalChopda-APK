#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SCAN_DIRS=(
  "$ROOT_DIR/shared/src/commonMain"
  "$ROOT_DIR/shared/src/androidMain"
  "$ROOT_DIR/app/src/main"
)
if [[ -d "$ROOT_DIR/app/src/playStore" ]]; then
  SCAN_DIRS+=("$ROOT_DIR/app/src/playStore")
fi

FAIL=0

report_fail() {
  echo "[PLAY POLICY VIOLATION] $1" >&2
  FAIL=1
}

echo "Running DigitalChopda Play Store Policy & Compliance Audit..."

# 1. Forbidden subscription payment / upgrade CTAs & hardcodes
FORBIDDEN_PATTERNS=(
  "SubscriptionUpgradeSheet"
  "chopda@icici"
  "9510099905"
  "\+18% GST"
  "UPGRADE TO "
  "Renew Plan Now"
  "Upgrade / View Plans"
  "Choose Starter Pro"
  "Choose Growth Pro"
  "Choose Multi-Firm"
  "ACTIVATE VIA WHATSAPP"
)

for pat in "${FORBIDDEN_PATTERNS[@]}"; do
  MATCHES="$(grep -rnE "$pat" "${SCAN_DIRS[@]}" 2>/dev/null || true)"
  if [[ -n "$MATCHES" ]]; then
    report_fail "Forbidden subscription/payment pattern '$pat' found:
$MATCHES"
  fi
done

# 2. Forbidden price literals or currency symbol inside subscription UI files
SUB_FILES=(
  "$ROOT_DIR/shared/src/commonMain/kotlin/com/digitalchopda/shared/core/designsystem/SubscriptionComponents.kt"
  "$ROOT_DIR/shared/src/commonMain/kotlin/com/digitalchopda/shared/core/designsystem/PlanFeatureLockedDialog.kt"
  "$ROOT_DIR/app/src/main/java/com/digitalchopda/app/core/designsystem/SubscriptionComponents.kt"
  "$ROOT_DIR/app/src/main/java/com/digitalchopda/app/core/designsystem/PlanFeatureLockedDialog.kt"
)
for f in "${SUB_FILES[@]}"; do
  if [[ -f "$f" ]]; then
    PRICE_MATCHES="$(grep -nE "\b(199|499|999|1999|4999|9999)\b|₹" "$f" || true)"
    if [[ -n "$PRICE_MATCHES" ]]; then
      report_fail "Price/currency literal found in $f:
$PRICE_MATCHES"
    fi
  fi
done

# 3. upi://pay allowed ONLY in merchant-to-customer invoice files
UPI_ALLOWLIST="UpiPaymentUtils\.kt|ThermalPrinterManager\.kt|EscPosFormatter\.kt|WhatsAppDispatchDialog\.kt|InvoicePdfGenerator\.kt|UpiQrDialog\.kt"
UPI_MATCHES="$(grep -rn "upi://pay" "${SCAN_DIRS[@]}" 2>/dev/null | grep -vE "$UPI_ALLOWLIST" || true)"
if [[ -n "$UPI_MATCHES" ]]; then
  report_fail "Disallowed upi://pay outside merchant invoice allowlist:
$UPI_MATCHES"
fi

# 4. Self-updating APK download references in Play/main sources
APK_MATCHES="$(grep -rnE "DigitalChopda-release\.apk|/apk/DigitalChopda|\\.apk([\"'?]|$)" "${SCAN_DIRS[@]}" 2>/dev/null | grep -v "schemas.android.com/apk/res" || true)"
if [[ -n "$APK_MATCHES" ]]; then
  report_fail "APK download reference found in Play/main sources:
$APK_MATCHES"
fi

# 5. Main/PlayStore network security config must remain strictly HTTPS-only
MAIN_NSC="$ROOT_DIR/app/src/main/res/xml/network_security_config.xml"
if [[ -f "$MAIN_NSC" ]]; then
  if grep -qE 'cleartextTrafficPermitted="true"|13\.126\.177\.23' "$MAIN_NSC"; then
    report_fail "Main network_security_config.xml must not allow cleartext or legacy IP 13.126.177.23"
  fi
fi

# 6. Verify required Play Store URL, DPDP links, and account deletion endpoint exist in both :shared and :app
for req_file in \
  "$ROOT_DIR/shared/src/commonMain/kotlin/com/digitalchopda/shared/network/ChopdaApiService.kt" \
  "$ROOT_DIR/app/src/main/java/com/digitalchopda/app/core/network/DigitalChopdaApiService.kt"; do
  if ! grep -q "account/delete" "$req_file"; then
    report_fail "Missing account/delete endpoint in $req_file"
  fi
done

for req_file in \
  "$ROOT_DIR/shared/src/commonMain/kotlin/com/digitalchopda/shared/presentation/auth/LoginRegisterScreen.kt" \
  "$ROOT_DIR/app/src/main/java/com/digitalchopda/app/presentation/auth/LoginRegisterScreen.kt"; do
  if ! grep -q "dpdpConsentLabel" "$req_file"; then
    report_fail "Missing dpdpConsentLabel wiring in $req_file"
  fi
done

if [[ "$FAIL" -ne 0 ]]; then
  echo "Play Store Policy & Compliance Audit FAILED." >&2
  exit 1
fi

echo "PASS: Play Store Policy & Compliance Audit succeeded with 0 violations."
