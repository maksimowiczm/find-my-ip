package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Menu: ImageVector
    get() {
        if (_Menu != null) {
            return _Menu!!
        }
        _Menu =
            ImageVector.Builder(
                    name = "Outlined.Menu",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(3f, 18f)
                        lineTo(3f, 16f)
                        lineTo(21f, 16f)
                        verticalLineToRelative(2f)
                        lineTo(3f, 18f)
                        close()
                        moveTo(3f, 13f)
                        lineTo(3f, 11f)
                        lineTo(21f, 11f)
                        verticalLineToRelative(2f)
                        lineTo(3f, 13f)
                        close()
                        moveTo(3f, 8f)
                        lineTo(3f, 6f)
                        lineTo(21f, 6f)
                        lineTo(21f, 8f)
                        lineTo(3f, 8f)
                        close()
                    }
                }
                .build()

        return _Menu!!
    }

@Suppress("ObjectPropertyName") private var _Menu: ImageVector? = null
