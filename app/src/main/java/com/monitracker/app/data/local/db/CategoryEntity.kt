package com.monitracker.app.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** `name` is unique — category seeds in migrations use INSERT OR IGNORE, which
 *  only deduplicates when this index exists (its absence caused duplicates). */
@Entity(tableName = "categories", indices = [Index(value = ["name"], unique = true)])
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val emoji: String = "📦",
    val sortOrder: Int = 0
)
