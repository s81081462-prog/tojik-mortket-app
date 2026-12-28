package com.tajikmarket.tojikmorket.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tajikmarket.tojikmorket.core.database.dao.ParcelDao
import com.tajikmarket.tojikmorket.core.database.entity.ParcelEntity

@Database(
    entities = [ParcelEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class TojikMorketDatabase : RoomDatabase() {
    abstract fun parcelDao(): ParcelDao
}
