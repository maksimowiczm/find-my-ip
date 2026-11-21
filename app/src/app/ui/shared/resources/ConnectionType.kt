package com.maksimowiczm.findmyip.app.ui.shared.resources

import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.AndroidCell4Bar
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.SettingsEthernet
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.Wifi
import com.maksimowiczm.findmyip.core.domain.ConnectionType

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
