package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.PrivacyTip: ImageVector
    get() {
        if (_PrivacyTip != null) {
            return _PrivacyTip!!
        }
        _PrivacyTip =
            ImageVector.Builder(
                    name = "Outlined.PrivacyTip",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(11f, 17f)
                        horizontalLineToRelative(2f)
                        lineTo(13f, 11f)
                        lineTo(11f, 11f)
                        verticalLineToRelative(6f)
                        close()
                        moveTo(12.71f, 8.71f)
                        quadTo(13f, 8.42f, 13f, 8f)
                        quadToRelative(0f, -0.43f, -0.29f, -0.71f)
                        reflectiveQuadTo(12f, 7f)
                        reflectiveQuadTo(11.29f, 7.29f)
                        reflectiveQuadTo(11f, 8f)
                        quadToRelative(0f, 0.42f, 0.29f, 0.71f)
                        reflectiveQuadTo(12f, 9f)
                        reflectiveQuadToRelative(0.71f, -0.29f)
                        close()
                        moveTo(12f, 22f)
                        quadToRelative(-3.47f, -0.88f, -5.74f, -3.99f)
                        reflectiveQuadTo(4f, 11.1f)
                        lineTo(4f, 5f)
                        lineToRelative(8f, -3f)
                        lineToRelative(8f, 3f)
                        verticalLineToRelative(6.1f)
                        quadToRelative(0f, 3.8f, -2.26f, 6.91f)
                        reflectiveQuadTo(12f, 22f)
                        close()
                        moveTo(12f, 19.9f)
                        quadToRelative(2.6f, -0.82f, 4.3f, -3.3f)
                        reflectiveQuadTo(18f, 11.1f)
                        lineTo(18f, 6.38f)
                        lineTo(12f, 4.13f)
                        lineTo(6f, 6.38f)
                        lineTo(6f, 11.1f)
                        quadToRelative(0f, 3.03f, 1.7f, 5.5f)
                        reflectiveQuadTo(12f, 19.9f)
                        close()
                        moveTo(12f, 12f)
                        close()
                    }
                }
                .build()

        return _PrivacyTip!!
    }

@Suppress("ObjectPropertyName") private var _PrivacyTip: ImageVector? = null
