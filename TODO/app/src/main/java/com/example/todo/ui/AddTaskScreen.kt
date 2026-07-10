package com.example.todo.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todo.model.Task
import com.example.todo.ui.theme.Purple
import com.example.todo.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(viewModel: MainViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val editingTask by viewModel.editingTask.collectAsState()
    var name by remember { mutableStateOf(editingTask?.name ?: "") }
    var description by remember { mutableStateOf(editingTask?.description ?: "") }
    var deadline by remember { mutableStateOf(editingTask?.deadline ?: System.currentTimeMillis()) }
    var startTime by remember { mutableStateOf(editingTask?.startTime) }
    var endTime by remember { mutableStateOf(editingTask?.endTime) }
    var color by remember { mutableStateOf(editingTask?.noteColor ?: 0xFFFFFFFF.toInt()) }

    val colors = listOf(
        0xFFFFFFFF.toInt(),
        0xFFF3E5F5.toInt(),
        0xFFE1BEE7.toInt(),
        0xFFCE93D8.toInt(),
        0xFFBA68C8.toInt(),
    )

    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale("ru"))
    val timeFormat = SimpleDateFormat("HH:mm", Locale("ru"))

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close")
                }
                Text(
                    "Заметка",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    val task = Task(
                        id = editingTask?.id ?: System.currentTimeMillis(),
                        name = name.ifEmpty { "Без названия" },
                        description = description,
                        deadline = deadline,
                        startTime = startTime,
                        endTime = endTime,
                        emoji = "",
                        noteColor = color,
                        isCompleted = editingTask?.isCompleted ?: false,
                        folderId = editingTask?.folderId
                    )
                    if (editingTask == null) {
                        viewModel.addTask(task)
                    } else {
                        viewModel.updateTask(task)
                    }
                    onDismiss()
                }) {
                    Icon(Icons.Default.Check, "Save", tint = Purple)                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple,
                    focusedLabelColor = Purple
                )
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple,
                    focusedLabelColor = Purple
                )
            )

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val calendar = Calendar.getInstance().apply { timeInMillis = deadline }
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val selectedCalendar = Calendar.getInstance().apply {
                                    set(Calendar.YEAR, year)
                                    set(Calendar.MONTH, month)
                                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                }
                                deadline = selectedCalendar.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(12.dp)
            ) {
                Icon(Icons.Default.CalendarToday, "Date", tint = Purple)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Дата дедлайна", fontSize = 12.sp, color = Color.Gray)
                    Text(dateFormat.format(Date(deadline)), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, "Select", tint = Purple)
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = startTime ?: System.currentTimeMillis()
                        }
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                val selectedCalendar = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                                    set(Calendar.MINUTE, minute)
                                    set(Calendar.SECOND, 0)
                                }
                                startTime = selectedCalendar.timeInMillis
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                        ).show()
                    }
                    .padding(12.dp)
            ) {
                Icon(Icons.Default.AccessTime, "Start", tint = Purple)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Время начала", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        startTime?.let { timeFormat.format(Date(it)) } ?: "Не указано",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, "Select", tint = Purple)
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = endTime ?: System.currentTimeMillis()
                        }
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                val selectedCalendar = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                                    set(Calendar.MINUTE, minute)
                                    set(Calendar.SECOND, 0)
                                }
                                endTime = selectedCalendar.timeInMillis
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                        ).show()
                    }
                    .padding(12.dp)
            ) {
                Icon(Icons.Default.AccessTime, "End", tint = Purple)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Время окончания", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        endTime?.let { timeFormat.format(Date(it)) } ?: "Не указано",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, "Select", tint = Purple)
            }

            Spacer(Modifier.height(16.dp))

            Text("Цвет заметки", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colors.forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(c), RoundedCornerShape(12.dp))
                            .clickable { color = c }
                            .then(
                                if (c == color)
                                    Modifier.border(3.dp, Purple, RoundedCornerShape(12.dp))
                                else
                                    Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                            )
                    )
                }
            }
        }
    }
}