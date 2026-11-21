package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.MenuOpen: ImageVector
    get() {
        if (_MenuOpen != null) {
            return _MenuOpen!!
        }
        _MenuOpen =
            ImageVector.Builder(
                    name = "Outlined.MenuOpen",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(3f, 18f)
                        lineTo(3f, 16f)
                        lineTo(16f, 16f)
                        verticalLineToRelative(2f)
                        lineTo(3f, 18f)
                        close()
                        moveTo(19.6f, 17f)
                        lineToRelative(-5f, -5f)
                        lineToRelative(5f, -5f)
                        lineTo(21f, 8.4f)
                        lineTo(17.4f, 12f)
                        lineTo(21f, 15.6f)
                        lineTo(19.6f, 17f)
                        close()
                        moveTo(3f, 13f)
                        lineTo(3f, 11f)
                        lineTo(13f, 11f)
                        verticalLineToRelative(2f)
                        lineTo(3f, 13f)
                        close()
                        moveTo(3f, 8f)
                        lineTo(3f, 6f)
                        lineTo(16f, 6f)
                        lineTo(16f, 8f)
                        lineTo(3f, 8f)
                        close()
                    }
                }
                .build()

        return _MenuOpen!!
    }

@Suppress("ObjectPropertyName") private var _MenuOpen: ImageVector? = null
