package com.nsergiodev.calckmarket.features.templates.domain.repository

import com.nsergiodev.calckmarket.features.templates.domain.model.Template
import kotlinx.coroutines.flow.Flow

interface TemplateRepository {
    fun getTemplates(): Flow<List<Template>>
    fun getTemplateById(id: String): Flow<Template?>
    suspend fun saveTemplate(template: Template)
    suspend fun deleteTemplate(id: String)
}
