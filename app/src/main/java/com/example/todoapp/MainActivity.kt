package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.model.Task
import com.example.todoapp.ui.FilterType
import com.example.todoapp.ui.TodoEvent
import com.example.todoapp.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                TodoScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    viewModel: TodoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Todo App") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("Tổng số task: ${uiState.totalCount}")
            Text("Đã hoàn thành: ${uiState.doneCount}")
            Text("Chưa hoàn thành: ${uiState.todoCount}")

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = uiState.taskTitle,
                onValueChange = {
                    viewModel.onEvent(TodoEvent.OnTaskTitleChange(it))
                },
                label = { Text("Nhập công việc") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.errorMessage.isNotEmpty(),
                supportingText = {
                    if (uiState.errorMessage.isNotEmpty()) {
                        Text(
                            text = uiState.errorMessage,
                            color = Color.Red
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnAddTask) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Thêm công việc")
                }

                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnClearInput) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xóa input")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnClearAllTask) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xóa tất cả")
                }

                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnDeleteDoneTask) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xóa đã xong")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnFilterChange(FilterType.ALL)) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = Color.Black,
                        containerColor = if (uiState.filter == FilterType.ALL) Color.Gray else Color.Green
                    )
                ) {
                    Text("ALL")
                }

                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnFilterChange(FilterType.DONE)) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = Color.Black,
                        containerColor = if (uiState.filter == FilterType.DONE) Color.Gray else Color.Green
                    )
                ) {
                    Text("DONE")
                }

                Button(
                    onClick = { viewModel.onEvent(TodoEvent.OnFilterChange(FilterType.TODO)) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = Color.Black,
                        containerColor = if (uiState.filter == FilterType.TODO) Color.Gray else Color.Green
                    )
                ) {
                    Text("TODO")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.filteredTasks.isEmpty()) {
                Text(uiState.emptyMessage)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.filteredTasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            onToggle = {
                                viewModel.onEvent(TodoEvent.OnToggleTask(task))
                            },
                            onDelete = {
                                viewModel.onEvent(TodoEvent.OnDeleteTask(task))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = if (task.isDone) "✔ ${task.title}" else task.title
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggle,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (task.isDone) "Hoàn tác" else "Xong")
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xóa")
                }
            }
        }
    }
}