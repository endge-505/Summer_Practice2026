package com.example.todo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.todo.model.Folder
import com.example.todo.model.Task
import com.example.todo.ui.theme.*
import com.example.todo.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyPlannerScreen(viewModel: MainViewModel) {
    val folders by viewModel.folders.collectAsState()
    val selectedFolderId by viewModel.selectedFolderId.collectAsState()
    val showAddFolderDialog by viewModel.showAddFolderDialog.collectAsState()
    val weeklyTasks = viewModel.getTasksForWeek()
    val dateFormat = SimpleDateFormat("dd MMM", Locale("ru"))

    val weekDays = (0..6).map {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_WEEK, it - c.get(Calendar.DAY_OF_WEEK) + Calendar.MONDAY)
        c.timeInMillis
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Заголовок
            Text(
                text = "Недельный планер",
                fontSize = 24.sp,
                fontWeight = FontWeight.W500,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Фильтр по папкам
            Text(
                text = "Фильтр по папкам",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    // Кнопка "Все папки"
                    FilterChip(
                        selected = selectedFolderId == null,
                        onClick = { viewModel.selectFolderForFilter(null) },
                        label = { Text("Все", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurpleLight,
                            selectedLabelColor = TextDark
                        )
                    )
                }

                items(folders) { folder ->
                    FilterChip(
                        selected = selectedFolderId == folder.id,
                        onClick = { viewModel.selectFolderForFilter(folder.id) },
                        label = { Text(folder.name, fontSize = 12.sp) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(folder.color), RoundedCornerShape(4.dp))
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurpleLight,
                            selectedLabelColor = TextDark
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Список задач по дням
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                weekDays.forEach { day ->
                    val dayName = getDayName(day)
                    val dayTasks = weeklyTasks[dayName] ?: emptyList()

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(Purple, RoundedCornerShape(4.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "$dayName, ${dateFormat.format(Date(day))}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.W500,
                                        color = TextDark
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (dayTasks.isEmpty()) {
                                    Text(
                                        "Нет задач",
                                        color = TextLight,
                                        fontSize = 14.sp
                                    )
                                } else {
                                    dayTasks.forEach { task ->
                                        Spacer(modifier = Modifier.height(4.dp))
                                        TaskItem(
                                            task = task,
                                            onCheckedChange = {
                                                viewModel.updateTask(task.copy(isCompleted = it))
                                            },
                                            onEditClick = { viewModel.setEditingTask(task) },
                                            onDeleteClick = { viewModel.deleteTask(task) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Кнопка добавления папки
        FloatingActionButton(
            onClick = { viewModel.setShowAddFolderDialog(true) },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            containerColor = PurpleSoft,
            contentColor = TextDark,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.CreateNewFolder, "Add folder")
        }

        // Кнопка добавления задачи
        FloatingActionButton(
            onClick = { viewModel.setEditingTask(null) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = PurpleLight,
            contentColor = TextDark,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Add, "Add task")
        }
    }

    // Диалог создания папки
    if (showAddFolderDialog) {
        AddFolderDialog(
            onDismiss = { viewModel.setShowAddFolderDialog(false) },
            onConfirm = { name, color ->
                val newFolder = Folder(
                    id = System.currentTimeMillis(),
                    name = name,
                    description = "",
                    color = color,
                    tasks = mutableListOf()
                )
                viewModel.addFolder(newFolder)
                viewModel.setShowAddFolderDialog(false)
            }
        )
    }
}

@Composable
fun AddFolderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var folderName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFFE1BEE7.toInt()) }

    val colors = listOf(
        0xFFE1BEE7.toInt(),
        0xFFB3E5FC.toInt(),
        0xFFC8E6C9.toInt(),
        0xFFFFF9C4.toInt(),
        0xFFFFCCBC.toInt(),
        0xFFD1C4E9.toInt()
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Новая папка",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W500,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Название папки") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple,
                        focusedLabelColor = Purple
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Цвет папки",
                    fontSize = 14.sp,
                    color = TextGray,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(color), RoundedCornerShape(12.dp))
                                .clickable { selectedColor = color }
                                .then(
                                    if (color == selectedColor)
                                        Modifier.border(3.dp, Purple, RoundedCornerShape(12.dp))
                                    else
                                        Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Отмена", color = TextGray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (folderName.isNotBlank()) {
                                onConfirm(folderName, selectedColor)
                            }
                        },
                        enabled = folderName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PurpleLight,
                            contentColor = TextDark
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Создать")
                    }
                }
            }
        }
    }
}

private fun getDayName(timestamp: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    return when(cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "Понедельник"
        Calendar.TUESDAY -> "Вторник"
        Calendar.WEDNESDAY -> "Среда"
        Calendar.THURSDAY -> "Четверг"
        Calendar.FRIDAY -> "Пятница"
        Calendar.SATURDAY -> "Суббота"
        else -> "Воскресенье"
    }
}