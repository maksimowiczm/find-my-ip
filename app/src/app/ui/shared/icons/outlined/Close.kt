package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Close: ImageVector
    get() {
        if (_Close != null) {
            return _Close!!
        }
        _Close =
            ImageVector.Builder(
                    name = "Outlined.Close",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(6.4f, 19f)
                        lineTo(5f, 17.6f)
                        lineTo(10.6f, 12f)
                        lineTo(5f, 6.4f)
                        lineTo(6.4f, 5f)
                        lineTo(12f, 10.6f)
                        lineTo(17.6f, 5f)
                        lineTo(19f, 6.4f)
                        lineTo(13.4f, 12f)
                        lineTo(19f, 17.6f)
                        lineTo(17.6f, 19f)
                        lineTo(12f, 13.4f)
                        lineTo(6.4f, 19f)
                        close()
                    }
                }
                .build()

        return _Close!!
    }

@Suppress("ObjectPropertyName") private var _Close: ImageVector? = null
