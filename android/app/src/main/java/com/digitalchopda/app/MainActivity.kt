package com.digitalchopda.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.digitalchopda.shared.ui.DigitalChopdaRootApp
import java.lang.ref.WeakReference

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidActivityHolder.currentActivity = WeakReference(this)
        enableEdgeToEdge()

        val app = application as DigitalChopdaApplication
        val sharedContainer = app.sharedContainer

        setContent {
            DigitalChopdaRootApp(container = sharedContainer)
        }
    }

    override fun onResume() {
        super.onResume()
        AndroidActivityHolder.currentActivity = WeakReference(this)
    }
}
