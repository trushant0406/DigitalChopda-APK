package com.digitalchopda.shared

expect fun getPlatformName(): String

expect fun currentEpochMillis(): Long

expect fun generateUuid(): String

interface SecureKeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
    fun clear()
}

interface BiometricAuthenticator {
    fun isAvailable(): Boolean
    fun authenticate(title: String, subtitle: String, onResult: (Boolean) -> Unit)
}

interface UpiLauncher {
    fun launchUpi(upiUri: String): Boolean
}

interface ShareLauncher {
    fun shareText(text: String, title: String = "Share")
    fun shareFile(filePath: String, mimeType: String, title: String = "Share")
}
