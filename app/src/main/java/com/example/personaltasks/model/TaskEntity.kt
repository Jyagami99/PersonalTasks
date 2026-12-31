package com.example.personaltasks.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val deadline: String,
    val status: String,
    val deleted: Boolean = false,
    val priority: String = TaskPriority.MEDIUM.value
)
