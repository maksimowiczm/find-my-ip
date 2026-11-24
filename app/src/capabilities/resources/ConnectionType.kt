package com.maksimowiczm.findmyip.capabilities.resources

import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.AndroidCell4Bar
import com.maksimowiczm.core.compose.icons.outlined.SettingsEthernet
import com.maksimowiczm.core.compose.icons.outlined.Wifi
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType

@Composable
fun ConnectionType.stringResource(): String =
    when (this) {
        ConnectionType.Wifi -> "Wi-Fi"
        ConnectionType.Ethernet -> "Ethernet"
        ConnectionType.Cellular -> "Cellular"
    }

@Composable
fun ConnectionType.Icon(
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(),
) {
    Icon(
        imageVector =
            when (this) {
                ConnectionType.Wifi -> Icons.Outlined.Wifi
                ConnectionType.Ethernet -> Icons.Outlined.SettingsEthernet
                ConnectionType.Cellular -> Icons.Outlined.AndroidCell4Bar
            },
        contentDescription = contentDescription,
        modifier = modifier,
    )
}
