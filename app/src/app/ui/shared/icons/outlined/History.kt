package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.History: ImageVector
    get() {
        if (_History != null) {
            return _History!!
        }
        _History =
            ImageVector.Builder(
                    name = "Outlined.History",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(12f, 21f)
                        quadToRelative(-3.45f, 0f, -6.01f, -2.29f)
                        quadTo(3.43f, 16.43f, 3.05f, 13f)
                        lineTo(5.1f, 13f)
                        quadToRelative(0.35f, 2.6f, 2.31f, 4.3f)
                        reflectiveQuadTo(12f, 19f)
                        quadToRelative(2.93f, 0f, 4.96f, -2.04f)
                        quadTo(19f, 14.93f, 19f, 12f)
                        quadToRelative(0f, -2.93f, -2.04f, -4.96f)
                        reflectiveQuadTo(12f, 5f)
                        quadTo(10.28f, 5f, 8.78f, 5.8f)
                        reflectiveQuadTo(6.25f, 8f)
                        lineTo(9f, 8f)
                        verticalLineToRelative(2f)
                        lineTo(3f, 10f)
                        lineTo(3f, 4f)
                        lineTo(5f, 4f)
                        lineTo(5f, 6.35f)
                        quadToRelative(1.28f, -1.6f, 3.11f, -2.47f)
                        reflectiveQuadTo(12f, 3f)
                        quadToRelative(1.88f, 0f, 3.51f, 0.71f)
                        reflectiveQuadToRelative(2.85f, 1.93f)
                        reflectiveQuadToRelative(1.93f, 2.85f)
                        reflectiveQuadTo(21f, 12f)
                        reflectiveQuadToRelative(-0.71f, 3.51f)
                        reflectiveQuadToRelative(-1.93f, 2.85f)
                        reflectiveQuadToRelative(-2.85f, 1.93f)
                        reflectiveQuadTo(12f, 21f)
                        close()
                        moveTo(14.8f, 16.2f)
                        lineTo(11f, 12.4f)
                        lineTo(11f, 7f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(4.6f)
                        lineToRelative(3.2f, 3.2f)
                        lineToRelative(-1.4f, 1.4f)
                        close()
                    }
                }
                .build()

        return _History!!
    }

@Suppress("ObjectPropertyName") private var _History: ImageVector? = null
