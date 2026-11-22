package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.ArrowDropDown: ImageVector
    get() {
        if (_ArrowDropDown != null) {
            return _ArrowDropDown!!
        }
        _ArrowDropDown =
            ImageVector.Builder(
                    name = "Outlined.ArrowDropDown",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(12f, 15f)
                        lineTo(7f, 10f)
                        horizontalLineTo(17f)
                        lineToRelative(-5f, 5f)
                        close()
                    }
                }
                .build()

        return _ArrowDropDown!!
    }

@Suppress("ObjectPropertyName") private var _ArrowDropDown: ImageVector? = null
