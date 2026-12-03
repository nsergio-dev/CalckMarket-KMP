package com.nsergiodev.calckmarket.core.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val tag: String,
    val marketName: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)
