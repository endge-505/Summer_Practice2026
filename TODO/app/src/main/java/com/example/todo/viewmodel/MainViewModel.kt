package com.example.todo.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.model.Folder
import com.example.todo.model.Task
import com.example.todo.utils.DataManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import com.example.todo.utils.TaskNotificationReceiver

class MainViewModel(application: Application) : AndroidViewModel(application) {

    // Состояния для папок
    private val _folders = MutableStateFlow<List<Folder>>(emptyList())
    val folders: StateFlow<List<Folder>> = _folders.asStateFlow()

    // Состояния для выбранной даты
    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    // Состояния для задач на выбранную дату
    private val _tasksForDate = MutableStateFlow<List<Task>>(emptyList())
    val tasksForDate: StateFlow<List<Task>> = _tasksForDate.asStateFlow()

    // Состояния для редактируемой задачи
    private val _editingTask = MutableStateFlow<Task?>(null)
    val editingTask: StateFlow<Task?> = _editingTask.asStateFlow()

    // Состояния для показа экрана добавления задачи
    private val _showAddTaskScreen = MutableStateFlow(false)
    val showAddTaskScreen: StateFlow<Boolean> = _showAddTaskScreen.asStateFlow()

    // Состояния для выбранной папки (для фильтрации)
    private val _selectedFolderId = MutableStateFlow<Long?>(null)
    val selectedFolderId: StateFlow<Long?> = _selectedFolderId.asStateFlow()

    // Состояния для показа диалога добавления папки
    private val _showAddFolderDialog = MutableStateFlow(false)
    val showAddFolderDialog: StateFlow<Boolean> = _showAddFolderDialog.asStateFlow()

    // Состояния для текущей папки (для просмотра содержимого)
    private val _currentFolder = MutableStateFlow<Folder?>(null)
    val currentFolder: StateFlow<Folder?> = _currentFolder.asStateFlow()

    // Состояния для задач на сегодня
    val todayTasks: StateFlow<List<Task>> = _tasksForDate

    // Состояния для задач на неделю
    private val _weeklyTasks = MutableStateFlow<Map<String, List<Task>>>(emptyMap())
    val weeklyTasks: StateFlow<Map<String, List<Task>>> = _weeklyTasks.asStateFlow()

    // Состояния для задач на выбранную дату
    val tasksForSelectedDate: StateFlow<List<Task>> = _tasksForDate

    // ID канала уведомлений
    companion object {
        const val NOTIFICATION_CHANNEL_ID = "task_reminders"
        const val NOTIFICATION_CHANNEL_NAME = "Напоминания о задачах"
    }

    init {
        loadFolders()
        createNotificationChannel()
    }

    // Создание канала уведомлений
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о предстоящих задачах"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 250, 250)
            }

            val notificationManager = getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    // Загрузка папок из SharedPreferences
    fun loadFolders() {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val loadedFolders = DataManager.loadFolders(context)
            _folders.value = loadedFolders
            updateTasksForDate(_selectedDate.value)
            updateWeeklyTasks()
        }
    }

    // Установка выбранной даты
    fun setSelectedDate(timestamp: Long) {
        _selectedDate.value = timestamp
        updateTasksForDate(timestamp)
    }

    // Обновление задач для выбранной даты
    private fun updateTasksForDate(date: Long) {
        val tasks = _folders.value.flatMap { it.tasks }
            .filter { task ->
                task.deadline != null && isSameDay(task.deadline!!, date)
            }
            .sortedBy { it.startTime ?: Long.MAX_VALUE }
        _tasksForDate.value = tasks
    }

    // Обновление задач на неделю
    private fun updateWeeklyTasks() {
        val weekDays = (0..6).map {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_WEEK, it - c.get(Calendar.DAY_OF_WEEK) + Calendar.MONDAY)
            c.timeInMillis
        }

        val allTasks = _folders.value.flatMap { it.tasks }
        val filteredTasks = _selectedFolderId.value?.let { folderId ->
            allTasks.filter { it.folderId == folderId }
        } ?: allTasks

        val weekMap = weekDays.map { day ->
            val dayName = getDayName(day)
            val dayTasks = filteredTasks.filter {
                it.deadline != null && isSameDay(it.deadline!!, day)
            }.sortedBy { it.startTime ?: Long.MAX_VALUE }
            dayName to dayTasks
        }.toMap()

        _weeklyTasks.value = weekMap
    }

    // Получение задач на неделю (публичный метод)
    fun getTasksForWeek(): Map<String, List<Task>> {
        return _weeklyTasks.value
    }

    // Добавление новой задачи
    fun addTask(task: Task) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val updated = _folders.value.toMutableList()

            if (task.folderId != null) {
                val idx = updated.indexOfFirst { it.id == task.folderId }
                if (idx != -1) {
                    updated[idx].tasks.add(task)
                    println("✅ Task added to folder ${updated[idx].name}")
                }
            } else {
                var defaultFolder = updated.find { it.name == "Общее" }
                if (defaultFolder == null) {
                    defaultFolder = Folder(
                        id = System.currentTimeMillis(),
                        name = "Общее",
                        description = "",
                        color = 0xFFE1BEE7.toInt(),
                        tasks = mutableListOf()
                    )
                    updated.add(defaultFolder)
                }
                defaultFolder.tasks.add(task)
                println("✅ Task added to default folder")
            }

            _folders.value = updated
            DataManager.saveFolders(context, updated)
            println("💾 Folders saved: ${updated.size} folders")

            updateTasksForDate(_selectedDate.value)
            updateWeeklyTasks()

            if (task.deadline != null) {
                scheduleNotification(task)
            }
        }
    }

    // Обновление существующей задачи
    fun updateTask(updatedTask: Task) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val updatedFolders = _folders.value.map { folder ->
                folder.copy(
                    tasks = folder.tasks.map { task ->
                        if (task.id == updatedTask.id) updatedTask else task
                    }.toMutableList()
                )
            }.toMutableList()

            _folders.value = updatedFolders
            DataManager.saveFolders(context, updatedFolders)
            updateTasksForDate(_selectedDate.value)
            updateWeeklyTasks()

            // Перепланирование уведомления
            if (updatedTask.deadline != null) {
                scheduleNotification(updatedTask)
            }
        }
    }

    // Удаление задачи
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val updatedFolders = _folders.value.map { folder ->
                folder.copy(
                    tasks = folder.tasks.filter { it.id != task.id }.toMutableList()
                )
            }.toMutableList()

            _folders.value = updatedFolders
            DataManager.saveFolders(context, updatedFolders)
            updateTasksForDate(_selectedDate.value)
            updateWeeklyTasks()

            // Отмена уведомления
            cancelNotification(task)
        }
    }

    // Удаление папки
    fun deleteFolder(folder: Folder) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val updatedFolders = _folders.value.toMutableList().apply {
                remove(folder)
            }
            _folders.value = updatedFolders
            DataManager.saveFolders(context, updatedFolders)
            updateWeeklyTasks()
        }
    }

    // Добавление новой папки
    fun addFolder(folder: Folder) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val updatedFolders = _folders.value.toMutableList()
            updatedFolders.add(folder)
            _folders.value = updatedFolders
            DataManager.saveFolders(context, updatedFolders)
        }
    }

    // Установка редактируемой задачи
    fun setEditingTask(task: Task?) {
        _editingTask.value = task
        _showAddTaskScreen.value = true
    }

    // Закрытие экрана добавления задачи
    fun closeAddTaskScreen() {
        _showAddTaskScreen.value = false
        _editingTask.value = null
    }

    // Выбор папки для фильтрации
    fun selectFolderForFilter(folderId: Long?) {
        _selectedFolderId.value = folderId
        updateWeeklyTasks()
    }

    // Показать/скрыть диалог добавления папки
    fun setShowAddFolderDialog(show: Boolean) {
        _showAddFolderDialog.value = show
    }

    // Выбор папки для просмотра содержимого
    fun selectFolder(folder: Folder) {
        _currentFolder.value = folder
    }

    // Очистка текущей папки
    fun clearCurrentFolder() {
        _currentFolder.value = null
    }

    // Получение папки по ID
    fun getFolderById(folderId: Long): Folder? {
        return _folders.value.find { it.id == folderId }
    }

    // Планирование уведомления для задачи
    private fun scheduleNotification(task: Task) {
        val context = getApplication<Application>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Время уведомления (за 30 минут до дедлайна)
        val notificationTime = Calendar.getInstance().apply {
            timeInMillis = task.deadline ?: return
            add(Calendar.MINUTE, -30) // Уведомление за 30 минут
        }.timeInMillis

        // Если время уже прошло, не планируем
        if (notificationTime < System.currentTimeMillis()) return

        // Создание Intent для BroadcastReceiver
        val intent = Intent(context, TaskNotificationReceiver::class.java).apply {
            putExtra("task_id", task.id)
            putExtra("task_name", task.name)
            putExtra("task_description", task.description)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Планирование точного будильника
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    notificationTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                notificationTime,
                pendingIntent
            )
        }
    }

    // Отмена уведомления для задачи
    private fun cancelNotification(task: Task) {
        val context = getApplication<Application>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, TaskNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }

    // Проверка, является ли день сегодняшним
    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    // Получение названия дня недели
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
}