package com.example.personaltasks.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TaskValueTest {
    @Test fun unknownPriorityFallsBackToMedium() {
        assertEquals(TaskPriority.MEDIUM, TaskPriority.from("unexpected"))
    }

    @Test fun priorityParsingIgnoresCase() {
        assertEquals(TaskPriority.HIGH, TaskPriority.from("HIGH"))
    }

    @Test fun unknownStatusFallsBackToPending() {
        assertEquals(TaskStatus.PENDING, TaskStatus.from("unknown"))
    }

    @Test fun statusParsingIgnoresCase() {
        assertEquals(TaskStatus.COMPLETED, TaskStatus.from("COMPLETED"))
    }

    @Test fun taskHasStableDefaultsAndImmutableFields() {
        val task = Task()
        assertEquals("", task.id)
        assertEquals(false, task.deleted)
        assertEquals(TaskPriority.MEDIUM.value, task.priority)
    }
}
