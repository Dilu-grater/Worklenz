package com.worklenz.mvp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: Int = 1,
    val category: String = "General",
    val dueDateMillis: Long? = null,
    val isCompleted: Boolean = false,
    val progress: Int = 0
)
