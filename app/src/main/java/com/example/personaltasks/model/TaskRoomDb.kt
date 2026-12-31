package com.example.personaltasks.model

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TaskEntity::class], version = 1, exportSchema = true)
abstract class TaskRoomDb : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
