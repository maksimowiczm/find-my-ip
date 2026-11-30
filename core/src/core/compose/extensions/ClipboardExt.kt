package com.maksimowiczm.core.compose.extensions

import androidx.compose.runtime.*
import androidx.compose.ui.platform.Clipboard

/**
 * Copies [text] to the system clipboard as plain text, replacing the current clip.
 *
 * @param label User-visible label describing the clip.
 * @param text The plain text to place on the clipboard.
 */
expect suspend fun Clipboard.copyText(label: String, text: String)

/**
 * Returns whether the app should show its own confirmation (e.g. a snackbar) after [copyText] is
 * called.
 *
 * Some platforms already confirm a copy themselves, so showing app-level feedback as well would be
 * redundant.
 *
 * Usage:
 * ```
 * val clipboard = LocalClipboard.current
 * val showFeedback = clipboard.rememberShouldShowCopyFeedback()
 * val scope = rememberCoroutineScope()
 *
 * Button(onClick = {
 *     scope.launch {
 *         clipboard.copyText("label", "text")
 *         if (showFeedback) snackbarHostState.showSnackbar(message)
 *     }
 * }) { Text("Copy") }
 * ```
 */
@Composable expect fun Clipboard.rememberShouldShowCopyFeedback(): Boolean
