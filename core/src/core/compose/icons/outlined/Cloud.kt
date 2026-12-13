package com.maksimowiczm.core.compose.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Cloud: ImageVector
    get() {
        if (_Cloud != null) {
            return _Cloud!!
        }
        _Cloud =
            ImageVector.Builder(
                    name = "Outlined.Cloud",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(6.5f, 20f)
                        quadToRelative(-2.27f, 0f, -3.89f, -1.57f)
                        reflectiveQuadTo(1f, 14.58f)
                        quadToRelative(0f, -1.95f, 1.18f, -3.47f)
                        reflectiveQuadTo(5.25f, 9.15f)
                        quadToRelative(0.63f, -2.3f, 2.5f, -3.72f)
                        reflectiveQuadTo(12f, 4f)
                        quadToRelative(2.93f, 0f, 4.96f, 2.04f)
                        reflectiveQuadTo(19f, 11f)
                        quadToRelative(1.73f, 0.2f, 2.86f, 1.49f)
                        reflectiveQuadTo(23f, 15.5f)
                        quadToRelative(0f, 1.88f, -1.31f, 3.19f)
                        reflectiveQuadTo(18.5f, 20f)
                        lineTo(6.5f, 20f)
                        close()
                        moveTo(6.5f, 18f)
                        horizontalLineToRelative(12f)
                        quadToRelative(1.05f, 0f, 1.78f, -0.73f)
                        reflectiveQuadTo(21f, 15.5f)
                        reflectiveQuadToRelative(-0.72f, -1.78f)
                        reflectiveQuadTo(18.5f, 13f)
                        lineTo(17f, 13f)
                        lineTo(17f, 11f)
                        quadToRelative(0f, -2.08f, -1.46f, -3.54f)
                        reflectiveQuadTo(12f, 6f)
                        quadTo(9.93f, 6f, 8.46f, 7.46f)
                        reflectiveQuadTo(7f, 11f)
                        lineTo(6.5f, 11f)
                        quadToRelative(-1.45f, 0f, -2.47f, 1.02f)
                        reflectiveQuadTo(3f, 14.5f)
                        reflectiveQuadToRelative(1.03f, 2.48f)
                        reflectiveQuadTo(6.5f, 18f)
                        close()
                        moveTo(12f, 12f)
                        close()
                    }
                }
                .build()

        return _Cloud!!
    }

@Suppress("ObjectPropertyName") private var _Cloud: ImageVector? = null
