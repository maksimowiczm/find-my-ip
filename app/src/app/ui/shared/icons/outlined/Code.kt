package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Code: ImageVector
    get() {
        if (_Code != null) {
            return _Code!!
        }
        _Code =
            ImageVector.Builder(
                    name = "Outlined.Code",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(8f, 18f)
                        lineTo(2f, 12f)
                        lineTo(8f, 6f)
                        lineTo(9.43f, 7.43f)
                        lineToRelative(-4.6f, 4.6f)
                        lineTo(9.4f, 16.6f)
                        lineTo(8f, 18f)
                        close()
                        moveTo(16f, 18f)
                        lineToRelative(-1.42f, -1.43f)
                        lineToRelative(4.6f, -4.6f)
                        lineTo(14.6f, 7.4f)
                        lineTo(16f, 6f)
                        lineToRelative(6f, 6f)
                        lineToRelative(-6f, 6f)
                        close()
                    }
                }
                .build()

        return _Code!!
    }

@Suppress("ObjectPropertyName") private var _Code: ImageVector? = null
