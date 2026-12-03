package com.nsergiodev.calckmarket.core.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.nsergiodev.calckmarket.core.data.database.dao.BuyDao
import com.nsergiodev.calckmarket.core.data.database.dao.TemplateDao
import com.nsergiodev.calckmarket.core.data.database.entity.BuyEntity
import com.nsergiodev.calckmarket.core.data.database.entity.ProductEntity
import com.nsergiodev.calckmarket.core.data.database.entity.TemplateEntity
import com.nsergiodev.calckmarket.core.data.database.entity.TemplateProductEntity

const val DB_FILE_NAME = "calkmarket.db"

@Database(
    entities = [
        BuyEntity::class,
        ProductEntity::class,
        TemplateEntity::class,
        TemplateProductEntity::class
    ],
    version = 2,
    exportSchema = false
)
@ConstructedBy(CalkMarketDatabaseConstructor::class)
abstract class CalkMarketDatabase : RoomDatabase() {
    abstract fun buyDao(): BuyDao
    abstract fun templateDao(): TemplateDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object CalkMarketDatabaseConstructor : RoomDatabaseConstructor<CalkMarketDatabase> {
    override fun initialize(): CalkMarketDatabase
}
