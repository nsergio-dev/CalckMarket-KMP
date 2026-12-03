package com.nsergiodev.calckmarket.features.addproduct.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nsergiodev.calckmarket.core.utils.getCurrentEpochMillis
import com.nsergiodev.calckmarket.features.addproduct.domain.model.MarketType
import com.nsergiodev.calckmarket.features.addproduct.domain.model.Product
import com.nsergiodev.calckmarket.features.addproduct.domain.usecase.DiscardDraftBuyUseCase
import com.nsergiodev.calckmarket.features.addproduct.domain.usecase.GetDraftBuyUseCase
import com.nsergiodev.calckmarket.features.addproduct.domain.usecase.SaveBuyUseCase
import com.nsergiodev.calckmarket.features.home.domain.model.Buy
import com.nsergiodev.calckmarket.features.templates.domain.usecase.SyncTemplateFromPurchaseUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddProductViewModel(
    private val saveBuyUseCase: SaveBuyUseCase,
    private val getDraftBuyUseCase: GetDraftBuyUseCase,
    private val discardDraftBuyUseCase: DiscardDraftBuyUseCase,
    private val syncTemplateFromPurchaseUseCase: SyncTemplateFromPurchaseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddProductUiState(draftId = "${getCurrentEpochMillis()}")
    )
    val uiState: StateFlow<AddProductUiState> = _uiState.asStateFlow()

    init {
        loadExistingDraftIfAny()
    }

    private fun List<Product>.checkedTotal(): Double =
        filter { it.isChecked }.sumOf { it.total }

    private fun List<Product>.checkedCount(): Int =
        count { it.isChecked }

    private fun loadExistingDraftIfAny() {
        viewModelScope.launch {
            val existingDraft = getDraftBuyUseCase().firstOrNull()
            if (existingDraft != null && !existingDraft.isCompleted) {
                _uiState.update {
                    it.copy(
                        draftId = existingDraft.id,
                        sourceTemplateId = existingDraft.sourceTemplateId,
                        marketName = existingDraft.marketName,
                        selectedMarketType = existingDraft.marketType,
                        products = existingDraft.products,
                        totalAmount = existingDraft.products.checkedTotal(),
                        totalItems = existingDraft.products.checkedCount()
                    )
                }
            }
        }
    }

    private fun autoSaveDraft() {
        val current = _uiState.value
        val draftBuy = Buy(
            id = current.draftId,
            marketName = current.marketName,
            dateEpochMillis = getCurrentEpochMillis(),
            products = current.products,
            paidAmount = 0.0,
            isCompleted = false,
            sourceTemplateId = current.sourceTemplateId
        )
        viewModelScope.launch {
            saveBuyUseCase(draftBuy)
        }
    }

    fun onMarketSelected(marketType: MarketType, customName: String? = null) {
        val name = customName ?: marketType.displayName
        _uiState.update {
            it.copy(
                marketName = name,
                selectedMarketType = marketType
            )
        }
        autoSaveDraft()
    }

    fun onAddProduct(name: String, price: Double, quantity: Double) {
        if (name.isBlank() || price <= 0.0 || quantity <= 0.0) return

        val newProduct = Product(
            id = "${getCurrentEpochMillis()}_${_uiState.value.products.size}",
            name = name.trim(),
            price = price,
            quantity = quantity,
            total = price * quantity,
            isChecked = true
        )

        _uiState.update { current ->
            val updatedProducts = listOf(newProduct) + current.products
            current.copy(
                products = updatedProducts,
                totalAmount = updatedProducts.checkedTotal(),
                totalItems = updatedProducts.checkedCount()
            )
        }
        autoSaveDraft()
    }

    fun onToggleProductChecked(productId: String) {
        _uiState.update { current ->
            val updated = current.products.map { product ->
                if (product.id == productId) {
                    product.copy(isChecked = !product.isChecked)
                } else product
            }
            current.copy(
                products = updated,
                totalAmount = updated.checkedTotal(),
                totalItems = updated.checkedCount()
            )
        }
        autoSaveDraft()
    }

    fun onIncrementQuantity(productId: String) {
        _uiState.update { current ->
            val updated = current.products.map { product ->
                if (product.id == productId) {
                    val newQty = product.quantity + 1.0
                    product.copy(quantity = newQty, total = newQty * product.price)
                } else product
            }
            current.copy(
                products = updated,
                totalAmount = updated.checkedTotal(),
                totalItems = updated.checkedCount()
            )
        }
        autoSaveDraft()
    }

    fun onDecrementQuantity(productId: String) {
        _uiState.update { current ->
            val updated = current.products.mapNotNull { product ->
                if (product.id == productId) {
                    val newQty = product.quantity - 1.0
                    if (newQty <= 0.0) null
                    else product.copy(quantity = newQty, total = newQty * product.price)
                } else product
            }
            current.copy(
                products = updated,
                totalAmount = updated.checkedTotal(),
                totalItems = updated.checkedCount()
            )
        }
        autoSaveDraft()
    }

    fun onUpdateProduct(updatedProduct: Product) {
        _uiState.update { current ->
            val updated = current.products.map {
                if (it.id == updatedProduct.id) {
                    updatedProduct.copy(total = updatedProduct.price * updatedProduct.quantity)
                } else it
            }
            current.copy(
                products = updated,
                totalAmount = updated.checkedTotal(),
                totalItems = updated.checkedCount(),
                editingProduct = null
            )
        }
        autoSaveDraft()
    }

    fun onRemoveProduct(productId: String) {
        _uiState.update { current ->
            val updated = current.products.filter { it.id != productId }
            current.copy(
                products = updated,
                totalAmount = updated.checkedTotal(),
                totalItems = updated.checkedCount()
            )
        }
        autoSaveDraft()
    }

    fun onSetEditingProduct(product: Product?) {
        _uiState.update { it.copy(editingProduct = product) }
    }

    fun onUpdateSourceTemplateChanged(enabled: Boolean) {
        _uiState.update { it.copy(updateSourceTemplate = enabled) }
    }

    fun onSortOrderSelected(sortOrder: ProductSortOrder) {
        _uiState.update { it.copy(sortOrder = sortOrder) }
    }

    fun onShowPayDifferenceSheet(show: Boolean) {
        if (show && _uiState.value.totalItems == 0) {
            _uiState.update { it.copy(showEmptyProductsAlert = true) }
            return
        }
        _uiState.update { it.copy(showPayDifferenceSheet = show) }
    }

    fun onShowEmptyProductsAlert(show: Boolean) {
        _uiState.update { it.copy(showEmptyProductsAlert = show) }
    }

    fun onDiscardDraft() {
        viewModelScope.launch {
            discardDraftBuyUseCase()
            _uiState.update {
                AddProductUiState(draftId = "${getCurrentEpochMillis()}")
            }
        }
    }

    fun onCompletePurchase(paidAmount: Double) {
        val currentState = _uiState.value
        val checkedProducts = currentState.products.filter { it.isChecked }
        if (checkedProducts.isEmpty()) return

        val buyId = currentState.draftId.ifBlank { "${getCurrentEpochMillis()}" }
        val buy = Buy(
            id = buyId,
            marketName = currentState.marketName,
            dateEpochMillis = getCurrentEpochMillis(),
            products = checkedProducts,
            paidAmount = paidAmount,
            isCompleted = true,
            sourceTemplateId = currentState.sourceTemplateId
        )

        viewModelScope.launch {
            saveBuyUseCase(buy)
            val templateId = currentState.sourceTemplateId
            if (currentState.updateSourceTemplate && templateId != null) {
                syncTemplateFromPurchaseUseCase(
                    templateId = templateId,
                    marketName = currentState.marketName,
                    allCartProducts = currentState.products
                )
            }
            _uiState.update {
                it.copy(
                    showPayDifferenceSheet = false,
                    isSavedSuccess = true,
                    savedBuyId = buyId
                )
            }
        }
    }
}
