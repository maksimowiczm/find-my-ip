package com.maksimowiczm.findmyip.capabilities.brand

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppNameText(
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.brand.displayMedium,
            color = color,
        )
        Text(
            text = "Mateusz Maksimowicz",
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}
