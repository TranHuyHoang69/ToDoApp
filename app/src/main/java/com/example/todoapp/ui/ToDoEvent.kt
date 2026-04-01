package com.example.todoapp.ui

import com.example.todoapp.model.Task

sealed class TodoEvent {
    data class OnTaskTitleChange(val value: String) : TodoEvent()
    data class OnToggleTask(val task: Task) : TodoEvent()
    data class OnDeleteTask(val task: Task) : TodoEvent()
    data class OnFilterChange(val filter: FilterType) : TodoEvent()

    data object OnAddTask : TodoEvent()
    data object OnDeleteDoneTask : TodoEvent()
    data object OnClearAllTask : TodoEvent()
    data object OnClearInput : TodoEvent()
}