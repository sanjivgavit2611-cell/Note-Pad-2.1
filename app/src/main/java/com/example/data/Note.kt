package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "General",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isTrashing: Boolean = false,
    val colorIndex: Int = 0, // 0: Clear, 1: Sapphire, 2: Emerald, 3: Amber, 4: Amethyst, 5: Ruby
    val checklistJson: String = "", // JSON array string or pipe-separated item list
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ChecklistItem(
    val id: String,
    val text: String,
    val isDone: Boolean = false
)
