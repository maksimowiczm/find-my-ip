package com.maksimowiczm.core.compose.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.VpnKey: ImageVector
    get() {
        if (_VpnKey != null) {
            return _VpnKey!!
        }
        _VpnKey =
            ImageVector.Builder(
                    name = "Outlined.VpnKey",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(7f, 18f)
                        quadToRelative(-2.5f, 0f, -4.25f, -1.75f)
                        reflectiveQuadTo(1f, 12f)
                        reflectiveQuadTo(2.75f, 7.75f)
                        reflectiveQuadTo(7f, 6f)
                        quadToRelative(1.65f, 0f, 3.03f, 0.82f)
                        reflectiveQuadTo(12.2f, 9f)
                        lineTo(23f, 9f)
                        verticalLineToRelative(6f)
                        lineTo(21f, 15f)
                        verticalLineToRelative(3f)
                        lineTo(15f, 18f)
                        lineTo(15f, 15f)
                        lineTo(12.2f, 15f)
                        quadToRelative(-0.8f, 1.35f, -2.18f, 2.18f)
                        reflectiveQuadTo(7f, 18f)
                        close()
                        moveTo(7f, 16f)
                        quadToRelative(1.65f, 0f, 2.65f, -1.01f)
                        quadToRelative(1f, -1.01f, 1.2f, -1.99f)
                        lineTo(17f, 13f)
                        verticalLineToRelative(3f)
                        horizontalLineToRelative(2f)
                        lineTo(19f, 13f)
                        horizontalLineToRelative(2f)
                        lineTo(21f, 11f)
                        lineTo(10.85f, 11f)
                        quadToRelative(-0.2f, -0.98f, -1.2f, -1.99f)
                        reflectiveQuadTo(7f, 8f)
                        reflectiveQuadTo(4.18f, 9.17f)
                        reflectiveQuadTo(3f, 12f)
                        reflectiveQuadToRelative(1.17f, 2.82f)
                        reflectiveQuadTo(7f, 16f)
                        close()
                        moveTo(7f, 14f)
                        quadToRelative(0.83f, 0f, 1.41f, -0.59f)
                        reflectiveQuadTo(9f, 12f)
                        reflectiveQuadTo(8.41f, 10.59f)
                        quadTo(7.83f, 10f, 7f, 10f)
                        reflectiveQuadTo(5.59f, 10.59f)
                        quadTo(5f, 11.18f, 5f, 12f)
                        reflectiveQuadToRelative(0.59f, 1.41f)
                        reflectiveQuadTo(7f, 14f)
                        close()
                        moveTo(7f, 12f)
                        close()
                    }
                }
                .build()

        return _VpnKey!!
    }

@Suppress("ObjectPropertyName") private var _VpnKey: ImageVector? = null
