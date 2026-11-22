package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Check: ImageVector
    get() {
        if (_Check != null) {
            return _Check!!
        }
        _Check =
            ImageVector.Builder(
                    name = "Outlined.Check",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(9.55f, 18f)
                        lineToRelative(-5.7f, -5.7f)
                        lineToRelative(1.43f, -1.42f)
                        lineToRelative(4.28f, 4.28f)
                        lineToRelative(9.18f, -9.18f)
                        lineTo(20.15f, 7.4f)
                        lineTo(9.55f, 18f)
                        close()
                    }
                }
                .build()

        return _Check!!
    }

@Suppress("ObjectPropertyName") private var _Check: ImageVector? = null
