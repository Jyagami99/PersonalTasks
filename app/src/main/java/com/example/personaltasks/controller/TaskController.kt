package com.example.personaltasks.controller

import com.example.personaltasks.model.FirebaseTaskRepository
import com.example.personaltasks.model.Task
import com.example.personaltasks.model.TaskRepository

/** Compatibility façade for the XML Activities. Network failures are propagated to callers. */
class TaskController(
    private val repository: TaskRepository = FirebaseTaskRepository()
) {
    suspend fun insertTask(task: Task): Task = repository.createTask(task)
    suspend fun updateTask(task: Task) = repository.updateTask(task)
    suspend fun deleteTask(task: Task) = repository.deleteTask(task.id)
    suspend fun restoreTask(task: Task) = repository.restoreTask(task.id)
    suspend fun retrieveTasks(deleted: Boolean): List<Task> = repository.getTasks(deleted)
}
