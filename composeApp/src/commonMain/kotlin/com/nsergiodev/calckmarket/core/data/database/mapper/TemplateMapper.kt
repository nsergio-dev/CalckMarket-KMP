package com.nsergiodev.calckmarket.core.data.database.mapper

import com.nsergiodev.calckmarket.core.data.database.entity.TemplateEntity
import com.nsergiodev.calckmarket.core.data.database.entity.TemplateProductEntity
import com.nsergiodev.calckmarket.core.data.database.model.TemplateWithProducts
import com.nsergiodev.calckmarket.features.templates.domain.model.Template
import com.nsergiodev.calckmarket.features.templates.domain.model.TemplateProduct

fun TemplateWithProducts.toDomain(): Template {
    return Template(
        id = template.id,
        name = template.name,
        description = template.description,
        tag = template.tag,
        marketName = template.marketName,
        products = products.map { it.toDomain() },
        createdAtEpochMillis = template.createdAtEpochMillis,
        updatedAtEpochMillis = template.updatedAtEpochMillis
    )
}

fun TemplateProductEntity.toDomain(): TemplateProduct {
    return TemplateProduct(
        id = id,
        name = name,
        price = price,
        quantity = quantity
    )
}

fun Template.toEntity(): Pair<TemplateEntity, List<TemplateProductEntity>> {
    val templateEntity = TemplateEntity(
        id = id,
        name = name,
        description = description,
        tag = tag,
        marketName = marketName,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    val productEntities = products.map { product ->
        TemplateProductEntity(
            id = product.id,
            templateId = id,
            name = product.name,
            price = product.price,
            quantity = product.quantity
        )
    }

    return Pair(templateEntity, productEntities)
}
