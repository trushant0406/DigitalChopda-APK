---
name: android-thermal-escpos-printer
description: Standardizes Bluetooth and USB thermal POS printing (58mm/80mm), raw ESC/POS byte command generation, raster monochrome dithering for logos/UPI QR codes, auto-cutter commands, and resilient Bluetooth SPP socket state machines for Android.
---

# Android Bluetooth & USB ESC/POS Thermal Printing Playbook

This skill standardizes thermal receipt printing across 58mm (2-inch / 32-column) and 80mm (3-inch / 48-column) Bluetooth and USB POS printers in DigitalChopda.

---

## 1. The Core Philosophy ("Telegraph Morse Code" Analogy)
Thermal printers do not understand HTML, PDFs, or Compose views. They speak a low-level byte dialect invented by Epson called **ESC/POS**.
Sending commands to a thermal printer is like sending Morse code telegrams:
- `0x1B 0x40`: Clear memory and wake up (Init).
- `0x1B 0x45 0x01`: Turn on Bold.
- `0x1D 0x56 0x41`: Feed paper 3 lines and fire the mechanical paper cutter.

If a single byte is misaligned or sent in the wrong encoding (e.g. UTF-8 multi-byte characters without Code Page selection), the printer will output garbled hieroglyphs (`ÃƒÂ...`).

---

## 2. Standard ESC/POS Commands Reference

| Command | Hex Bytes | Purpose |
| :--- | :--- | :--- |
| `INIT` | `1B 40` | Initialize printer hardware and clear print buffer |
| `ALIGN_LEFT` | `1B 61 00` | Left-justify text |
| `ALIGN_CENTER`| `1B 61 01` | Center text (used for store header & QR codes) |
| `ALIGN_RIGHT` | `1B 61 02` | Right-justify text |
| `BOLD_ON` | `1B 45 01` | Turn on bold text |
| `BOLD_OFF` | `1B 45 00` | Turn off bold text |
| `FEED_LINES(n)`| `1B 64 <n>` | Feed `n` lines of paper |
| `CUT_FULL` | `1D 56 41 00` | Feed 3 lines and trigger full automatic cutter |
| `CUT_PARTIAL` | `1D 56 42 00` | Feed 3 lines and trigger partial cut (leaves a tab) |

---

## 3. Formatting Rules for 58mm vs 80mm Receipts

### Column Widths
- **58mm Printer**: Exactly **32 characters** wide in standard Font A (12x24).
- **80mm Printer**: Exactly **48 characters** wide in standard Font A (12x24).

### Two-Column Splitter (Item / Price Alignment)
To print clean left-and-right justified lines without tabs:
```kotlin
fun formatTwoColumn(left: String, right: String, totalCols: Int = 32): String {
    val maxLeftLen = totalCols - right.length - 1
    val safeLeft = if (left.length > maxLeftLen) left.substring(0, maxLeftLen) else left
    val spaces = " ".repeat(totalCols - safeLeft.length - right.length)
    return safeLeft + spaces + right + "\n"
}
```

### Table Layout for Line Items
```text
--------------------------------
Item         Qty   Rate   Amount
--------------------------------
Cotton Shirt   2    500  1000.00
Denim Jeans    1   1200  1200.00
--------------------------------
Subtotal:                2200.00
CGST (9%):                198.00
SGST (9%):                198.00
Round Off:                  0.00
--------------------------------
GRAND TOTAL:            ₹2596.00
--------------------------------
```

---

## 4. Monochrome Raster Bitmap Printing (Logos & UPI QR Codes)
Thermal printheads can only print **black** or **white** (1 bit per pixel). Grayscale images must be converted using Floyd-Steinberg dithering:
1. Resize bitmap to max width:
   - 384 dots for 58mm.
   - 576 dots for 80mm.
2. Convert pixels to binary monochrome raster buffer using ESC/POS Raster command:
   `GS v 0 m xL xH yL yH [data...]` (`0x1D, 0x76, 0x30, 0x00, ...`)
3. Center-align before sending raster payload: `ALIGN_CENTER` ➔ `[Raster Bytes]` ➔ `FEED_LINES(2)`.

---

## 5. Bluetooth SPP State Machine Invariants
- **SPP UUID**: Standard Serial Port Profile UUID is `00001101-0000-1000-8000-00805F9B34FB`.
- **Background Execution**: Always execute Bluetooth socket connection and data streaming on an IO dispatcher (`Dispatchers.IO`).
- **Connection Timeout**: Always enforce a 5-second socket connection timeout; never hang the UI thread if the printer is powered off or out of range.
- **Resource Cleanup**: Always close `BluetoothSocket` and `OutputStream` in a `finally` block or use `.use { ... }`.
