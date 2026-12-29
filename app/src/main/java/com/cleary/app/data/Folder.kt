package com.cleary.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Top-level container. A Folder holds any number of Decks (card decks and/or quiz decks).
 */
@Entity(tableName = "folders")
data class Folder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    // Default applied to new decks created inside this folder; each deck can override it.
    val defaultScoringEnabled: Boolean = true,
    // Cover photo file name (see PhotoStore); null = the default folder icon.
    val coverImage: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
