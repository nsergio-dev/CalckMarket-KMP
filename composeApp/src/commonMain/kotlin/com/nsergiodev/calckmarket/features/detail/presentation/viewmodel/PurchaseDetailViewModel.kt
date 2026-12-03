package com.nsergiodev.calckmarket.features.detail.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nsergiodev.calckmarket.features.detail.domain.usecase.GetBuyDetailUseCase
import com.nsergiodev.calckmarket.features.home.domain.model.Buy
import com.nsergiodev.calckmarket.features.templates.domain.usecase.SaveBuyAsTemplateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PurchaseDetailUiState(
    val buy: Buy? = null,
    val isLoading: Boolean = true,
    val showSaveTemplateDialog: Boolean = false,
    val showTemplateSavedMessage: Boolean = false,
    val showShareMessage: Boolean = false
)

class PurchaseDetailViewModel(
    private val buyId: String,
    private val getBuyDetailUseCase: GetBuyDetailUseCase,
    private val saveBuyAsTemplateUseCase: SaveBuyAsTemplateUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PurchaseDetailUiState())
    val uiState: StateFlow<PurchaseDetailUiState> = _uiState.asStateFlow()

    init {
        loadBuy()
    }

    private fun loadBuy() {
        getBuyDetailUseCase(buyId)
            .onEach { buyItem ->
                _uiState.update {
                    it.copy(
                        buy = buyItem,
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onSaveTemplate() {
        _uiState.update { it.copy(showSaveTemplateDialog = true) }
    }

    fun onDismissSaveTemplateDialog() {
        _uiState.update { it.copy(showSaveTemplateDialog = false) }
    }

    fun onConfirmSaveTemplate(name: String, tag: String, description: String) {
        val currentBuy = _uiState.value.buy ?: return
        viewModelScope.launch {
            saveBuyAsTemplateUseCase(
                buy = currentBuy,
                name = name,
                tag = tag,
                description = description
            )
            _uiState.update {
                it.copy(
                    showSaveTemplateDialog = false,
                    showTemplateSavedMessage = true
                )
            }
        }
    }

    fun onSharePdf() {
        _uiState.update { it.copy(showShareMessage = true) }
    }

    fun onDismissFeedback() {
        _uiState.update {
            it.copy(
                showTemplateSavedMessage = false,
                showShareMessage = false
            )
        }
    }
}
