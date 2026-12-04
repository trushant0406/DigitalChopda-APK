import SwiftUI

@main
struct iOSApp: App {
    init() {
        IosNativeBridge.installHooks()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
