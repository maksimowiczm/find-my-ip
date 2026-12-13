package com.maksimowiczm.core.compose.extensions

import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import java.awt.datatransfer.StringSelection

@OptIn(ExperimentalComposeUiApi::class)
actual suspend fun Clipboard.copyText(label: String, text: String) {
    setClipEntry(ClipEntry(StringSelection(text)))
}

@Composable actual fun Clipboard.rememberShouldShowCopyFeedback(): Boolean = true
