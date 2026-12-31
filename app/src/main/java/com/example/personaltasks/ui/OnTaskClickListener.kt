package com.example.personaltasks.ui

import com.example.personaltasks.model.Task

interface OnTaskClickListener {
    fun onTaskClick(task: Task)
    fun onRemoveClick(task: Task)
    fun onEditClick(task: Task)
}
