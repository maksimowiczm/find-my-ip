package com.maksimowiczm.findmyip.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalWideNavigationRail
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.Folder
import com.maksimowiczm.core.compose.icons.outlined.MenuOpen
import com.maksimowiczm.findmyip.capabilities.resources.Icon
import com.maksimowiczm.findmyip.capabilities.resources.stringResource
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.resources.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeAppModalWideNavigationRail(
    railState: WideNavigationRailState,
    providers: List<ProviderOption>,
    onPhysicalTransportSelected: (Transport.Physical) -> Unit,
    onProviderClick: (ProviderId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()

    ModalWideNavigationRail(
        modifier = modifier,
        state = railState,
        hideOnCollapse = true,
        header = {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(start = 24.dp),
            ) {
                IconButton(
                    onClick = { scope.launch { railState.collapse() } },
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuOpen,
                        contentDescription = stringResource(Res.string.action_close),
                    )
                }
            }
        },
        expandedShape =
            MaterialTheme.shapes.large.copy(
                topStart = CornerSize(0),
                bottomStart = CornerSize(0),
            ),
        contentPadding =
            PaddingValues(
                top = 8.dp,
                bottom = WideNavigationRailDefaults.ContentPadding.calculateBottomPadding(),
            ),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(Res.string.headline_transport),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 36.dp),
            )
            Transport.Physical.all.forEach { entry ->
                WideNavigationRailItem(
                    selected = false,
                    onClick = { onPhysicalTransportSelected(entry) },
                    icon = { entry.Icon() },
                    label = { Text(entry.stringResource()) },
                    railExpanded = railState.targetValue == WideNavigationRailValue.Expanded,
                )
            }
            if (providers.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.headline_provider),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 36.dp, top = 8.dp),
                )
                providers.forEach { provider ->
                    WideNavigationRailItem(
                        selected = false,
                        onClick = { onProviderClick(provider.id) },
                        icon = { Icon(Icons.Outlined.Folder, contentDescription = null) },
                        label = { Text(provider.name) },
                        railExpanded = railState.targetValue == WideNavigationRailValue.Expanded,
                    )
                }
            }
        }
    }
}
