package com.maksimowiczm.findmyip.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.maksimowiczm.core.compose.utility.DateFormatterImpl
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val config = FindMyIpConfig()
        val dateFormatter = DateFormatterImpl(this)

        setContent {
            FindMyIpApp(
                config = config,
                dateFormatter = dateFormatter,
            )
        }
    }
}
