package com.example.todo.model

import java.io.Serializable

data class Folder(
    val id: Long,
    val name: String,
    val description: String = "",
    val color: Int = 0xFFE1BEE7.toInt(),
    val tasks: MutableList<Task> = mutableListOf()
) : Serializable {
    fun getTaskCount(): Int = tasks.size
    fun getCompletedCount(): Int = tasks.count { it.isCompleted }
}