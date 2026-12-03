package com.nsergiodev.calckmarket.features.templates.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nsergiodev.calckmarket.core.utils.getCurrentEpochMillis
import com.nsergiodev.calckmarket.features.addproduct.domain.model.MarketType
import com.nsergiodev.calckmarket.features.addproduct.domain.model.Product
import com.nsergiodev.calckmarket.features.templates.domain.model.SuggestedTemplateTags
import com.nsergiodev.calckmarket.features.templates.domain.model.Template
import com.nsergiodev.calckmarket.features.templates.domain.model.TemplateProduct
import com.nsergiodev.calckmarket.features.templates.domain.usecase.GetTemplateByIdUseCase
import com.nsergiodev.calckmarket.features.templates.domain.usecase.SaveTemplateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemplateEditorUiState(
    val templateId: String? = null,
    val createdAtEpochMillis: Long? = null,
    val name: String = "",
    val description: String = "",
    val tag: String = SuggestedTemplateTags.defaults.first(),
    val marketName: String = MarketType.OLIMPICA.displayName,
    val selectedMarketType: MarketType = MarketType.OLIMPICA,
    val products: List<Product> = emptyList(),
    val editingProduct: Product? = null,
    val nameError: Boolean = false,
    val productsError: Boolean = false,
    val isLoaded: Boolean = false
) {
    val isEditing: Boolean
        get() = templateId != null

    val estimatedTotal: Double
        get() = products.sumOf { it.total }
}

class TemplateEditorViewModel(
    private val templateId: String?,
    private val getTemplateByIdUseCase: GetTemplateByIdUseCase,
    private val saveTemplateUseCase: SaveTemplateUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TemplateEditorUiState(templateId = templateId))
    val uiState: StateFlow<TemplateEditorUiState> = _uiState.asStateFlow()

    fun loadIfNeeded() {
        if (_uiState.value.isLoaded) return
        if (templateId == null) {
            _uiState.update { it.copy(isLoaded = true) }
            return
        }
        viewModelScope.launch {
            val existing = getTemplateByIdUseCase(templateId).firstOrNull()
            if (existing != null) {
                _uiState.update {
                    it.copy(
                        templateId = existing.id,
                        createdAtEpochMillis = existing.createdAtEpochMillis,
                        name = existing.name,
                        description = existing.description,
                        tag = existing.tag,
                        marketName = existing.marketName,
                        selectedMarketType = existing.marketType,
                        products = existing.products.map { item ->
                            Product(
                                id = item.id,
                                name = item.name,
                                price = item.price,
                                quantity = item.quantity,
                                total = item.total,
                                isChecked = true
                            )
                        },
                        isLoaded = true
                    )
                }
            } else {
                _uiState.update { it.copy(isLoaded = true) }
            }
        }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, nameError = false) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onTagChanged(value: String) {
        _uiState.update { it.copy(tag = value) }
    }

    fun onMarketSelected(marketType: MarketType, customName: String? = null) {
        _uiState.update {
            it.copy(
                selectedMarketType = marketType,
                marketName = customName ?: marketType.displayName
            )
        }
    }

    fun onAddProduct(name: String, price: Double, quantity: Double) {
        if (name.isBlank() || price <= 0.0 || quantity <= 0.0) return
        val newProduct = Product(
            id = "tp_${getCurrentEpochMillis()}_${_uiState.value.products.size}",
            name = name.trim(),
            price = price,
            quantity = quantity,
            total = price * quantity,
            isChecked = true
        )
        _uiState.update { current ->
            current.copy(
                products = listOf(newProduct) + current.products,
                productsError = false
            )
        }
    }

    fun onIncrementQuantity(productId: String) {
        _uiState.update { current ->
            current.copy(
                products = current.products.map { product ->
                    if (product.id == productId) {
                        val qty = product.quantity + 1.0
                        product.copy(quantity = qty, total = qty * product.price)
                    } else product
                }
            )
        }
    }

    fun onDecrementQuantity(productId: String) {
        _uiState.update { current ->
            current.copy(
                products = current.products.mapNotNull { product ->
                    if (product.id == productId) {
                        val qty = product.quantity - 1.0
                        if (qty <= 0.0) null else product.copy(quantity = qty, total = qty * product.price)
                    } else product
                }
            )
        }
    }

    fun onRemoveProduct(productId: String) {
        _uiState.update { current ->
            current.copy(products = current.products.filterNot { it.id == productId })
        }
    }

    fun onSetEditingProduct(product: Product?) {
        _uiState.update { it.copy(editingProduct = product) }
    }

    fun onUpdateProduct(updated: Product) {
        _uiState.update { current ->
            current.copy(
                products = current.products.map { item ->
                    if (item.id == updated.id) {
                        updated.copy(total = updated.price * updated.quantity)
                    } else item
                },
                editingProduct = null
            )
        }
    }

    fun onSaveTemplate(onSaved: () -> Unit) {
        val current = _uiState.value
        val nameInvalid = current.name.isBlank()
        val productsInvalid = current.products.isEmpty()

        if (nameInvalid || productsInvalid) {
            _uiState.update {
                it.copy(nameError = nameInvalid, productsError = productsInvalid)
            }
            return
        }

        viewModelScope.launch {
            val now = getCurrentEpochMillis()
            val id = current.templateId ?: "tpl_$now"
            val template = Template(
                id = id,
                name = current.name.trim(),
                description = current.description.trim(),
                tag = current.tag.trim().ifBlank { SuggestedTemplateTags.defaults.first() },
                marketName = current.marketName,
                products = current.products.mapIndexed { index, item ->
                    TemplateProduct(
                        id = "${id}_${now}_$index",
                        name = item.name,
                        price = item.price,
                        quantity = item.quantity
                    )
                },
                createdAtEpochMillis = current.createdAtEpochMillis ?: now,
                updatedAtEpochMillis = now
            )
            saveTemplateUseCase(template)
            onSaved()
        }
    }
}
