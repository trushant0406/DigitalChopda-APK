# DigitalChopda Android — Golden Maestro E2E Flows

Run all 5 golden journeys on a connected device or emulator (with an active QA session):

```bash
maestro test maestro/
```

Flows:
1. `01_cold_launch_and_dashboard.yaml` — Cold launch, bottom nav, Receivables/Payables KPIs
2. `02_party_khata_and_search.yaml` — Party tab, Udhar/Jama summary cards
3. `03_add_product_tax_inclusive.yaml` — Products tab → Add Product → verifies `"Prices include GST"` toggle (`BUG-P1-05`)
4. `04_billing_invoice_detail_backstack.yaml` — Billing → Tax Invoices → Invoice Detail → double Back integrity
5. `05_offline_resilience_smoke.yaml` — Airplane mode kill/relaunch → cached Room dashboard → online restore

Combine with pure-JVM / unit tests:
```bash
./gradlew :shared:testDebugUnitTest :app:testPlayStoreDebugUnitTest :app:testDirectApkDebugUnitTest --no-daemon
```
