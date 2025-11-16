package com.example.manualcontrol.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.manualcontrol.network.ManualControlApi
import java.util.Locale
import kotlinx.coroutines.launch

class ManualControlViewModel(private val api: ManualControlApi) : ViewModel() {

    var uiState by mutableStateOf(ManualControlUiState())
        private set

    fun updateSymbol(value: String) {
        uiState = uiState.copy(symbolInput = value.uppercase(Locale.US), message = null)
    }

    fun sendSymbolSell() {
        val symbol = uiState.symbolInput.trim()
        if (symbol.isEmpty()) {
            uiState = uiState.copy(message = "Lütfen sembol girin")
            return
        }

        launchRequest {
            api.sendManualSell(symbol)
        }
    }

    fun sendHaltAll() {
        launchRequest(api::sendHaltAll)
    }

    fun clearMessage() {
        uiState = uiState.copy(message = null)
    }

    private fun launchRequest(block: suspend () -> Result<Unit>) {
        uiState = uiState.copy(isLoading = true, message = null)
        viewModelScope.launch {
            val result = block()
            uiState = if (result.isSuccess) {
                uiState.copy(
                    isLoading = false,
                    message = "Komut gönderildi"
                )
            } else {
                uiState.copy(
                    isLoading = false,
                    message = result.exceptionOrNull()?.message ?: "Beklenmeyen hata"
                )
            }
        }
    }
}

data class ManualControlUiState(
    val symbolInput: String = "",
    val isLoading: Boolean = false,
    val message: String? = null
) {
    val canSubmitSymbol: Boolean = symbolInput.isNotBlank()
}

class ManualControlViewModelFactory(
    private val api: ManualControlApi
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ManualControlViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ManualControlViewModel(api) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
