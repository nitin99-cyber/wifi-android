package com.mmmut.wifiautologin.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mmmut.wifiautologin.ui.navigation.AppNavigation
import com.mmmut.wifiautologin.ui.state.MainViewModel
import com.mmmut.wifiautologin.ui.theme.MmmutWifiTheme

/**
 * Single native Compose Material Design 3 Activity for MMMUT WiFi Auto Login.
 */
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            MmmutWifiTheme(
                appearanceMode = uiState.appearanceMode,
                dynamicColor = uiState.dynamicColorEnabled
            ) {
                AppNavigation(viewModel = viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.refreshConnectivity()
    }
}
