package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.SettingsEthernet: ImageVector
    get() {
        if (_SettingsEthernet != null) {
            return _SettingsEthernet!!
        }
        _SettingsEthernet =
            ImageVector.Builder(
                    name = "Outlined.SettingsEthernet",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(17f, 18f)
                        lineToRelative(-1.4f, -1.4f)
                        lineTo(20.15f, 12f)
                        lineTo(15.6f, 7.4f)
                        lineTo(17f, 6f)
                        lineToRelative(6f, 6f)
                        lineToRelative(-6f, 6f)
                        close()
                        moveTo(7f, 18f)
                        lineTo(1f, 12f)
                        lineTo(7f, 6f)
                        lineTo(8.4f, 7.4f)
                        lineTo(3.85f, 12f)
                        lineTo(8.4f, 16.6f)
                        lineTo(7f, 18f)
                        close()
                        moveTo(7.29f, 12.71f)
                        quadTo(7f, 12.43f, 7f, 12f)
                        reflectiveQuadToRelative(0.29f, -0.71f)
                        reflectiveQuadTo(8f, 11f)
                        reflectiveQuadToRelative(0.71f, 0.29f)
                        reflectiveQuadTo(9f, 12f)
                        reflectiveQuadTo(8.71f, 12.71f)
                        reflectiveQuadTo(8f, 13f)
                        quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
                        close()
                        moveTo(11.29f, 12.71f)
                        quadTo(11f, 12.43f, 11f, 12f)
                        reflectiveQuadToRelative(0.29f, -0.71f)
                        reflectiveQuadTo(12f, 11f)
                        reflectiveQuadToRelative(0.71f, 0.29f)
                        reflectiveQuadTo(13f, 12f)
                        reflectiveQuadToRelative(-0.29f, 0.71f)
                        reflectiveQuadTo(12f, 13f)
                        reflectiveQuadToRelative(-0.71f, -0.29f)
                        close()
                        moveTo(15.29f, 12.71f)
                        quadTo(15f, 12.43f, 15f, 12f)
                        reflectiveQuadToRelative(0.29f, -0.71f)
                        reflectiveQuadTo(16f, 11f)
                        quadToRelative(0.43f, 0f, 0.71f, 0.29f)
                        reflectiveQuadTo(17f, 12f)
                        reflectiveQuadToRelative(-0.29f, 0.71f)
                        reflectiveQuadTo(16f, 13f)
                        reflectiveQuadToRelative(-0.71f, -0.29f)
                        close()
                    }
                }
                .build()

        return _SettingsEthernet!!
    }

@Suppress("ObjectPropertyName") private var _SettingsEthernet: ImageVector? = null
