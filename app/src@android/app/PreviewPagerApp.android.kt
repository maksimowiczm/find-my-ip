package com.maksimowiczm.findmyip.app

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.maksimowiczm.core.compose.utility.DateFormatter
import com.maksimowiczm.findmyip.features.notifications.NotificationScreenOnPreview

@Composable
actual fun PreviewPagerApp(
    dateFormatter: DateFormatter,
    modifier: Modifier,
) {
    PreviewPagerAppImpl(
        dateFormatter = dateFormatter,
        modifier = modifier,
        previews =
            remember {
                PreviewPagerAppImplDefaults.previews + { NotificationScreenOnPreview() }
            },
    )
}
