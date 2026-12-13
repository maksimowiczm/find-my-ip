package com.maksimowiczm.core.compose.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.KeyboardArrowUp: ImageVector
    get() {
        if (_KeyboardArrowUp != null) {
            return _KeyboardArrowUp!!
        }
        _KeyboardArrowUp =
            ImageVector.Builder(
                    name = "Outlined.KeyboardArrowUp",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(12f, 10.8f)
                        lineTo(7.4f, 15.4f)
                        lineTo(6f, 14f)
                        lineToRelative(6f, -6f)
                        lineToRelative(6f, 6f)
                        lineToRelative(-1.4f, 1.4f)
                        lineTo(12f, 10.8f)
                        close()
                    }
                }
                .build()

        return _KeyboardArrowUp!!
    }

@Suppress("ObjectPropertyName") private var _KeyboardArrowUp: ImageVector? = null
