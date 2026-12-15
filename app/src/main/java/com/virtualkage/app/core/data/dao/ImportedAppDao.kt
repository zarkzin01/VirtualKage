package com.virtualkage.app.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.virtualkage.app.core.data.entity.ImportedAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ImportedAppDao {
    @Query("SELECT * FROM imported_apps ORDER BY label COLLATE NOCASE")
    fun observeAll(): Flow<List<ImportedAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(app: ImportedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(apps: List<ImportedAppEntity>)

    @Query("DELETE FROM imported_apps WHERE packageName = :packageName")
    suspend fun remove(packageName: String)

    @Query("SELECT EXISTS(SELECT 1 FROM imported_apps WHERE packageName = :packageName)")
    suspend fun contains(packageName: String): Boolean
}
