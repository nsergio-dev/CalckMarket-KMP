package com.nsergiodev.calckmarket.features.templates.data.repository

import com.nsergiodev.calckmarket.core.data.database.dao.TemplateDao
import com.nsergiodev.calckmarket.core.data.database.mapper.toDomain
import com.nsergiodev.calckmarket.core.data.database.mapper.toEntity
import com.nsergiodev.calckmarket.features.templates.domain.model.Template
import com.nsergiodev.calckmarket.features.templates.domain.repository.TemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TemplateRepositoryImpl(
    private val templateDao: TemplateDao
) : TemplateRepository {

    override fun getTemplates(): Flow<List<Template>> {
        return templateDao.getAllTemplates().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getTemplateById(id: String): Flow<Template?> {
        return templateDao.getTemplateById(id).map { it?.toDomain() }
    }

    override suspend fun saveTemplate(template: Template) {
        val (entity, products) = template.toEntity()
        templateDao.insertTemplateWithProducts(entity, products)
    }

    override suspend fun deleteTemplate(id: String) {
        templateDao.deleteTemplateById(id)
    }
}
