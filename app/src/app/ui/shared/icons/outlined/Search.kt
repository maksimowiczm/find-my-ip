package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Search: ImageVector
    get() {
        if (_Search != null) {
            return _Search!!
        }
        _Search =
            ImageVector.Builder(
                    name = "Outlined.Search",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(19.6f, 21f)
                        lineToRelative(-6.3f, -6.3f)
                        quadToRelative(-0.75f, 0.6f, -1.72f, 0.95f)
                        reflectiveQuadTo(9.5f, 16f)
                        quadToRelative(-2.72f, 0f, -4.61f, -1.89f)
                        quadTo(3f, 12.23f, 3f, 9.5f)
                        quadTo(3f, 6.77f, 4.89f, 4.89f)
                        reflectiveQuadTo(9.5f, 3f)
                        reflectiveQuadToRelative(4.61f, 1.89f)
                        reflectiveQuadTo(16f, 9.5f)
                        quadToRelative(0f, 1.1f, -0.35f, 2.07f)
                        reflectiveQuadTo(14.7f, 13.3f)
                        lineTo(21f, 19.6f)
                        lineTo(19.6f, 21f)
                        close()
                        moveTo(9.5f, 14f)
                        quadToRelative(1.88f, 0f, 3.19f, -1.31f)
                        reflectiveQuadTo(14f, 9.5f)
                        reflectiveQuadTo(12.69f, 6.31f)
                        reflectiveQuadTo(9.5f, 5f)
                        reflectiveQuadTo(6.31f, 6.31f)
                        reflectiveQuadTo(5f, 9.5f)
                        reflectiveQuadToRelative(1.31f, 3.19f)
                        reflectiveQuadTo(9.5f, 14f)
                        close()
                    }
                }
                .build()

        return _Search!!
    }

@Suppress("ObjectPropertyName") private var _Search: ImageVector? = null
