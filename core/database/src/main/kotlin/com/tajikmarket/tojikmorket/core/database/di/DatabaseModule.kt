package com.tajikmarket.tojikmorket.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tajikmarket.tojikmorket.core.database.TojikMorketDatabase
import com.tajikmarket.tojikmorket.core.database.dao.ParcelDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val DATABASE_NAME = "tojik_morket.db"

private val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `parcels_new` (
                    `id` TEXT NOT NULL,
                    `tracking_code` TEXT NOT NULL,
                    `title` TEXT,
                    `sender_name` TEXT NOT NULL,
                    `sender_phone` TEXT NOT NULL,
                    `receiver_name` TEXT NOT NULL,
                    `receiver_phone` TEXT NOT NULL,
                    `image_url` TEXT NOT NULL,
                    `status` TEXT NOT NULL,
                    `notes` TEXT,
                    `failed_pickup_attempts` INTEGER NOT NULL,
                    `storage_days` INTEGER NOT NULL,
                    `daily_storage_fee` REAL NOT NULL,
                    `total_storage_cost` REAL NOT NULL,
                    `currency` TEXT NOT NULL,
                    `created_at` TEXT NOT NULL,
                    `updated_at` TEXT NOT NULL,
                    `delivered_at` TEXT,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO `parcels_new` (
                    `id`, `tracking_code`, `title`, `sender_name`, `sender_phone`,
                    `receiver_name`, `receiver_phone`, `image_url`, `status`, `notes`,
                    `failed_pickup_attempts`, `storage_days`, `daily_storage_fee`,
                    `total_storage_cost`, `currency`, `created_at`, `updated_at`, `delivered_at`
                )
                SELECT
                    `id`, `tracking_code`, NULL, `seller_name`, `seller_phone`,
                    `receiver_name`, `receiver_phone`, `image_url`, `status`, `notes`,
                    `failed_pickup_attempts`, `storage_days`, `daily_storage_fee`,
                    `total_storage_cost`, `currency`, `created_at`, `updated_at`, `delivered_at`
                FROM `parcels`
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE `parcels`")
            db.execSQL("ALTER TABLE `parcels_new` RENAME TO `parcels`")
        }
    }

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providesDatabase(
        @ApplicationContext context: Context,
    ): TojikMorketDatabase =
        Room
            .databaseBuilder(
                context = context,
                klass = TojikMorketDatabase::class.java,
                name = DATABASE_NAME,
            ).addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun providesParcelDao(database: TojikMorketDatabase): ParcelDao = database.parcelDao()
}
