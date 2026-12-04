import AVFoundation
import ContactsUI
import CoreImage
import Foundation
import UIKit
import DigitalChopdaShared

/// Registers pure Swift iOS native hardware bridges onto `IosNativeHooks` in `:shared`.
enum IosNativeBridge {
    private static let synthesizer = AVSpeechSynthesizer()
    private static var activeContactDelegate: ContactPickerCoordinator?

    static func installHooks() {
        IosNativeHooks.shared.renderQrPngData = { text in
            guard let filter = CIFilter(name: "CIQRCodeGenerator"),
                  let msgData = text.data(using: .utf8) else { return nil }
            filter.setValue(msgData, forKey: "inputMessage")
            filter.setValue("M", forKey: "inputCorrectionLevel")
            guard let ciImage = filter.outputImage else { return nil }
            let scaled = ciImage.transformed(by: CGAffineTransform(scaleX: 10, y: 10))
            return UIImage(ciImage: scaled).pngData()
        }

        IosNativeHooks.shared.speakAnnouncement = { text in
            DispatchQueue.main.async {
                let utterance = AVSpeechUtterance(string: text)
                utterance.voice = AVSpeechSynthesisVoice(language: "en-IN") ?? AVSpeechSynthesisVoice(language: "en-US")
                utterance.rate = AVSpeechUtteranceDefaultSpeechRate * 0.95
                if synthesizer.isSpeaking {
                    synthesizer.stopSpeaking(at: .immediate)
                }
                synthesizer.speak(utterance)
            }
        }

        IosNativeHooks.shared.launchBarcodeScanner = { onResult, onUnavailableOrCancel in
            DispatchQueue.main.async {
                guard AVCaptureDevice.default(for: .video) != nil,
                      let topVC = findTopViewController() else {
                    onUnavailableOrCancel()
                    return
                }
                let scannerVC = BarcodeScannerViewController(
                    onScanned: { code in onResult(code) },
                    onCancel: { onUnavailableOrCancel() }
                )
                scannerVC.modalPresentationStyle = .fullScreen
                topVC.present(scannerVC, animated: true)
            }
        }

        IosNativeHooks.shared.pickContact = { onPicked in
            DispatchQueue.main.async {
                guard let topVC = findTopViewController() else { return }
                let picker = CNContactPickerViewController()
                let coordinator = ContactPickerCoordinator { name, phone in
                    activeContactDelegate = nil
                    onPicked(name, phone)
                } onCancel: {
                    activeContactDelegate = nil
                }
                activeContactDelegate = coordinator
                picker.delegate = coordinator
                topVC.present(picker, animated: true)
            }
        }
    }

    private static func findTopViewController() -> UIViewController? {
        let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
        let keyWindow = scenes.flatMap { $0.windows }.first { $0.isKeyWindow } ?? scenes.first?.windows.first
        var top = keyWindow?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}

private final class ContactPickerCoordinator: NSObject, CNContactPickerDelegate {
    private let onPicked: (String, String) -> Void
    private let onCancel: () -> Void

    init(onPicked: @escaping (String, String) -> Void, onCancel: @escaping () -> Void) {
        self.onPicked = onPicked
        self.onCancel = onCancel
    }

    func contactPicker(_ picker: CNContactPickerViewController, didSelect contact: CNContact) {
        let fullName = [contact.givenName, contact.familyName]
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
            .joined(separator: " ")
        let rawPhone = contact.phoneNumbers.first?.value.stringValue ?? ""
        let digits = rawPhone.filter { $0.isNumber || $0 == "+" }
        onPicked(fullName.isEmpty ? digits : fullName, digits)
    }

    func contactPickerDidCancel(_ picker: CNContactPickerViewController) {
        onCancel()
    }
}

private final class BarcodeScannerViewController: UIViewController, AVCaptureMetadataOutputObjectsDelegate {
    private let onScanned: (String) -> Void
    private let onCancel: () -> Void
    private var captureSession: AVCaptureSession?
    private var previewLayer: AVCaptureVideoPreviewLayer?
    private var didEmit = false

    init(onScanned: @escaping (String) -> Void, onCancel: @escaping () -> Void) {
        self.onScanned = onScanned
        self.onCancel = onCancel
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black

        let session = AVCaptureSession()
        guard let device = AVCaptureDevice.default(for: .video),
              let input = try? AVCaptureDeviceInput(device: device),
              session.canAddInput(input) else {
            dismiss(animated: true) { self.onCancel() }
            return
        }
        session.addInput(input)

        let output = AVCaptureMetadataOutput()
        guard session.canAddOutput(output) else {
            dismiss(animated: true) { self.onCancel() }
            return
        }
        session.addOutput(output)
        output.setMetadataObjectsDelegate(self, queue: DispatchQueue.main)
        output.metadataObjectTypes = [.ean13, .ean8, .upce, .code128, .code39, .code93, .qr, .pdf417]

        let preview = AVCaptureVideoPreviewLayer(session: session)
        preview.frame = view.layer.bounds
        preview.videoGravity = .resizeAspectFill
        view.layer.addSublayer(preview)
        self.previewLayer = preview
        self.captureSession = session

        let closeBtn = UIButton(type: .system)
        closeBtn.setTitle("Cancel", for: .normal)
        closeBtn.setTitleColor(.white, for: .normal)
        closeBtn.titleLabel?.font = .boldSystemFont(ofSize: 16)
        closeBtn.backgroundColor = UIColor.black.withAlphaComponent(0.6)
        closeBtn.layer.cornerRadius = 10
        closeBtn.translatesAutoresizingMaskIntoConstraints = false
        closeBtn.addTarget(self, action: #selector(handleClose), for: .touchUpInside)
        view.addSubview(closeBtn)
        NSLayoutConstraint.activate([
            closeBtn.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 16),
            closeBtn.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -20),
            closeBtn.widthAnchor.constraint(greaterThanOrEqualToConstant: 84),
            closeBtn.heightAnchor.constraint(equalToConstant: 40)
        ])

        DispatchQueue.global(qos: .userInitiated).async {
            session.startRunning()
        }
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        previewLayer?.frame = view.layer.bounds
    }

    @objc private func handleClose() {
        captureSession?.stopRunning()
        dismiss(animated: true) { self.onCancel() }
    }

    func metadataOutput(
        _ output: AVCaptureMetadataOutput,
        didOutput metadataObjects: [AVMetadataObject],
        from connection: AVCaptureConnection
    ) {
        guard !didEmit,
              let readable = metadataObjects.first as? AVMetadataMachineReadableCodeObject,
              let value = readable.stringValue?.trimmingCharacters(in: .whitespacesAndNewlines),
              !value.isEmpty else { return }
        didEmit = true
        captureSession?.stopRunning()
        dismiss(animated: true) {
            self.onScanned(value)
        }
    }
}
