package com.maksimowiczm.findmyip.app

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.maksimowiczm.core.compose.utility.DateFormatter
import com.maksimowiczm.core.compose.utility.LocalDateFormatter
import com.maksimowiczm.findmyip.features.home.HomeScreenPreview
import com.maksimowiczm.findmyip.features.home.HomeScreenSearchPreview
import com.maksimowiczm.findmyip.features.settings.SettingsScreenPreview

@Composable
expect fun PreviewPagerApp(
    dateFormatter: DateFormatter,
    modifier: Modifier = Modifier,
)

@Composable
internal fun PreviewPagerAppImpl(
    dateFormatter: DateFormatter,
    modifier: Modifier = Modifier,
    previews: List<@Composable () -> Unit> = PreviewPagerAppImplDefaults.previews,
    pagerState: PagerState = rememberPagerState { previews.size },
) {
    CompositionLocalProvider(LocalDateFormatter provides dateFormatter) {
        HorizontalPager(
            state = pagerState,
            modifier = modifier,
        ) {
            previews[it]()
        }
    }
}

internal object PreviewPagerAppImplDefaults {
    val previews: List<@Composable () -> Unit> =
        listOf(
            { HomeScreenPreview() },
            { HomeScreenSearchPreview() },
            { SettingsScreenPreview() },
        )
}
