package com.pbwa.app

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pbwa.app.platform.PlatformBridge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#4A1420")),
            navigationBarStyle = SystemBarStyle.light(
                Color.parseColor("#FBF7F7"),
                Color.parseColor("#FBF7F7")
            )
        )
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Prevent system Dark Mode / OEM Force Dark from altering the PBWA heritage palette
            window.decorView.isForceDarkAllowed = false
            window.isNavigationBarContrastEnforced = false
        }
        PlatformBridge.init(this)

        setContent {
            App()
        }
    }
}
