package com.maksimowiczm.findmyip.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import com.maksimowiczm.core.compose.extensions.copyText
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.features.crash.CrashReportScreen
import kotlinx.coroutines.launch

class CrashReportActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val message = intent.getStringExtra(EXTRA_CRASH_MESSAGE) ?: "Unknown crash"
        val config = FindMyIpConfig()

        setContent {
            val clipboard = LocalClipboard.current
            val uriHandler = LocalUriHandler.current
            val scope = rememberCoroutineScope()

            FindMyIpTheme {
                CrashReportScreen(
                    message = message,
                    onCopyAndSend = {
                        scope.launch {
                            clipboard.copyText("Crash report", message)
                            uriHandler.openUri(config.bugReportUri)
                        }
                    },
                )
            }
        }
    }

    companion object {
        const val EXTRA_CRASH_MESSAGE = "crash_message"
    }
}
