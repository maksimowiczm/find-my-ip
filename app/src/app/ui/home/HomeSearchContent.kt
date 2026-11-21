package com.maksimowiczm.findmyip.app.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.*

@Composable
internal fun HomeSearchContent(contentPadding: PaddingValues) {
    LazyColumn(contentPadding = contentPadding) { item { Text("Search") } }
}
