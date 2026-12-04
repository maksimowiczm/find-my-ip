package com.maksimowiczm.findmyip.features.home

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.utility.InteractionShapes
import com.maksimowiczm.core.compose.utility.LocalDateFormatter
import com.maksimowiczm.findmyip.capabilities.resources.Icon
import com.maksimowiczm.findmyip.core.common.domain.physical

@Composable
internal fun IpAddressCard(
    entry: IpAddressEntry,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
    colors: IpAddressCardColors = IpAddressCardDefaults.colors(),
    shape: Shape = IpAddressCardDefaults.shape,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = LocalDateFormatter.current.formatDateTime(entry.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
                entry.provider?.let { provider ->
                    Spacer(
                        Modifier.widthIn(min = 8.dp).weight(1f),
                    )
                    Text(
                        text = provider,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                entry.transports.physical.Icon(Modifier.size(24.dp))
                Text(
                    text = entry.address.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
        }
    }
}

@Immutable
internal data class IpAddressCardColors(
    val containerColor: Color,
    val contentColor: Color,
)

internal object IpAddressCardDefaults {
    val shape: CornerBasedShape
        @Composable get() = MaterialTheme.shapes.large

    @Composable
    fun itemShape(index: Int, total: Int): Shape {
        return when {
            total <= 1 -> shape
            index == 0 ->
                shape.copy(
                    bottomStart = MaterialTheme.shapes.extraSmall.bottomStart,
                    bottomEnd = MaterialTheme.shapes.extraSmall.bottomEnd,
                )

            index == total - 1 ->
                shape.copy(
                    topStart = MaterialTheme.shapes.extraSmall.topStart,
                    topEnd = MaterialTheme.shapes.extraSmall.topEnd,
                )

            else -> MaterialTheme.shapes.extraSmall
        }
    }

    @Composable
    fun interactionShapes(index: Int, total: Int): InteractionShapes {
        return InteractionShapes(
            shape =
                itemShape(
                    index = index,
                    total = total,
                )
                    as CornerBasedShape,
            pressedShape = MaterialTheme.shapes.large,
        )
    }

    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor: Color = contentColorFor(containerColor),
    ): IpAddressCardColors =
        IpAddressCardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        )

    @Composable
    fun currentCardColors(
        containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
        contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    ): IpAddressCardColors =
        IpAddressCardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        )
}
