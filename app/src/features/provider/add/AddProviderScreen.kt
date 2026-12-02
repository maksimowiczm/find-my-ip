package com.maksimowiczm.findmyip.features.provider.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.maksimowiczm.core.compose.extensions.collectEffectWithLifecycle
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.core.compose.icons.outlined.Check
import com.maksimowiczm.findmyip.capabilities.components.DiscardChangesDialog
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddProviderScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: AddProviderViewModel = koinViewModel()
    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
    val formState = rememberProviderFormState()

    viewModel.uiEvents.collectEffectWithLifecycle {
        onAdd()
    }

    AddProviderScreen(
        formState = formState,
        isLocked = isLocked,
        onBack = onBack,
        onConfirm = { viewModel.createProvider(formState) },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AddProviderScreen(
    formState: ProviderFormState,
    isLocked: Boolean,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    if (showDiscardDialog) {
        DiscardChangesDialog(onDismissRequest = { showDiscardDialog = false }, onDiscard = onBack)
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = formState.isModified && !isLocked,
        onBackCompleted = { showDiscardDialog = true },
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.headline_add_provider)) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (formState.isModified) showDiscardDialog = true else onBack()
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            Icons.Outlined.ArrowBack,
                            contentDescription = stringResource(Res.string.action_go_back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onConfirm,
                        enabled = formState.isValid && !isLocked,
                        shapes = IconButtonDefaults.shapes(),
                        modifier =
                            Modifier.size(
                                IconButtonDefaults.smallContainerSize(
                                    IconButtonDefaults.IconButtonWidthOption.Wide,
                                ),
                            ),
                        colors =
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                    ) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = stringResource(Res.string.action_confirm),
                            modifier =
                                Modifier.size(
                                    IconButtonDefaults.smallIconSize,
                                ),
                        )
                    }
                },
            )
        },
    ) { contentPadding ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(contentPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                state = formState.name.textFieldState,
                enabled = !isLocked,
                label = { Text(stringResource(Res.string.headline_name)) },
                supportingText = formState.name.error?.let { { Text(it) } },
                isError = !formState.name.isValid,
                modifier = Modifier.fillMaxWidth(),
            )

            var expanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value =
                        when (formState.strategy) {
                            ProviderFormState.Strategy.Text ->
                                stringResource(Res.string.option_strategy_text)
                            ProviderFormState.Strategy.Json ->
                                stringResource(Res.string.option_strategy_json)
                        },
                    onValueChange = {},
                    enabled = !isLocked,
                    readOnly = true,
                    label = { Text(stringResource(Res.string.headline_parse_strategy)) },
                    singleLine = true,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier =
                        Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                )
                DropdownMenuPopup(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.exposedDropdownSize(),
                ) {
                    DropdownMenuGroup(
                        shapes = MenuDefaults.groupShape(0, 1),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.option_strategy_text)) },
                            onClick = {
                                formState.strategy = ProviderFormState.Strategy.Text
                                expanded = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.option_strategy_json)) },
                            onClick = {
                                formState.strategy = ProviderFormState.Strategy.Json
                                expanded = false
                            },
                        )
                    }
                }
            }

            OutlinedTextField(
                state = formState.url.textFieldState,
                enabled = !isLocked,
                label = { Text(stringResource(Res.string.headline_url)) },
                supportingText = formState.url.error?.let { { Text(it) } },
                isError = !formState.url.isValid,
                modifier = Modifier.fillMaxWidth(),
            )

            when (formState.strategy) {
                ProviderFormState.Strategy.Text -> Unit
                ProviderFormState.Strategy.Json -> {
                    OutlinedTextField(
                        state = formState.jqExpression.textFieldState,
                        enabled = !isLocked,
                        label = { Text(stringResource(Res.string.headline_jq_expression)) },
                        isError = !formState.jqExpression.isValid,
                        supportingText = formState.jqExpression.error?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun AddProviderScreenTextPreview() {
    FindMyIpTheme {
        AddProviderScreen(
            formState =
                rememberProviderFormState(
                    initialName = "ipify IPv4",
                    initialUrl = "api.ipify.org",
                ),
            isLocked = false,
            onBack = {},
            onConfirm = {},
        )
    }
}

@Preview
@Composable
private fun AddProviderScreenJsonPreview() {
    FindMyIpTheme {
        AddProviderScreen(
            formState =
                rememberProviderFormState(
                    initialName = "ipify",
                    initialUrl = "api.ipify.org?format=json",
                    initialJqExpression = ".ip",
                    initialStrategy = ProviderFormState.Strategy.Json,
                ),
            isLocked = false,
            onBack = {},
            onConfirm = {},
        )
    }
}
