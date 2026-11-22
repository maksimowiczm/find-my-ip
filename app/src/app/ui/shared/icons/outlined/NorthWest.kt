package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.NorthWest: ImageVector
    get() {
        if (_NorthWest != null) {
            return _NorthWest!!
        }
        _NorthWest =
            ImageVector.Builder(
                    name = "Outlined.NorthWest",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(18.6f, 20f)
                        lineTo(7f, 8.4f)
                        verticalLineTo(15f)
                        horizontalLineTo(5f)
                        verticalLineTo(5f)
                        horizontalLineTo(15f)
                        verticalLineTo(7f)
                        horizontalLineTo(8.4f)
                        lineTo(20f, 18.6f)
                        lineTo(18.6f, 20f)
                        close()
                    }
                }
                .build()

        return _NorthWest!!
    }

@Suppress("ObjectPropertyName") private var _NorthWest: ImageVector? = null
