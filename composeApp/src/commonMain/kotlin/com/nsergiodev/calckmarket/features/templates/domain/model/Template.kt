package com.nsergiodev.calckmarket.features.templates.domain.model

import com.nsergiodev.calckmarket.features.addproduct.domain.model.MarketType
import kotlinx.serialization.Serializable

@Serializable
data class TemplateProduct(
    val id: String,
    val name: String,
    val price: Double,
    val quantity: Double
) {
    val total: Double
        get() = price * quantity
}

@Serializable
data class Template(
    val id: String,
    val name: String,
    val description: String,
    val tag: String,
    val marketName: String,
    val products: List<TemplateProduct>,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
) {
    val estimatedTotal: Double
        get() = products.sumOf { it.total }

    val productCount: Int
        get() = products.size

    val marketType: MarketType
        get() = MarketType.fromName(marketName)
}

object SuggestedTemplateTags {
    val defaults: List<String> = listOf(
        "Mensual",
        "Quincenal",
        "Semanal",
        "Hogar",
        "Asado",
        "Mascotas",
        "Frutas y Verduras"
    )
}
