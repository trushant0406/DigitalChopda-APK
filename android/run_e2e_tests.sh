#!/usr/bin/env bash
set -e

export PATH="$HOME/.maestro/bin:$PATH"

PLATFORM="android"
DO_BUILD=false
while [[ $# -gt 0 ]]; do
  case "$1" in
    --ios) PLATFORM="ios"; shift ;;
    --android) PLATFORM="android"; shift ;;
    --build) DO_BUILD=true; shift ;;
    --device) DEVICE="$2"; shift 2 ;;
    *) shift ;;
  esac
done

echo "=========================================================="
echo " 🚀 DigitalChopda Unified E2E Engine (Maestro | $PLATFORM)"
echo "=========================================================="

if ! command -v maestro &> /dev/null; then
    echo "❌ Maestro CLI not found."
    exit 1
fi
echo "✓ Maestro CLI: $(maestro --version)"

DEVICE_FLAG=""
if [ "$PLATFORM" == "ios" ]; then
    SIM_UDID="${DEVICE:-$(xcrun simctl list devices booted 2>/dev/null | grep -oE '[0-9A-F-]{36}' | head -n 1)}"
    if [ -z "$SIM_UDID" ]; then
        echo "⚠️ No booted iOS Simulator found."
        exit 1
    fi
    DEVICE_FLAG="--device $SIM_UDID"
    echo "🍎 Targeting iOS Simulator: $SIM_UDID"
    if [ "$DO_BUILD" == "true" ]; then
        ./gradlew :shared:assembleDigitalChopdaSharedDebugXCFramework
    fi
else
    DEVICES=$(adb devices | grep -v "List" | grep "device" | awk '{print $1}')
    if [ -z "$DEVICES" ]; then
        echo "⚠️ No ADB devices detected."
        exit 1
    fi
    [ -n "$DEVICE" ] && DEVICE_FLAG="--device $DEVICE"
    if [ "$DO_BUILD" == "true" ]; then
        ./gradlew assembleDebug
    fi
fi

for FLOW in \
  01_login_flow.yaml \
  02_add_customer_flow.yaml \
  03_record_transaction_flow.yaml \
  04_billing_and_itemized_detail_flow.yaml \
  05_party_new_bill_preselect_flow.yaml \
  06_product_creation_and_search_flow.yaml \
  07_pos_fast_cart_and_stepper_flow.yaml \
  08_sync_transparency_and_soundbox_flow.yaml \
  09_statement_download_flow.yaml; do
    echo ""
    echo "▶ Running $FLOW ($PLATFORM)..."
    maestro test $DEVICE_FLAG ".maestro/$FLOW"
done

mkdir -p .maestro/screenshots
cp -f $(find "$HOME/.maestro/tests" -name "*.png" -mmin -10 2>/dev/null) .maestro/screenshots/ 2>/dev/null || true

echo ""
echo "🎉 ALL 9 UNIFIED E2E FLOWS COMPLETED ($PLATFORM)!"
