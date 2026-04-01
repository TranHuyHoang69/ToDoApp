package com.example.todoapp.ui

import com.example.todoapp.model.Task

enum class FilterType {
    ALL, DONE, TODO
}

data class TodoUiState(
    val tasks: List<Task> = emptyList(),
    val taskTitle: String = "",
    val errorMessage: String = "",
    val filter: FilterType = FilterType.ALL
) {
    val filteredTasks: List<Task>
        get() = when (filter) {
            FilterType.ALL -> tasks
            FilterType.DONE -> tasks.filter { it.isDone }
            FilterType.TODO -> tasks.filter { !it.isDone }
        }

    val emptyMessage: String
        get() = when (filter) {
            FilterType.ALL -> "Chưa có công việc nào"
            FilterType.DONE -> "Không có công việc nào hoàn thành"
            FilterType.TODO -> "Không có công việc nào chưa hoàn thành"
        }

    val totalCount: Int
        get() = tasks.size

    val doneCount: Int
        get() = tasks.count { it.isDone }

    val todoCount: Int
        get() = tasks.count { !it.isDone }
}