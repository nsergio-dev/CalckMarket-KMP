package com.nsergiodev.calckmarket.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.nsergiodev.calckmarket.core.data.database.entity.TemplateEntity
import com.nsergiodev.calckmarket.core.data.database.entity.TemplateProductEntity
import com.nsergiodev.calckmarket.core.data.database.model.TemplateWithProducts
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {

    @Transaction
    @Query("SELECT * FROM templates ORDER BY updatedAtEpochMillis DESC")
    fun getAllTemplates(): Flow<List<TemplateWithProducts>>

    @Transaction
    @Query("SELECT * FROM templates WHERE id = :id LIMIT 1")
    fun getTemplateById(id: String): Flow<TemplateWithProducts?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplateProducts(products: List<TemplateProductEntity>)

    @Query("DELETE FROM template_products WHERE templateId = :templateId")
    suspend fun deleteProductsByTemplateId(templateId: String)

    @Transaction
    suspend fun insertTemplateWithProducts(
        template: TemplateEntity,
        products: List<TemplateProductEntity>
    ) {
        insertTemplate(template)
        deleteProductsByTemplateId(template.id)
        if (products.isNotEmpty()) {
            insertTemplateProducts(products)
        }
    }

    @Query("DELETE FROM templates WHERE id = :id")
    suspend fun deleteTemplateById(id: String)
}
