package com.aritxonly.hydroaccount.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.aritxonly.hydroaccount.data.db.dao.RecordDao
import com.aritxonly.hydroaccount.data.db.entity.CategoryEntity
import com.aritxonly.hydroaccount.data.db.entity.RecordEntity

@Database(
    entities = [
        RecordEntity::class,
        CategoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
}