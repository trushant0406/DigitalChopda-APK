---
name: android-offline-sync-engine
description: Guides offline-first Android architecture with Room SQLite, WorkManager background synchronization, client-side UUID idempotency keys, outbox mutation queue, atomic @Transaction rollback, and conflict resolution for resilient enterprise mobile apps.
---

# Android Offline-First & Outbox Sync Engine Playbook

This skill establishes the architectural blueprint for resilient, offline-first transaction processing and background database synchronization in DigitalChopda.

---

## 1. The Core Philosophy ("Field Carbon Book" Analogy)
When an agent or merchant travels without internet:
1. They issue an invoice from their physical **Carbon-Copy Receipt Book** (Room SQLite).
2. The transaction is instantly marked done locally, stock decremented, and party balance updated.
3. A carbon copy is slipped into the **Outbox Pouch** (`outbox_sync_queue`).
4. Once the truck rolls back into internet range, the dispatcher (`WorkManager` / `SyncEngine`) transmits each carbon slip one-by-one to headquarters (PostgreSQL backend).
5. If the server already received that carbon slip earlier, it recognizes the slip number (`idempotencyKey`) and returns the existing record without duplicating money or stock.

---

## 2. Mandatory Architectural Invariants

### Invariant 1: Single Source of Truth (SSOT)
- ViewModels and UI Composables **MUST NEVER** observe Retrofit network responses directly.
- The UI observes Room SQLite `Flow<List<T>>` exclusively.
- Network sync operations write into Room first; Room emits updates to the UI automatically.

```text
[Network (Retrofit)] ──> [SyncEngine] ──> [Room SQLite Database] ──> [ViewModel StateFlow] ──> [Compose UI]
```

### Invariant 2: Client-Side UUID Idempotency Keys
Every newly created local entity (`InvoiceEntity`, `PaymentEntity`, `CreditNoteEntity`, `CustomerEntity`) **MUST** generate a unique client reference:
```kotlin
val clientReferenceId: String = java.util.UUID.randomUUID().toString()
val idempotencyKey: String = java.util.UUID.randomUUID().toString()
```
- In the backend PostgreSQL tables, `client_reference_id` or `idempotency_key` is backed by a `UNIQUE` index.
- If an offline sync request times out and retries 5 times, the backend recognizes the idempotency key and treats retries safely as `200 OK` (no duplicate inserts).

### Invariant 3: Dual ID Tracking (Local SQLite vs Backend PostgreSQL)
- **Local SQLite ID** (`id: Long`): Auto-increment primary key used strictly on the device for local Room relations and foreign keys.
- **Server ID** (`serverOrderId: Long?`, `serverContactId: Long?`, `serverCreditNoteId: Long?`): Nullable PostgreSQL primary key.
- **Rule**: When calling backend REST endpoints (e.g., `/api/orders/:id/pdf` or `/api/credit/customers/:id/statement/pdf`), the client **MUST** resolve the server ID first. If null, trigger immediate sync or fall back gracefully to local client-side offline generation.

### Invariant 4: Atomic Multi-Table Room Transactions
Whenever an offline transaction modifies multiple tables (e.g., Creating an Invoice decrements Product stock, increases Party debit balance, and enqueues an Outbox record), all operations **MUST** be enclosed inside a single Room `@Transaction` block:
```kotlin
@Transaction
suspend fun createInvoiceWithLedgerAndOutbox(
    invoice: InvoiceEntity,
    customer: CustomerEntity,
    outbox: OutboxEntity
) {
    insertInvoice(invoice)
    updateCustomerBalance(customer.id, customer.balance + invoice.grandTotal)
    enqueueOutbox(outbox)
}
```
If anything crashes mid-way, Room rolls back the entire batch, guaranteeing zero database corruption.

### Invariant 5: WorkManager Exponential Backoff
Background sync workers (`SyncWorker`) must be registered with network constraints and exponential retry backoff:
```kotlin
val constraints = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .build()

val syncWork = OneTimeWorkRequestBuilder<SyncWorker>()
    .setConstraints(constraints)
    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
    .build()

WorkManager.getInstance(context).enqueueUniqueWork(
    "digitalchopda_outbox_sync",
    ExistingWorkPolicy.KEEP,
    syncWork
)
```
