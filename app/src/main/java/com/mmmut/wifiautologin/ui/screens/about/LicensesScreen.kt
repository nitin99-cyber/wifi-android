package com.mmmut.wifiautologin.ui.screens.about

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class OpenSourceLibrary(val name: String, val license: String)

private val libraries = listOf(
    OpenSourceLibrary("AndroidX Core KTX", "Apache License 2.0"),
    OpenSourceLibrary("AndroidX Activity Compose", "Apache License 2.0"),
    OpenSourceLibrary("AndroidX Lifecycle Runtime & ViewModel Compose", "Apache License 2.0"),
    OpenSourceLibrary("AndroidX Navigation Compose", "Apache License 2.0"),
    OpenSourceLibrary("Jetpack Compose & Material 3", "Apache License 2.0"),
    OpenSourceLibrary("AndroidX Security Crypto (Tink)", "Apache License 2.0"),
    OpenSourceLibrary("Kotlinx Coroutines Android", "Apache License 2.0"),
    OpenSourceLibrary("Coil Compose", "Apache License 2.0"),
    OpenSourceLibrary(
        "Oranienbaum Font",
        "Copyright (c) 2012, Oleg Pospelov, Jovanny Lemonad — SIL Open Font License, Version 1.1"
    ),
    OpenSourceLibrary(
        "Plus Jakarta Sans Font",
        "SIL Open Font License, Version 1.1"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Open-source licenses") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                itemsIndexed(libraries) { index, lib ->
                    ListItem(
                        headlineContent = { Text(lib.name) },
                        supportingContent = { Text(lib.license) }
                    )
                    if (index < libraries.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}
