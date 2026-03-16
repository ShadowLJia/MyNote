package com.example.notepad

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

/**
 * 应用程序入口类
 * 负责全局初始化工作
 */
class NotepadApp : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // 初始化通知渠道（如果需要）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannel()
        }
    }

    /**
     * 创建通知渠道
     * 符合Android 8.0+的通知要求
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "记事本通知",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "记事本相关通知"
                enableVibration(false)
                enableLights(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "notepad_channel"
    }
}
