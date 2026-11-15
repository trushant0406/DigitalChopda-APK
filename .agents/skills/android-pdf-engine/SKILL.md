---
name: android-pdf-engine
description: Enforces dual-pipeline Android PDF rendering and generation: backend Chromium/Puppeteer PDF streaming with proper Accept headers, and zero-black-background client-side Canvas vector drawing using Android PdfDocument with explicit ARGB_8888 white canvas initialization.
---

# Android Dual-Mode PDF Rendering & Generation Playbook

This skill establishes the production standard for viewing, generating, and sharing GST tax invoices, quotations, credit notes, and customer account statements in the DigitalChopda Android APK.

---

## 1. The Core Philosophy ("Laser Printer vs Field Stamp" Analogy)
In a business enterprise:
- **Online Mode (The Laser Printer)**: When internet is present, the app downloads the official backend Skia/Chromium-rendered PDF (`/api/orders/:id/pdf`). It features precision fonts, watermarks, dynamic UPI QR codes, and multi-tier GST tax grids identical to the Web Dashboard.
- **Offline Mode (The Field Stamp)**: When offline, the app switches dynamically to client-side vector drawing using Android's native `PdfDocument` and `Canvas`.

Both modes **MUST** produce an identical, crisp, pure white A4 paper document with zero transparent-background rendering bugs.

---

## 2. The Android `PdfRenderer` White Canvas Invariant (Crucial Bug Prevention)
Android's native `android.graphics.pdf.PdfRenderer` renders vector instructions onto a caller-provided `Bitmap`. By Android OS specification:
> "PdfRenderer does not clear the destination bitmap to white before drawing. Unpainted page areas remain whatever pixel values the bitmap was created with."

If you create an uninitialized `Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)`, all pixels start as `0x00000000` (pitch black). The document will display as a completely black page!

### Mandatory Rendering Pattern:
```kotlin
val bitmap = Bitmap.createBitmap(pageWidth, pageHeight, Bitmap.Config.ARGB_8888)
val canvas = Canvas(bitmap)
canvas.drawColor(Color.WHITE) // MUST paint pure white background first!
page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
```

---

## 3. Client-Side Offline `PdfDocument` Canvas Invariant
When drawing a client-side invoice, quotation, or receipt using `android.graphics.pdf.PdfDocument`:
1. **Dimensions**: Standard A4 at 72 DPI is **595 x 842 points**. Standard POS 80mm is **226 x dynamic height**.
2. **Paint White Background**: Always paint the page white before drawing text or tables:
   ```kotlin
   val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
   val page = document.startPage(pageInfo)
   val canvas = page.canvas
   canvas.drawColor(Color.WHITE) // Clear canvas to white
   ```
3. **Table Grids & Fonts**: Use `Typeface.create(Typeface.DEFAULT, Typeface.BOLD)` for table headers and right-align all currency amounts.

---

## 4. Retrofit & OkHttp Backend PDF Streaming Rules
1. **Accept Header Guard**:
   In `AuthHeaderInterceptor`, do NOT blindly overwrite `Accept: application/json`.
   ```kotlin
   val accept = original.header("Accept") ?: "application/json"
   builder.header("Accept", accept)
   ```
2. **Retrofit API Service**:
   Explicitly declare `@Headers("Accept: application/pdf")` and return `ResponseBody`:
   ```kotlin
   @Streaming
   @Headers("Accept: application/pdf")
   @GET("/api/orders/{id}/pdf")
   suspend fun getOrderPdf(@Path("id") orderId: Long): Response<ResponseBody>
   ```
3. **Stream directly to File**:
   Never buffer 80KB+ PDF bytes into a Kotlin memory string. Stream directly from `response.body()!!.byteStream()` to a cache file `File(context.cacheDir, "temp_doc.pdf")`.

---

## 5. Sharing via Android FileProvider
When dispatching a PDF via WhatsApp or email:
- Never pass `file://` URIs (violates Android Nougat+ `FileUriExposedException`).
- Always use `FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)`.
- Set `Intent.FLAG_GRANT_READ_URI_PERMISSION`.
