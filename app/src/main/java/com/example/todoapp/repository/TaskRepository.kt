package com.example.todoapp.repository

import com.example.todoapp.model.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class TaskRepository {

    private val database = FirebaseDatabase
        .getInstance("https://todoapp-firebase-de7da-default-rtdb.asia-southeast1.firebasedatabase.app")
        .getReference("tasks")

    fun listenTasks(onDataChanged: (List<Task>) -> Unit, onError: (String) -> Unit) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tasks = mutableListOf<Task>()
                for (child in snapshot.children) {
                    val task = child.getValue(Task::class.java)
                    if (task != null) tasks.add(task)
                }
                onDataChanged(tasks)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        })
    }

    fun addTask(title: String, onError: (String) -> Unit) {
        val id = database.push().key
        if (id == null) {
            onError("Không tạo được id task")
            return
        }

        val task = Task(
            id = id,
            title = title,
            isDone = false
        )

        database.child(id).setValue(task)
            .addOnFailureListener { onError(it.message ?: "Lỗi thêm công việc") }
    }

    fun updateTask(task: Task, onError: (String) -> Unit) {
        database.child(task.id).setValue(task)
            .addOnFailureListener { onError(it.message ?: "Lỗi cập nhật công việc") }
    }

    fun deleteTask(task: Task, onError: (String) -> Unit) {
        database.child(task.id).removeValue()
            .addOnFailureListener { onError(it.message ?: "Lỗi xóa công việc") }
    }

    fun deleteDoneTasks(tasks: List<Task>, onError: (String) -> Unit) {
        tasks.filter { it.isDone }.forEach { task ->
            database.child(task.id).removeValue()
                .addOnFailureListener { onError(it.message ?: "Lỗi xóa công việc hoàn thành") }
        }
    }

    fun clearAllTasks(tasks: List<Task>, onError: (String) -> Unit) {
        tasks.forEach { task ->
            database.child(task.id).removeValue()
                .addOnFailureListener { onError(it.message ?: "Lỗi xóa tất cả công việc") }
        }
    }
}