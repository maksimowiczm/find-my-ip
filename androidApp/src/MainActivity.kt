package com.maksimowiczm.findmyip.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import com.maksimowiczm.findmyip.app.ui.FindMyIpApp
import com.maksimowiczm.findmyip.app.ui.shared.utility.DateFormatterImpl
import com.maksimowiczm.findmyip.app.ui.shared.utility.LocalDateFormatter

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val dateFormatter = DateFormatterImpl(this)

        setContent {
            CompositionLocalProvider(LocalDateFormatter provides dateFormatter) { FindMyIpApp() }
        }
    }
}
