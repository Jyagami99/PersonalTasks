package com.example.personaltasks.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/** Local persistence contract retained for a future offline-first implementation. */
@Dao
interface TaskDao {
    @Insert suspend fun createTask(task: TaskEntity): Long
    @Update suspend fun updateTask(task: TaskEntity): Int
    @Delete suspend fun deleteTask(task: TaskEntity): Int

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun retrieveTask(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks")
    suspend fun retrieveTasks(): List<TaskEntity>
}
