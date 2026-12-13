package com.maksimowiczm.findmyip.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.maksimowiczm.core.compose.utility.DateFormatter

@Composable
actual fun PreviewPagerApp(
    dateFormatter: DateFormatter,
    modifier: Modifier
) {
    PreviewPagerAppImpl(
        dateFormatter = dateFormatter,
        modifier = modifier,
    )
}