package com.example.personaltasks.model

interface TaskRepository {
    suspend fun getTasks(deleted: Boolean): List<Task>
    suspend fun createTask(task: Task): Task
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: String)
    suspend fun restoreTask(taskId: String)
}

class FirebaseTaskRepository(
    private val dataSource: TaskFirebase = TaskFirebase()
) : TaskRepository {
    override suspend fun getTasks(deleted: Boolean) = dataSource.getTasks(deleted)
    override suspend fun createTask(task: Task) = dataSource.addTask(task)
    override suspend fun updateTask(task: Task) = dataSource.updateTask(task)
    override suspend fun deleteTask(taskId: String) = dataSource.deleteTask(taskId)
    override suspend fun restoreTask(taskId: String) = dataSource.restoreTask(taskId)
}
