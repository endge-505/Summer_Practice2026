package com.example.todo

import android.app.Application
import com.example.todo.utils.DataManager

class TodoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DataManager.initialize(this)
    }
}