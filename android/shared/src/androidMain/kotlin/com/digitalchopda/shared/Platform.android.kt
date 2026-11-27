package com.digitalchopda.shared

import java.util.UUID

actual fun getPlatformName(): String = "Android"

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun generateUuid(): String = UUID.randomUUID().toString()
