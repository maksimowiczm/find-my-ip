package com.maksimowiczm.core.compose.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Bluetooth: ImageVector
    get() {
        if (_Bluetooth != null) {
            return _Bluetooth!!
        }
        _Bluetooth =
            ImageVector.Builder(
                    name = "Outlined.Bluetooth",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(11f, 22f)
                        lineTo(11f, 14.4f)
                        lineTo(6.4f, 19f)
                        lineTo(5f, 17.6f)
                        lineTo(10.6f, 12f)
                        lineTo(5f, 6.4f)
                        lineTo(6.4f, 5f)
                        lineTo(11f, 9.6f)
                        lineTo(11f, 2f)
                        horizontalLineToRelative(1f)
                        lineToRelative(5.7f, 5.7f)
                        lineTo(13.4f, 12f)
                        lineToRelative(4.3f, 4.3f)
                        lineTo(12f, 22f)
                        lineTo(11f, 22f)
                        close()
                        moveTo(13f, 9.6f)
                        lineToRelative(1.9f, -1.9f)
                        lineTo(13f, 5.85f)
                        lineTo(13f, 9.6f)
                        close()
                        moveTo(13f, 18.15f)
                        lineToRelative(1.9f, -1.85f)
                        lineTo(13f, 14.4f)
                        verticalLineToRelative(3.75f)
                        close()
                    }
                }
                .build()

        return _Bluetooth!!
    }

@Suppress("ObjectPropertyName") private var _Bluetooth: ImageVector? = null
