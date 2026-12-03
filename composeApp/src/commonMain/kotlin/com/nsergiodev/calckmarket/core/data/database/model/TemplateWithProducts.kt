package com.nsergiodev.calckmarket.core.data.database.model

import androidx.room.Embedded
import androidx.room.Relation
import com.nsergiodev.calckmarket.core.data.database.entity.TemplateEntity
import com.nsergiodev.calckmarket.core.data.database.entity.TemplateProductEntity

data class TemplateWithProducts(
    @Embedded val template: TemplateEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "templateId"
    )
    val products: List<TemplateProductEntity>
)
