---
name: android-compose-performance
description: Enforces Jetpack Compose performance best practices, recomposition minimization, stability inference, LazyColumn keying, lifecycle-aware flow collection, and lambda-based state read deferral for Android apps.
---

# Android Jetpack Compose Performance & Recomposition Playbook

This skill establishes strict architectural and coding rules for building high-performance, jank-free (60/120 FPS) Jetpack Compose user interfaces in the DigitalChopda Android APK.

---

## 1. The Core Philosophy ("Engine & Wheels" Analogy)
Think of a truck driving on a highway:
- **Good Compose Code**: Only the wheels rotate; the engine and chassis remain stable.
- **Bad Compose Code**: Every time a pebble hits the tire, the entire truck disassembles and rebuilds itself mid-motion.

In Jetpack Compose, **Recomposition is not free**. Whenever state changes, Compose re-evaluates all composable functions that read that state. If written incorrectly, a single cursor blink or clock tick will recompose entire screens.

---

## 2. Mandatory Compose Invariants

### Invariant 1: Defer State Reads to Phase 2 (Layout) or Phase 3 (Draw)
Never read fast-changing states (e.g. scroll offsets, animations, dragging) during Phase 1 (Composition).
* **Anti-Pattern (Recomposes every pixel of scroll)**:
  ```kotlin
  val scrollState = rememberScrollState()
  Box(modifier = Modifier.offset(y = scrollState.value.dp)) // Phase 1 read!
  ```
* **Production Pattern (Phase 2 Layout/Draw read)**:
  ```kotlin
  val scrollState = rememberScrollState()
  Box(modifier = Modifier.offset { IntOffset(x = 0, y = scrollState.value) }) // Lambda deferred
  ```

### Invariant 2: Lifecycle-Aware StateFlow Collection
Never use standard `collectAsState()` in UI screens. It continues listening and executing when the app is in the background, leaking memory and draining battery.
* **Mandatory Rule**:
  ```kotlin
  // In screen composables:
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  ```

### Invariant 3: Stability & Immutability Guarantee
The Compose compiler can only skip recomposing a composable if all its parameters are **Stable**.
* Standard Kotlin `List<T>`, `Set<T>`, and `Map<T>` are treated as **Unstable** by default unless wrapped or marked immutable.
* Mark UI state holder models with `@Immutable` or `@Stable`:
  ```kotlin
  @Immutable
  data class PartyUiState(
      val customer: CustomerEntity,
      val entries: ImmutableList<PartyLedgerEntry>,
      val isLoading: Boolean = false
  )
  ```
* Or pass primitive IDs / Lambdas instead of large mutable collections:
  ```kotlin
  @Composable
  fun InvoiceRow(
      invoiceNumber: String,
      grandTotal: Double,
      status: String,
      onTap: () -> Unit
  )
  ```

### Invariant 4: Explicit Keys in Lazy Layouts
Every `LazyColumn`, `LazyRow`, and `LazyVerticalGrid` **MUST** provide a stable, unique key for each item.
* **Anti-Pattern (Recycles and animates all rows on every list update)**:
  ```kotlin
  items(invoices) { invoice -> InvoiceCard(invoice) }
  ```
* **Production Pattern (Only changed/moved items re-render)**:
  ```kotlin
  items(
      items = invoices,
      key = { invoice -> invoice.id } // Stable SQLite PK or UUID
  ) { invoice ->
      InvoiceCard(invoice = invoice)
  }
  ```

### Invariant 5: Remember Expensive Computations
Never perform filtering, sorting, or ledger balance calculations inside the body of a Composable function.
* **Anti-Pattern**:
  ```kotlin
  @Composable
  fun LedgerList(entries: List<PartyLedgerEntry>) {
      val filtered = entries.filter { it.debit > 0 }.sortedBy { it.date } // Runs every recomposition!
  }
  ```
* **Production Pattern**:
  Compute in the ViewModel via Coroutine `StateFlow` / `Flow.map`, or wrap in `remember(entries, filterCriteria)`:
  ```kotlin
  val filtered = remember(entries, filterCriteria) {
      entries.filter { it.debit > 0 }.sortedBy { it.date }
  }
  ```

---

## 3. Verification & Profiling
To verify zero-jank in the live app:
1. Turn on **Show layout bounds** and **Profile GPU rendering** in Android Developer Options.
2. Ensure frame render times stay strictly under **16.6ms** (60 FPS) and **8.3ms** (120 FPS).
