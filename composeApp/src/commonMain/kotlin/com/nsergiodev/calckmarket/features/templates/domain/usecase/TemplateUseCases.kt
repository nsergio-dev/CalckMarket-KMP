package com.nsergiodev.calckmarket.features.templates.domain.usecase

import com.nsergiodev.calckmarket.core.utils.getCurrentEpochMillis
import com.nsergiodev.calckmarket.features.addproduct.domain.model.Product
import com.nsergiodev.calckmarket.features.addproduct.domain.repository.AddProductRepository
import com.nsergiodev.calckmarket.features.home.domain.model.Buy
import com.nsergiodev.calckmarket.features.templates.domain.model.Template
import com.nsergiodev.calckmarket.features.templates.domain.model.TemplateProduct
import com.nsergiodev.calckmarket.features.templates.domain.repository.TemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GetTemplatesUseCase(
    private val repository: TemplateRepository
) {
    operator fun invoke(): Flow<List<Template>> = repository.getTemplates()
}

class GetTemplateByIdUseCase(
    private val repository: TemplateRepository
) {
    operator fun invoke(id: String): Flow<Template?> = repository.getTemplateById(id)
}

class SaveTemplateUseCase(
    private val repository: TemplateRepository
) {
    suspend operator fun invoke(template: Template) = repository.saveTemplate(template)
}

class DeleteTemplateUseCase(
    private val repository: TemplateRepository
) {
    suspend operator fun invoke(id: String) = repository.deleteTemplate(id)
}

class SaveBuyAsTemplateUseCase(
    private val repository: TemplateRepository
) {
    suspend operator fun invoke(
        buy: Buy,
        name: String,
        tag: String,
        description: String
    ) {
        val now = getCurrentEpochMillis()
        val templateId = "tpl_$now"
        val templateProducts = buy.products.mapIndexed { index, product ->
            TemplateProduct(
                id = "${templateId}_$index",
                name = product.name,
                price = product.price,
                quantity = product.quantity
            )
        }
        val template = Template(
            id = templateId,
            name = name.trim(),
            description = description.trim(),
            tag = tag.trim(),
            marketName = buy.marketName,
            products = templateProducts,
            createdAtEpochMillis = now,
            updatedAtEpochMillis = now
        )
        repository.saveTemplate(template)
    }
}

class StartBuyFromTemplateUseCase(
    private val addProductRepository: AddProductRepository
) {
    suspend operator fun invoke(template: Template) {
        addProductRepository.deleteDraftBuys()
        val now = getCurrentEpochMillis()
        val draftId = "$now"
        val draftProducts = template.products.mapIndexed { index, item ->
            Product(
                id = "${draftId}_tpl_$index",
                name = item.name,
                price = item.price,
                quantity = item.quantity,
                total = item.price * item.quantity,
                isChecked = false
            )
        }
        val draftBuy = Buy(
            id = draftId,
            marketName = template.marketName,
            dateEpochMillis = now,
            products = draftProducts,
            paidAmount = 0.0,
            isCompleted = false,
            sourceTemplateId = template.id
        )
        addProductRepository.saveBuy(draftBuy)
    }
}

class SyncTemplateFromPurchaseUseCase(
    private val repository: TemplateRepository
) {
    suspend operator fun invoke(
        templateId: String,
        marketName: String,
        allCartProducts: List<Product>
    ) {
        val existing = repository.getTemplateById(templateId).firstOrNull() ?: return
        val now = getCurrentEpochMillis()
        val updatedProducts = allCartProducts.mapIndexed { index, product ->
            TemplateProduct(
                id = "${templateId}_${now}_$index",
                name = product.name,
                price = product.price,
                quantity = product.quantity
            )
        }
        repository.saveTemplate(
            existing.copy(
                marketName = marketName,
                products = updatedProducts,
                updatedAtEpochMillis = now
            )
        )
    }
}
