package com.example.todo.model

import java.io.Serializable

data class Task(
    val id: Long,
    val name: String,
    val description: String = "",
    val deadline: Long? = null,
    val startTime: Long? = null,
    val endTime: Long? = null,
    val emoji: String = "",
    val noteColor: Int = 0xFFFFFFFF.toInt(),
    val isCompleted: Boolean = false,
    val folderId: Long? = null
) : Serializable {
    fun getDisplayText(): String {
        return name
    }

    fun getStartTimeString(): String {
        return startTime?.let {
            java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date(it))
        } ?: ""
    }
}