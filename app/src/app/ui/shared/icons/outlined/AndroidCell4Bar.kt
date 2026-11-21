package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.AndroidCell4Bar: ImageVector
    get() {
        if (_AndroidCell4Bar != null) {
            return _AndroidCell4Bar!!
        }
        _AndroidCell4Bar =
            ImageVector.Builder(
                    name = "Outlined.AndroidCell4Bar",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(1.5f, 20f)
                        lineTo(1.5f, 12f)
                        horizontalLineToRelative(3f)
                        verticalLineToRelative(8f)
                        horizontalLineToRelative(-3f)
                        close()
                        moveTo(7.5f, 20f)
                        lineTo(7.5f, 9.5f)
                        horizontalLineToRelative(3f)
                        lineTo(10.5f, 20f)
                        horizontalLineToRelative(-3f)
                        close()
                        moveTo(13.5f, 20f)
                        lineTo(13.5f, 7f)
                        horizontalLineToRelative(3f)
                        lineTo(16.5f, 20f)
                        horizontalLineToRelative(-3f)
                        close()
                        moveTo(19.5f, 20f)
                        lineTo(19.5f, 4f)
                        horizontalLineToRelative(3f)
                        lineTo(22.5f, 20f)
                        horizontalLineToRelative(-3f)
                        close()
                    }
                }
                .build()

        return _AndroidCell4Bar!!
    }

@Suppress("ObjectPropertyName") private var _AndroidCell4Bar: ImageVector? = null
