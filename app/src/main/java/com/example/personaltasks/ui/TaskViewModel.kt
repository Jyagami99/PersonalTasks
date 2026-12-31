package com.example.personaltasks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personaltasks.model.FirebaseTaskRepository
import com.example.personaltasks.model.Task
import com.example.personaltasks.model.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class TaskViewModel(
    private val repository: TaskRepository = FirebaseTaskRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    fun loadTasks(deleted: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching { repository.getTasks(deleted) }
                .onSuccess { _uiState.value = TaskUiState(tasks = it) }
                .onFailure {
                    _uiState.value = TaskUiState(
                        error = it.localizedMessage ?: "Unable to load tasks."
                    )
                }
        }
    }

    fun saveTask(task: Task, onFinished: (Result<Task>) -> Unit) {
        viewModelScope.launch {
            runCatching {
                if (task.id.isBlank()) repository.createTask(task)
                else {
                    repository.updateTask(task)
                    task
                }
            }.also(onFinished)
        }
    }

    fun deleteTask(task: Task, onFinished: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch { runCatching { repository.deleteTask(task.id) }.also(onFinished) }
    }

    fun restoreTask(task: Task, onFinished: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch { runCatching { repository.restoreTask(task.id) }.also(onFinished) }
    }
}
