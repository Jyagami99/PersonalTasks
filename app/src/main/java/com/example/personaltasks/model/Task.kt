package com.example.personaltasks.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val deadline: String = "",
    val status: String = TaskStatus.PENDING.value,
    val deleted: Boolean = false,
    val priority: String = TaskPriority.MEDIUM.value
) : Parcelable

enum class TaskPriority(val value: String) {
    HIGH("high"), MEDIUM("medium"), LOW("low");

    companion object {
        fun from(value: String?): TaskPriority =
            entries.firstOrNull { it.value.equals(value, true) } ?: MEDIUM
    }
}

enum class TaskStatus(val value: String) {
    PENDING("pending"), IN_PROGRESS("in_progress"), COMPLETED("completed");

    companion object {
        fun from(value: String?): TaskStatus =
            entries.firstOrNull { it.value.equals(value, true) } ?: PENDING
    }
}
