package com.maksimowiczm.core.compose.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Delete: ImageVector
    get() {
        if (_Delete != null) {
            return _Delete!!
        }
        _Delete =
            ImageVector.Builder(
                    name = "Outlined.Delete",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(7f, 21f)
                        quadToRelative(-0.82f, 0f, -1.41f, -0.59f)
                        reflectiveQuadTo(5f, 19f)
                        lineTo(5f, 6f)
                        lineTo(4f, 6f)
                        lineTo(4f, 4f)
                        lineTo(9f, 4f)
                        lineTo(9f, 3f)
                        horizontalLineToRelative(6f)
                        lineTo(15f, 4f)
                        horizontalLineToRelative(5f)
                        lineTo(20f, 6f)
                        lineTo(19f, 6f)
                        lineTo(19f, 19f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(17f, 21f)
                        lineTo(7f, 21f)
                        close()
                        moveTo(17f, 6f)
                        lineTo(7f, 6f)
                        lineTo(7f, 19f)
                        lineTo(17f, 19f)
                        lineTo(17f, 6f)
                        close()
                        moveTo(9f, 17f)
                        horizontalLineToRelative(2f)
                        lineTo(11f, 8f)
                        lineTo(9f, 8f)
                        verticalLineToRelative(9f)
                        close()
                        moveTo(13f, 17f)
                        horizontalLineToRelative(2f)
                        lineTo(15f, 8f)
                        lineTo(13f, 8f)
                        verticalLineToRelative(9f)
                        close()
                        moveTo(7f, 6f)
                        lineTo(7f, 19f)
                        lineTo(7f, 6f)
                        close()
                    }
                }
                .build()

        return _Delete!!
    }

@Suppress("ObjectPropertyName") private var _Delete: ImageVector? = null
