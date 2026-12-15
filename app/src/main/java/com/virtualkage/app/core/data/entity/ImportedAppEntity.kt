package com.virtualkage.app.core.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "imported_apps")
data class ImportedAppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val addedAtEpochMillis: Long,
    val pinnedToDesktop: Boolean = true,
    val pinnedToStart: Boolean = true,
    val pinnedToTaskbar: Boolean = false
)
