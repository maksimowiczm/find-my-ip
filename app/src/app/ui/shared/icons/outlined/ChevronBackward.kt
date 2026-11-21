package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.ChevronBackward: ImageVector
    get() {
        if (_ChevronBackward != null) {
            return _ChevronBackward!!
        }
        _ChevronBackward =
            ImageVector.Builder(
                    name = "Outlined.ChevronBackward",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(14f, 18f)
                        lineTo(8f, 12f)
                        lineToRelative(6f, -6f)
                        lineToRelative(1.4f, 1.4f)
                        lineTo(10.8f, 12f)
                        lineToRelative(4.6f, 4.6f)
                        lineTo(14f, 18f)
                        close()
                    }
                }
                .build()

        return _ChevronBackward!!
    }

@Suppress("ObjectPropertyName") private var _ChevronBackward: ImageVector? = null
