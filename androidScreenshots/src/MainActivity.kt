package com.maksimowiczm.findmyip.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.maksimowiczm.core.compose.utility.DateFormatterImpl

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val dateFormatter = DateFormatterImpl(this)
        setContent {
            PreviewPagerApp(
                dateFormatter = dateFormatter,
            )
        }
    }
}
