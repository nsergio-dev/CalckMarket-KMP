package com.nsergiodev.calckmarket.features.addproduct.presentation.viewmodel

import com.nsergiodev.calckmarket.features.addproduct.domain.model.MarketType
import com.nsergiodev.calckmarket.features.addproduct.domain.model.Product

enum class ProductSortOrder(val label: String, val shortLabel: String) {
    ENTRY_ORDER("Orden de entrada", "Entrada"),
    ALPHABETICAL("Alfabético (A-Z)", "A-Z"),
    PRICE_ASC("Menor a mayor precio", "Precio ↑"),
    PRICE_DESC("Mayor a menor precio", "Precio ↓"),
    QUANTITY_ASC("Menor a mayor cantidad", "Cant. ↑"),
    QUANTITY_DESC("Mayor a menor cantidad", "Cant. ↓")
}

data class AddProductUiState(
    val draftId: String = "",
    val sourceTemplateId: String? = null,
    val updateSourceTemplate: Boolean = false,
    val marketName: String = MarketType.D1.displayName,
    val selectedMarketType: MarketType = MarketType.D1,
    val products: List<Product> = emptyList(),
    val sortOrder: ProductSortOrder = ProductSortOrder.ENTRY_ORDER,
    val totalAmount: Double = 0.0,
    val totalItems: Int = 0,
    val isFormValid: Boolean = false,
    val editingProduct: Product? = null,
    val showPayDifferenceSheet: Boolean = false,
    val showEmptyProductsAlert: Boolean = false,
    val isSavedSuccess: Boolean = false,
    val savedBuyId: String? = null
) {
    val isFromTemplate: Boolean
        get() = sourceTemplateId != null

    val displayedProducts: List<Product>
        get() = when (sortOrder) {
            ProductSortOrder.ENTRY_ORDER -> products
            ProductSortOrder.ALPHABETICAL -> products.sortedBy { it.name.lowercase() }
            ProductSortOrder.PRICE_ASC -> products.sortedBy { it.price }
            ProductSortOrder.PRICE_DESC -> products.sortedByDescending { it.price }
            ProductSortOrder.QUANTITY_ASC -> products.sortedBy { it.quantity }
            ProductSortOrder.QUANTITY_DESC -> products.sortedByDescending { it.quantity }
        }
}
