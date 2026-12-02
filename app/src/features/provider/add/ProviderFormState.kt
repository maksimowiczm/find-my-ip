package com.maksimowiczm.findmyip.features.provider.add

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.maksimowiczm.core.compose.form.FormField
import com.maksimowiczm.core.compose.form.rememberFormField
import com.maksimowiczm.findmyip.core.common.domain.toJsonPath
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource

@Stable
internal class ProviderFormState(
    val name: FormField,
    val url: FormField,
    strategyState: MutableState<Strategy>,
    val defaultStrategy: Strategy,
    val jqExpression: FormField,
) {
    var strategy by strategyState

    val isValid: Boolean by derivedStateOf {
        name.isValid &&
            url.isValid &&
            when (strategy) {
                Strategy.Json -> jqExpression.isValid
                Strategy.Text -> true
            }
    }

    val isModified: Boolean by derivedStateOf {
        name.isModified ||
            url.isModified ||
            strategy != defaultStrategy ||
            when (strategy) {
                Strategy.Json -> jqExpression.isModified
                Strategy.Text -> false
            }
    }

    enum class Strategy {
        Text,
        Json,
    }
}

@Composable
internal fun rememberProviderFormState(
    initialName: String? = null,
    initialUrl: String? = null,
    initialJqExpression: String? = null,
    initialStrategy: ProviderFormState.Strategy = ProviderFormState.Strategy.Text,
): ProviderFormState {
    val requiredStr = stringResource(Res.string.error_required)
    val unsupportedJsonPath = stringResource(Res.string.error_unsupported_json_path)

    val name =
        rememberFormField(defaultValue = initialName) {
            constrain(requiredStr) { !it.isNullOrBlank() }
        }

    val url =
        rememberFormField(defaultValue = initialUrl) {
            constrain(requiredStr) { !it.isNullOrBlank() }
        }

    val jqExpression =
        rememberFormField(defaultValue = initialJqExpression) {
            constrain(requiredStr) { !it.isNullOrBlank() }
            constrain(unsupportedJsonPath) {
                it.isNullOrBlank() ||
                    try {
                        it.toJsonPath()
                        true
                    } catch (_: IllegalArgumentException) {
                        false
                    }
            }
        }

    val strategyState = rememberSaveable { mutableStateOf(initialStrategy) }

    return remember(name, url, jqExpression, strategyState) {
        ProviderFormState(
            name = name,
            url = url,
            strategyState = strategyState,
            defaultStrategy = initialStrategy,
            jqExpression = jqExpression,
        )
    }
}
