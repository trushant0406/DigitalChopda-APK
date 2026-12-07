---
name: kmp-api-sync-contract
description: Enforces backend REST API, JSON DTO, GST/discount rounding, and Room v29 SQLite migration parity between DigitalChopda Node.js/PostgreSQL and KMP `:shared`. Activate when modifying `ApiModels.kt`, `ChopdaApiService.kt`, `ChopdaDatabase.kt`, `DomainUseCases.kt`, or `AppRepositories.kt`.
---

# KMP API, Discount Math & Room v29 Contract

Keep mobile `commonMain` 100% aligned with `/home/savan/Desktop/DigitalChopda/backend` (`92 PostgreSQL migrations`, `59 tables`).

## 1. JSON & Endpoint Parity
- **Dual-mounted routes:** Backend mounts routes under `/api/*` and `/v1/*`; check `@SerialName("snake_case")` on every DTO in `network/ApiModels.kt`.
- **Nullable guards:** Optional backend columns (including `discount_type`, `discount_mode`, `discount_value`, `discount_amount`, `is_discount_before_tax`) must remain nullable (`?`) with safe defaults so legacy payloads never crash `kotlinx.serialization`.
- **Idempotency:** All offline writes must attach a client UUID `idempotencyKey` and route cleanly through `POST /api/orders` or `POST /api/sync/push`.

## 2. GST, Rounding & Discount Mathematical Parity
Mirror `/home/savan/Desktop/DigitalChopda/backend/src/lib/taxEngine.js` in `CreateInvoiceUseCase.calculateTaxes(...)`:
- **Half-up `r2`:** Always round half-up to 2 decimal places (`floor(scaled + 0.5 + 1e-9) / 100.0`).
- **Per-line rounding & split:** Compute `lineTax = r2(effectiveTaxable * gstRate / 100.0)` and `lineCgst = r2(lineTax / 2.0)`, `lineSgst = r2(lineTax - lineCgst)` **per line item**, then sum (prevents ₹0.01 odd-paisa drift).
- **Entity vs Item discounts:**
  - `entity_level` Before-Tax prorates taxable lines by `1 - min(1, discountAmount / itemsSubtotal)` before GST and ignores stale per-item discounts.
  - `entity_level` After-Tax deducts discount from `itemsSubtotal + taxAmount` without reducing GST.
  - `item_level` deducts line discount before GST and zeroes header discount fields.

## 3. Room KMP Schema Rules (`ChopdaDatabase.kt`, v29)
- Never alter existing Room entities without bumping `version` and writing an explicit `MIGRATION_X_Y` in `ChopdaDatabase.kt`.
- Maintain 24 entities & 20 DAOs cleanly; run `:shared:testDebugUnitTest` (`SharedContractAndParityTest`) after every schema or math edit.
- `AuthRepository.logout()` must always clear all Room tables on `Dispatchers.IO` before clearing credentials.
