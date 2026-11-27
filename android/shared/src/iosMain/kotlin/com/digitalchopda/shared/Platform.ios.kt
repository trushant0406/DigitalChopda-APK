package com.digitalchopda.shared

import platform.Foundation.NSDate
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSURL
import platform.Foundation.timeIntervalSince1970
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIDevice
import kotlinx.cinterop.ExperimentalForeignApi

actual fun getPlatformName(): String =
    "${UIDevice.currentDevice.systemName()} ${UIDevice.currentDevice.systemVersion}"

actual fun currentEpochMillis(): Long =
    (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun generateUuid(): String = NSUUID().UUIDString

class IosSecureKeyValueStore : SecureKeyValueStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }

    override fun clear() {
        val domain = platform.Foundation.NSBundle.mainBundle.bundleIdentifier ?: return
        defaults.removePersistentDomainForName(domain)
    }
}

@OptIn(ExperimentalForeignApi::class)
class IosBiometricAuthenticator : BiometricAuthenticator {
    override fun isAvailable(): Boolean {
        val context = LAContext()
        return context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, error = null)
    }

    override fun authenticate(title: String, subtitle: String, onResult: (Boolean) -> Unit) {
        val context = LAContext()
        context.evaluatePolicy(
            policy = LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            localizedReason = subtitle.ifBlank { title }
        ) { success, _ ->
            onResult(success)
        }
    }
}

class IosUpiLauncher : UpiLauncher {
    override fun launchUpi(upiUri: String): Boolean {
        val url = NSURL.URLWithString(upiUri) ?: return false
        return if (UIApplication.sharedApplication.canOpenURL(url)) {
            UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
            true
        } else {
            false
        }
    }
}

class IosShareLauncher : ShareLauncher {
    override fun shareText(text: String, title: String) {
        val rootVC = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
        val activityVC = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        rootVC.presentViewController(activityVC, animated = true, completion = null)
    }

    override fun shareFile(filePath: String, mimeType: String, title: String) {
        val rootVC = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
        val fileUrl = NSURL.fileURLWithPath(filePath)
        val activityVC = UIActivityViewController(activityItems = listOf(fileUrl), applicationActivities = null)
        rootVC.presentViewController(activityVC, animated = true, completion = null)
    }
}
