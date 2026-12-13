package com.maksimowiczm.core.compose.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons

@Suppress("UnusedReceiverParameter")
val Icons.Outlined.Add: ImageVector
    get() {
        if (_Add != null) {
            return _Add!!
        }
        _Add =
            ImageVector.Builder(
                    name = "Outlined.Add",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(fill = SolidColor(Color(0xFFE3E3E3))) {
                        moveTo(19f, 13f)
                        horizontalLineTo(13f)
                        verticalLineTo(19f)
                        horizontalLineTo(11f)
                        verticalLineTo(13f)
                        horizontalLineTo(5f)
                        verticalLineTo(11f)
                        horizontalLineTo(11f)
                        verticalLineTo(5f)
                        horizontalLineTo(13f)
                        verticalLineTo(11f)
                        horizontalLineTo(19f)
                        verticalLineTo(13f)
                        close()
                    }
                }
                .build()

        return _Add!!
    }

@Suppress("ObjectPropertyName") private var _Add: ImageVector? = null
