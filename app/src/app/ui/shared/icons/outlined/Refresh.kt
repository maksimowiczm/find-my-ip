package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Refresh: ImageVector
    get() {
        if (_Refresh != null) {
            return _Refresh!!
        }
        _Refresh =
            ImageVector.Builder(
                    name = "Outlined.Refresh",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(12f, 20f)
                        quadToRelative(-3.35f, 0f, -5.68f, -2.32f)
                        reflectiveQuadTo(4f, 12f)
                        reflectiveQuadTo(6.33f, 6.32f)
                        reflectiveQuadTo(12f, 4f)
                        quadToRelative(1.73f, 0f, 3.3f, 0.71f)
                        quadTo(16.88f, 5.43f, 18f, 6.75f)
                        verticalLineTo(4f)
                        horizontalLineToRelative(2f)
                        verticalLineToRelative(7f)
                        horizontalLineTo(13f)
                        verticalLineTo(9f)
                        horizontalLineToRelative(4.2f)
                        quadToRelative(-0.8f, -1.4f, -2.19f, -2.2f)
                        reflectiveQuadTo(12f, 6f)
                        quadTo(9.5f, 6f, 7.75f, 7.75f)
                        reflectiveQuadTo(6f, 12f)
                        reflectiveQuadToRelative(1.75f, 4.25f)
                        reflectiveQuadTo(12f, 18f)
                        quadToRelative(1.93f, 0f, 3.48f, -1.1f)
                        reflectiveQuadTo(17.65f, 14f)
                        horizontalLineToRelative(2.1f)
                        quadToRelative(-0.7f, 2.65f, -2.85f, 4.32f)
                        reflectiveQuadTo(12f, 20f)
                        close()
                    }
                }
                .build()

        return _Refresh!!
    }

@Suppress("ObjectPropertyName") private var _Refresh: ImageVector? = null
