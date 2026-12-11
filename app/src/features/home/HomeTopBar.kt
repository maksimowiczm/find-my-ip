package com.maksimowiczm.findmyip.features.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.filled.Settings
import com.maksimowiczm.core.compose.icons.outlined.ChevronBackward
import com.maksimowiczm.core.compose.icons.outlined.Close
import com.maksimowiczm.core.compose.icons.outlined.Menu
import com.maksimowiczm.core.compose.icons.outlined.Search
import com.maksimowiczm.findmyip.capabilities.brand.brand
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    textFieldState: TextFieldState,
    progress: () -> Float,
    onSettings: () -> Unit,
    onMenu: () -> Unit,
    onSearchBar: () -> Unit,
    onBack: () -> Unit,
    onSearch: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    HomeTopBarLayout(
        progress = progress,
        navigationSlot = {
            IconButton(
                onClick = onMenu,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = stringResource(Res.string.action_open_menu),
                )
            }
        },
        actionSlot = {
            IconButton(
                onClick = onSettings,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(Res.string.action_open_settings),
                )
            }
        },
        searchBarSlot = {
            Surface(
                onClick = onSearchBar,
                modifier = Modifier.wrapContentHeight(unbounded = true),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = .5.dp,
            ) {
                SearchBarContent(
                    progress = progress,
                    textFieldState = textFieldState,
                    onBack = onBack,
                    onSearch = onSearch,
                    onClear = {
                        textFieldState.clearText()
                        onSearch(null)
                    },
                    modifier =
                        Modifier.sizeIn(
                                minWidth = 360.dp,
                                maxWidth = 720.dp,
                                minHeight = SearchBarDefaults.InputFieldHeight,
                                maxHeight = SearchBarDefaults.InputFieldHeight,
                            )
                            .padding(horizontal = 4.dp),
                )
            }
        },
        modifier = modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets),
    )
}

@Composable
private fun HomeTopBarLayout(
    progress: () -> Float,
    navigationSlot: @Composable () -> Unit,
    actionSlot: @Composable () -> Unit,
    searchBarSlot: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        modifier = modifier.heightIn(min = 64.dp),
        content = {
            Box(contentAlignment = Alignment.Center) { searchBarSlot() }
            Box(contentAlignment = Alignment.Center) { navigationSlot() }
            Box(contentAlignment = Alignment.Center) { actionSlot() }
        },
    ) { measurables, constraints ->
        val p = progress()

        val searchBarM = measurables[0]
        val navigationM = measurables[1]
        val actionM = measurables[2]

        val iconPx = 48.dp.roundToPx()
        val edgePx = 4.dp.roundToPx()

        val slotPx = lerp(0, iconPx, p)
        val hPadPx = lerp(12.dp.roundToPx(), edgePx, p)
        val gapPx = lerp(0, edgePx, p)

        val looseHeight = Constraints(minHeight = 0, maxHeight = constraints.maxHeight)
        val iconConstraints =
            looseHeight.copy(
                minWidth = iconPx,
                maxWidth = iconPx,
            )

        val navigationP = navigationM.measure(iconConstraints)
        val actionP = actionM.measure(iconConstraints)

        val centerWidth =
            (constraints.maxWidth - slotPx * 2 - hPadPx * 2 - gapPx * 2).coerceAtLeast(0)

        val searchBarP =
            searchBarM.measure(
                looseHeight.copy(
                    minWidth = 0,
                    maxWidth = centerWidth,
                ),
            )

        val contentHeight = maxOf(navigationP.height, actionP.height, searchBarP.height)
        val height = contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
        val width = constraints.maxWidth.coerceAtLeast(constraints.minWidth)

        val searchBarX = (width - searchBarP.width) / 2
        val navigationX = lerp(-iconPx, edgePx, p)
        val actionX = lerp(width, width - iconPx - edgePx, p)

        layout(width, height) {
            searchBarP.placeRelative(
                x = searchBarX,
                y = (height - searchBarP.height) / 2,
            )
            navigationP.placeRelative(
                x = navigationX,
                y = (height - navigationP.height) / 2,
            )
            actionP.placeRelative(
                x = actionX,
                y = (height - actionP.height) / 2,
            )
        }
    }
}

@Composable
private fun SearchBarContent(
    textFieldState: TextFieldState,
    progress: () -> Float,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isClosed by remember(progress) { derivedStateOf { progress() == 1f } }

    Box(modifier) {
        if (!isClosed) {
            SearchInputField(
                textFieldState = textFieldState,
                onSearch = onSearch,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (isClosed) {
            Box(
                modifier = Modifier.size(48.dp).align(Alignment.CenterStart),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(Res.string.action_search),
                )
            }
        } else {
            IconButton(
                onClick = onBack,
                shapes = IconButtonDefaults.shapes(),
                modifier =
                    Modifier.align(Alignment.CenterStart).graphicsLayer {
                        alpha = 1f - progress()
                    },
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChevronBackward,
                    contentDescription = stringResource(Res.string.action_close),
                )
            }
        }
        if (textFieldState.text.isEmpty() || isClosed) {
            updateTransition(isClosed, "placeholder").AnimatedContent(
                modifier = Modifier.fillMaxWidth().align(Alignment.CenterStart),
                contentAlignment = Alignment.Center,
            ) {
                if (it)
                    Text(
                        text = stringResource(Res.string.app_name),
                        modifier = Modifier.wrapContentSize(),
                        style = MaterialTheme.typography.brand.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                else
                    Text(
                        text = stringResource(Res.string.message_search_hint),
                        modifier = Modifier.wrapContentSize(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
            }
        }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            if (!isClosed && textFieldState.text.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.action_clear),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchInputField(
    textFieldState: TextFieldState,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }

    val colors = SearchBarDefaults.inputFieldColors()

    BasicTextField(
        state = textFieldState,
        modifier = modifier.sizeIn(minHeight = SearchBarDefaults.InputFieldHeight),
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = MaterialTheme.typography.bodyLarge.merge(MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(colors.cursorColor(isError = false)),
        keyboardOptions =
            KeyboardOptions.Default.merge(KeyboardOptions(imeAction = ImeAction.Search)),
        onKeyboardAction = { onSearch(textFieldState.text.toString()) },
        interactionSource = interactionSource,
        decorator =
            TextFieldDefaults.decorator(
                state = textFieldState,
                lineLimits = TextFieldLineLimits.SingleLine,
                enabled = true,
                outputTransformation = null,
                interactionSource = interactionSource,
                colors = colors,
                contentPadding = PaddingValues(start = 44.dp, end = 92.dp),
                container = { Box(Modifier) },
            ),
    )
}
