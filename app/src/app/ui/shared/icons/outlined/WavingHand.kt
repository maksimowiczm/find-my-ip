package com.maksimowiczm.findmyip.app.ui.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.WavingHand: ImageVector
    get() {
        if (_WavingHand != null) {
            return _WavingHand!!
        }
        _WavingHand =
            ImageVector.Builder(
                    name = "Outlined.WavingHand",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(10.75f, 11.5f)
                        lineToRelative(7.07f, -7.08f)
                        quadToRelative(0.3f, -0.3f, 0.7f, -0.3f)
                        reflectiveQuadToRelative(0.7f, 0.3f)
                        reflectiveQuadToRelative(0.3f, 0.7f)
                        quadToRelative(0f, 0.4f, -0.3f, 0.7f)
                        lineTo(12.18f, 12.9f)
                        lineToRelative(-1.43f, -1.4f)
                        close()
                        moveTo(13.23f, 13.97f)
                        lineTo(19.58f, 7.6f)
                        quadToRelative(0.3f, -0.3f, 0.71f, -0.3f)
                        reflectiveQuadTo(21f, 7.6f)
                        reflectiveQuadToRelative(0.3f, 0.71f)
                        reflectiveQuadTo(21f, 9.02f)
                        lineToRelative(-6.35f, 6.35f)
                        lineToRelative(-1.42f, -1.4f)
                        close()
                        moveTo(5.28f, 18.73f)
                        quadTo(3f, 16.45f, 3f, 13.25f)
                        reflectiveQuadTo(5.28f, 7.77f)
                        lineToRelative(3f, -3f)
                        lineTo(9.75f, 6.25f)
                        quadToRelative(0.18f, 0.18f, 0.3f, 0.36f)
                        reflectiveQuadTo(10.3f, 7f)
                        lineTo(14f, 3.27f)
                        quadToRelative(0.3f, -0.3f, 0.71f, -0.3f)
                        reflectiveQuadToRelative(0.71f, 0.3f)
                        reflectiveQuadToRelative(0.3f, 0.71f)
                        reflectiveQuadTo(15.43f, 4.7f)
                        lineTo(11.1f, 9.02f)
                        lineToRelative(-2.13f, 2.1f)
                        lineTo(9.45f, 11.6f)
                        quadToRelative(1.15f, 1.15f, 1.1f, 2.75f)
                        reflectiveQuadTo(9.33f, 17.13f)
                        lineTo(7.9f, 15.73f)
                        quadToRelative(0.57f, -0.57f, 0.64f, -1.36f)
                        quadTo(8.6f, 13.58f, 8.03f, 13f)
                        lineTo(6.85f, 11.85f)
                        quadToRelative(-0.3f, -0.3f, -0.3f, -0.71f)
                        reflectiveQuadToRelative(0.3f, -0.71f)
                        lineToRelative(1.42f, -1.4f)
                        quadToRelative(0.3f, -0.3f, 0.3f, -0.71f)
                        reflectiveQuadTo(8.28f, 7.6f)
                        lineTo(6.68f, 9.2f)
                        quadToRelative(-1.7f, 1.7f, -1.7f, 4.06f)
                        reflectiveQuadToRelative(1.7f, 4.06f)
                        reflectiveQuadToRelative(4.07f, 1.7f)
                        reflectiveQuadToRelative(4.08f, -1.7f)
                        lineToRelative(5.98f, -6f)
                        quadToRelative(0.3f, -0.3f, 0.71f, -0.3f)
                        reflectiveQuadToRelative(0.71f, 0.3f)
                        reflectiveQuadToRelative(0.3f, 0.71f)
                        reflectiveQuadToRelative(-0.3f, 0.71f)
                        lineToRelative(-6f, 5.98f)
                        quadTo(13.95f, 21f, 10.75f, 21f)
                        reflectiveQuadTo(5.28f, 18.73f)
                        close()
                        moveTo(10.76f, 13.25f)
                        close()
                        moveTo(17f, 23.03f)
                        lineTo(17f, 21f)
                        quadToRelative(1.65f, 0f, 2.83f, -1.18f)
                        reflectiveQuadTo(21f, 17f)
                        horizontalLineToRelative(2.03f)
                        quadToRelative(0f, 2.5f, -1.76f, 4.26f)
                        reflectiveQuadTo(17f, 23.03f)
                        close()
                        moveTo(0.98f, 7f)
                        quadToRelative(0f, -2.5f, 1.76f, -4.26f)
                        reflectiveQuadTo(7f, 0.97f)
                        lineTo(7f, 3f)
                        quadTo(5.35f, 3f, 4.18f, 4.17f)
                        reflectiveQuadTo(3f, 7f)
                        lineTo(0.98f, 7f)
                        close()
                    }
                }
                .build()

        return _WavingHand!!
    }

@Suppress("ObjectPropertyName") private var _WavingHand: ImageVector? = null
