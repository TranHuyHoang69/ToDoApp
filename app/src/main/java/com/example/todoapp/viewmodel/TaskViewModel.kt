package com.example.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.todoapp.model.Task
import com.example.todoapp.repository.TaskRepository
import com.example.todoapp.ui.FilterType
import com.example.todoapp.ui.TodoEvent
import com.example.todoapp.ui.TodoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class TodoViewModel : ViewModel() {

    private val repository = TaskRepository()

    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState

    init {
        repository.listenTasks(
            onDataChanged = { tasks ->
                _uiState.update { it.copy(tasks = tasks) }
            },
            onError = { message ->
                _uiState.update { it.copy(errorMessage = message) }
            }
        )
    }

    fun onEvent(event: TodoEvent) {
        when (event) {
            is TodoEvent.OnTaskTitleChange -> {
                _uiState.update {
                    it.copy(
                        taskTitle = event.value,
                        errorMessage = ""
                    )
                }
            }

            is TodoEvent.OnAddTask -> {
                val currentState = _uiState.value
                val trimmedTitle = currentState.taskTitle.trim()

                val error = when {
                    trimmedTitle.isEmpty() -> "Không được để trống công việc"
                    currentState.tasks.any { task ->
                        task.title.equals(trimmedTitle, ignoreCase = true)
                    } -> "Công việc đã tồn tại"
                    else -> ""
                }

                if (error.isNotEmpty()) {
                    _uiState.update { it.copy(errorMessage = error) }
                    return
                }

                repository.addTask(
                    title = trimmedTitle,
                    onError = { message ->
                        _uiState.update { it.copy(errorMessage = message) }
                    }
                )

                _uiState.update {
                    it.copy(
                        taskTitle = "",
                        errorMessage = ""
                    )
                }
            }

            is TodoEvent.OnToggleTask -> {
                val updatedTask = event.task.copy(isDone = !event.task.isDone)
                repository.updateTask(
                    task = updatedTask,
                    onError = { message ->
                        _uiState.update { it.copy(errorMessage = message) }
                    }
                )
            }

            is TodoEvent.OnDeleteTask -> {
                repository.deleteTask(
                    task = event.task,
                    onError = { message ->
                        _uiState.update { it.copy(errorMessage = message) }
                    }
                )
            }

            is TodoEvent.OnFilterChange -> {
                _uiState.update { it.copy(filter = event.filter) }
            }

            is TodoEvent.OnDeleteDoneTask -> {
                repository.deleteDoneTasks(
                    tasks = _uiState.value.tasks,
                    onError = { message ->
                        _uiState.update { it.copy(errorMessage = message) }
                    }
                )
            }

            is TodoEvent.OnClearAllTask -> {
                repository.clearAllTasks(
                    tasks = _uiState.value.tasks,
                    onError = { message ->
                        _uiState.update { it.copy(errorMessage = message) }
                    }
                )
            }

            is TodoEvent.OnClearInput -> {
                _uiState.update {
                    it.copy(
                        taskTitle = "",
                        errorMessage = ""
                    )
                }
            }
        }
    }
}