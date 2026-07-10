//package com.example.todo.utils
//
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import com.example.todo.model.Task
//
//class ReminderReceiver : BroadcastReceiver() {
//
//    override fun onReceive(context: Context, intent: Intent) {
//        val taskId = intent.getLongExtra("task_id", 0)
//        val taskName = intent.getStringExtra("task_name") ?: ""
//        val taskDescription = intent.getStringExtra("task_description") ?: ""
//
//        val task = Task(
//            id = taskId,
//            name = taskName,
//            description = taskDescription
//        )
//
//        NotificationHelper.sendNotification(context, task)
//    }
//}