package com.maksimowiczm.findmyip.capabilities.resources

import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.AndroidCell4Bar
import com.maksimowiczm.core.compose.icons.outlined.Bluetooth
import com.maksimowiczm.core.compose.icons.outlined.SettingsEthernet
import com.maksimowiczm.core.compose.icons.outlined.VpnKey
import com.maksimowiczm.core.compose.icons.outlined.Wifi
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun Transport.stringResource(): String =
    when (this) {
        Transport.Wifi -> stringResource(Res.string.transport_wifi)
        Transport.Ethernet -> stringResource(Res.string.transport_ethernet)
        Transport.Cellular -> stringResource(Res.string.transport_cellular)
        Transport.Bluetooth -> stringResource(Res.string.transport_bluetooth)
        Transport.Other -> stringResource(Res.string.transport_other)
        Transport.Vpn -> stringResource(Res.string.transport_vpn)
    }

@Composable
fun Transport.Icon(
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
                Transport.Other -> return
                Transport.Vpn -> Icons.Outlined.VpnKey
            },
        contentDescription = contentDescription,
        modifier = modifier,
    )
}
