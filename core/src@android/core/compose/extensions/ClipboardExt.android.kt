package com.maksimowiczm.core.compose.extensions

import android.content.ClipData
import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard

actual suspend fun Clipboard.copyText(label: String, text: String) {
    setClipEntry(ClipEntry(ClipData.newPlainText(label, text)))
}

@Composable
actual fun Clipboard.rememberShouldShowCopyFeedback(): Boolean = remember {
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
}
