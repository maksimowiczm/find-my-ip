package com.maksimowiczm.findmyip.capabilities.resources

import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.AndroidCell4Bar
import com.maksimowiczm.core.compose.icons.outlined.Bluetooth
import com.maksimowiczm.core.compose.icons.outlined.SettingsEthernet
import com.maksimowiczm.core.compose.icons.outlined.Wifi
import com.maksimowiczm.findmyip.core.common.domain.Transport

@Composable
fun Transport.Physical.stringResource(): String =
    when (this) {
        Transport.Wifi -> "Wi-Fi"
        Transport.Ethernet -> "Ethernet"
        Transport.Cellular -> "Cellular"
        Transport.Bluetooth -> "Bluetooth"
    }

@Composable
fun Transport.Physical.Icon(
    modifier: Modifier = Modifier,
    contentDescription: String? = stringResource(),
) {
    Icon(
        imageVector =
            when (this) {
                Transport.Wifi -> Icons.Outlined.Wifi
                Transport.Ethernet -> Icons.Outlined.SettingsEthernet
                Transport.Cellular -> Icons.Outlined.AndroidCell4Bar
                Transport.Bluetooth -> Icons.Outlined.Bluetooth
            },
        contentDescription = contentDescription,
        modifier = modifier,
    )
}
