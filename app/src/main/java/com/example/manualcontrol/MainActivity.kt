package com.example.manualcontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.manualcontrol.network.ManualControlApi
import com.example.manualcontrol.ui.ManualControlRoute
import com.example.manualcontrol.ui.theme.ManualControlTheme
import com.example.manualcontrol.viewmodel.ManualControlViewModel
import com.example.manualcontrol.viewmodel.ManualControlViewModelFactory

class MainActivity : ComponentActivity() {

    private val manualControlViewModel: ManualControlViewModel by viewModels {
        ManualControlViewModelFactory(
            ManualControlApi.fromBaseUrl(
                baseUrl = getString(R.string.fastapi_base_url),
                token = getString(R.string.fastapi_token)
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ManualControlTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ManualControlRoute(viewModel = manualControlViewModel)
                }
            }
        }
    }
}
