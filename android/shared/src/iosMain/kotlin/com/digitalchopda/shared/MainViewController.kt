package com.digitalchopda.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import com.digitalchopda.shared.ui.DigitalChopdaSharedApp
import platform.UIKit.UIViewController

@Composable
fun DigitalChopdaSharedRoot() {
    val store = remember { IosSecureKeyValueStore() }
    val pdfStorage = remember { IosPdfScratchStorage() }
    val shareLauncher = remember { IosShareLauncher() }
    DigitalChopdaSharedApp(
        keyValueStore = store,
        pdfStorage = pdfStorage,
        shareLauncher = shareLauncher
    )
}

fun MainViewController(): UIViewController = ComposeUIViewController {
    DigitalChopdaSharedRoot()
}
