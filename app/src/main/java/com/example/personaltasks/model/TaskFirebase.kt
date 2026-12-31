package com.example.personaltasks.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Firestore data source. Tasks are scoped to users/{uid}/tasks.
 * Existing documents in the legacy top-level tasks collection require an explicit migration.
 */
class TaskFirebase(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun tasksCollection() =
        db.collection("users")
            .document(requireNotNull(auth.currentUser?.uid) {
                "An authenticated user is required to access tasks."
            })
            .collection("tasks")

    suspend fun addTask(task: Task): Task {
        val document = tasksCollection().document()
        val saved = task.copy(id = document.id, deleted = false)
        document.set(saved.toMap()).await()
        return saved
    }

    suspend fun updateTask(task: Task) {
        require(task.id.isNotBlank()) { "Task ID cannot be blank." }
        tasksCollection().document(task.id).set(task.toMap()).await()
    }

    suspend fun deleteTask(taskId: String) {
        require(taskId.isNotBlank()) { "Task ID cannot be blank." }
        tasksCollection().document(taskId).update("deleted", true).await()
    }

    suspend fun restoreTask(taskId: String) {
        require(taskId.isNotBlank()) { "Task ID cannot be blank." }
        tasksCollection().document(taskId).update("deleted", false).await()
    }

    suspend fun getTasks(deleted: Boolean): List<Task> =
        tasksCollection().whereEqualTo("deleted", deleted).get().await()
            .documents.mapNotNull { document ->
                document.toObject(Task::class.java)?.copy(id = document.id)
            }

    private fun Task.toMap(): Map<String, Any> = mapOf(
        "id" to id, "title" to title, "description" to description,
        "deadline" to deadline, "status" to status,
        "deleted" to deleted, "priority" to priority
    )
}
