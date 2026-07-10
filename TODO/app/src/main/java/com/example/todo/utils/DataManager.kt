package com.example.todo.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.todo.model.Folder
import com.example.todo.model.Task
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object DataManager {
    private const val PREFS_NAME = "todo_prefs"
    private const val KEY_FOLDERS = "folders"

    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()

    // Инициализация
    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Сохранение папок
    fun saveFolders(context: Context, folders: List<Folder>) {
        initialize(context)
        val json = gson.toJson(folders)
        sharedPreferences.edit().putString(KEY_FOLDERS, json).apply()
    }

    // Загрузка папок
    fun loadFolders(context: Context): List<Folder> {
        initialize(context)
        val json = sharedPreferences.getString(KEY_FOLDERS, null)
        return if (json != null) {
            val type = object : TypeToken<List<Folder>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    // Очистка всех данных
    fun clearAll(context: Context) {
        initialize(context)
        sharedPreferences.edit().clear().apply()
    }
}