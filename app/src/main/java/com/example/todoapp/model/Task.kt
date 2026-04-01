package com.example.todoapp.model

data class Task(
    var id: String = "",
    var title: String = "",
    var isDone: Boolean = false
)