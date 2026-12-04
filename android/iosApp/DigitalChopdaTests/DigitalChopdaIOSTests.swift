import XCTest
import DigitalChopdaShared
@testable import DigitalChopda

final class DigitalChopdaIOSTests: XCTestCase {
    func testSharedMainViewControllerMountsCleanly() {
        let vc = MainViewControllerKt.MainViewController()
        XCTAssertNotNil(vc)
        _ = vc.view
        XCTAssertNotNil(vc.view)
    }

    func testSharedPlatformAndProdUrlDefaults() {
        XCTAssertFalse(Platform_iosKt.getPlatformName().isEmpty)
        XCTAssertEqual(ChopdaHttpClient.shared.DEFAULT_PROD_BASE_URL, "https://app.digitalchopda.in/api/")
        XCTAssertEqual(ChopdaHttpClient.shared.HEADER_TENANT_BUSINESS_ID, "X-Business-Id")
    }

    func testFullContainerRoomDatabaseAndNativePdfParityOnIOS() {
        let errors = Platform_iosKt.runIosFullParitySelfTest()
        XCTAssertTrue(errors.isEmpty, "iOS KMP self-test failures: \(errors.joined(separator: "; "))")
    }

    func testEphemeralPdfCacheWriteAndClearOnIOS() {
        let storage = IosPdfScratchStorage()
        let fakePdf = "%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\n" + String(repeating: " ", count: 64)
        let bytes = Array(fakePdf.utf8).map { Int8(bitPattern: $0) }
        let kotlinBytes = KotlinByteArray(size: Int32(bytes.count))
        for (idx, b) in bytes.enumerated() {
            kotlinBytes.set(index: Int32(idx), value: b)
        }
        let path = storage.writeTempPdf(subDir: "invoices", filename: "test_ios.pdf", bytes: kotlinBytes)
        XCTAssertNotNil(path)
        XCTAssertTrue(path!.contains("/Caches/pdf_cache/invoices/"))
        XCTAssertTrue(FileManager.default.fileExists(atPath: path!))
        storage.clearAllPdfs()
        XCTAssertFalse(FileManager.default.fileExists(atPath: path!))
    }
}
