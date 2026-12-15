package com.virtualkage.app.core.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.virtualkage.app.core.data.dao.ImportedAppDao
import com.virtualkage.app.core.data.entity.ImportedAppEntity

@Database(
    entities = [ImportedAppEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun importedAppDao(): ImportedAppDao
}
