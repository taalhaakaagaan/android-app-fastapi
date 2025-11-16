package com.example.manualcontrol.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.manualcontrol.R
import com.example.manualcontrol.viewmodel.ManualControlUiState
import com.example.manualcontrol.viewmodel.ManualControlViewModel

@Composable
fun ManualControlRoute(viewModel: ManualControlViewModel) {
    val uiState = viewModel.uiState

    ManualControlScreen(
        uiState = uiState,
        onSymbolChange = viewModel::updateSymbol,
        onManualSell = viewModel::sendSymbolSell,
        onCloseAll = viewModel::sendHaltAll,
        onMessageDismiss = viewModel::clearMessage
    )
}

@Composable
fun ManualControlScreen(
    uiState: ManualControlUiState,
    onSymbolChange: (String) -> Unit,
    onManualSell: () -> Unit,
    onCloseAll: () -> Unit,
    onMessageDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.symbolInput,
                onValueChange = onSymbolChange,
                singleLine = true,
                label = { Text(stringResource(id = R.string.symbol_hint)) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Done
                ),
                supportingText = {
                    Text(text = "En az 1 karakter girin")
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    focusManager.clearFocus()
                    onManualSell()
                },
                enabled = uiState.canSubmitSymbol && !uiState.isLoading
            ) {
                Text(text = stringResource(id = R.string.button_close_symbol))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    focusManager.clearFocus()
                    onCloseAll()
                },
                enabled = !uiState.isLoading
            ) {
                Text(text = stringResource(id = R.string.button_close_all))
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedVisibility(visible = uiState.isLoading) {
                CircularProgressIndicator()
            }

            AnimatedVisibility(visible = uiState.message != null) {
                uiState.message?.let { message ->
                    StatusMessage(message = message, onDismiss = onMessageDismiss)
                }
            }
        }
    }
}

@Composable
private fun StatusMessage(message: String, onDismiss: () -> Unit) {
    var expanded by remember { mutableStateOf(true) }

    if (!expanded) return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        tonalElevation = 4.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            RowWithIcon(text = message)
            TextButton(onClick = {
                expanded = false
                onDismiss()
            }) {
                Text(text = "Kapat")
            }
        }
    }
}

@Composable
private fun RowWithIcon(text: String) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text)
    }
}
