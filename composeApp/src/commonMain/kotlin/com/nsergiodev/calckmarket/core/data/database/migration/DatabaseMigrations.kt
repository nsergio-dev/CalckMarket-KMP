package com.nsergiodev.calckmarket.core.data.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "ALTER TABLE buys ADD COLUMN sourceTemplateId TEXT DEFAULT NULL"
        )
        connection.execSQL(
            "ALTER TABLE products ADD COLUMN isChecked INTEGER NOT NULL DEFAULT 1"
        )
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `templates` (
                `id` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `tag` TEXT NOT NULL,
                `marketName` TEXT NOT NULL,
                `createdAtEpochMillis` INTEGER NOT NULL,
                `updatedAtEpochMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `template_products` (
                `id` TEXT NOT NULL,
                `templateId` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `price` REAL NOT NULL,
                `quantity` REAL NOT NULL,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`templateId`) REFERENCES `templates`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_template_products_templateId` ON `template_products` (`templateId`)"
        )
    }
}
