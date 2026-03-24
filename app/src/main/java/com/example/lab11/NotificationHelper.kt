package com.example.lab11

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Person
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "break_reminder_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_SKIP = "action_skip"
        const val ACTION_SNOOZE = "action_snooze"

        private const val REQUEST_CODE_SKIP = 100
        private const val REQUEST_CODE_SNOOZE = 101
        private const val REQUEST_CODE_NOTIFICATION = 102
        private const val REQUEST_CODE_ALARM = 103

        const val GROUP_KEY_MESSAGES = "group_messages"
        const val GROUP_SUMMARY_ID = 1000

        const val CUSTOM_NOTIFICATION_ID = 2000
        const val ACTION_ACCEPT = "action_accept"
        const val ACTION_DECLINE = "action_decline"
        private const val REQUEST_CODE_ACCEPT = 200
        private const val REQUEST_CODE_DECLINE = 201

        const val CHAT_NOTIFICATION_ID = 3000
        const val ACTION_REPLY = "action_reply"
        private const val REQUEST_CODE_REPLY = 300
    }

    fun showBreakReminder() {
        if(!hasNotificationPermission()) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 
            REQUEST_CODE_NOTIFICATION, 
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val skipIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_SKIP
        }
        val skipPendingIntent = PendingIntent.getBroadcast(
            context, 
            REQUEST_CODE_SKIP, 
            skipIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val snoozeIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_SNOOZE
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, 
            REQUEST_CODE_SNOOZE, 
            snoozeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Время перерыва!")
            .setContentText("Вы работали достаточно. Пора отдохнуть 5 минут.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.ic_skip, "Пропустить", skipPendingIntent)
            .addAction(R.drawable.ic_snooze, "Отложить", snoozePendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleReminder(delayMinutes: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 
            REQUEST_CODE_ALARM, 
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val triggerTime = System.currentTimeMillis() + delayMinutes * 60 * 1000


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }


    fun showProgressNotification(progress: Int, total: Int = 100) {

        if (!hasNotificationPermission()) {
            return
        }


        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_NOTIFICATION,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )


        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Загрузка файла")
            .setContentText("Загружается документ...")
            .setProgress(total, progress, false)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(2, notification)
    }


    fun updateProgress(progress: Int, total: Int = 100) {
        if (!hasNotificationPermission()) {
            return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Загрузка файла")
            .setContentText("Загружается документ...")
            .setProgress(total, progress, false)
            .setOngoing(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(2, notification)
    }


    fun completeProgress() {
        if (!hasNotificationPermission()) {
            return
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Загрузка завершена!")
            .setContentText("Файл успешно загружен")
            .setProgress(0, 0, false)
            .setOngoing(false)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2, notification)


    }


    fun simulateDownload() {
        if (!hasNotificationPermission()) {
            return
        }


        showProgressNotification(0, 100)


        android.os.Handler(android.os.Looper.getMainLooper()).post(object : Runnable {
            var progress = 0

            override fun run() {
                progress += 10
                if (progress <= 100) {

                    updateProgress(progress, 100)

                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(this, 1000)
                } else {

                    completeProgress()
                }
            }
        })
    }

    fun showGroupedNotification(message: String, messageId: Int, groupKey: String = GROUP_KEY_MESSAGES) {
        if (!hasNotificationPermission()) {
            return
        }


        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("message", message)
            putExtra("message_id", messageId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            messageId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )


        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Новое сообщение")
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setGroup(groupKey)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(messageId, notification)


        updateGroupSummary(groupKey)
    }

    fun updateGroupSummary(groupKey: String) {
        if (!hasNotificationPermission()) {
            return
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


        val activeNotifications = notificationManager.activeNotifications

        var count = 0
        for (notification in activeNotifications) {
            if (notification.id != GROUP_SUMMARY_ID && notification.tag == null) {

                count++
            }
        }

        if (count == 0) {

            notificationManager.cancel(GROUP_SUMMARY_ID)
            return
        }


        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("show_all", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            GROUP_SUMMARY_ID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val summaryNotification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("📬 $count новых сообщений")
            .setContentText("Нажмите, чтобы прочитать все")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("У вас $count непрочитанных сообщений"))
            .setContentIntent(pendingIntent)
            .setGroup(groupKey)
            .setGroupSummary(true)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(GROUP_SUMMARY_ID, summaryNotification)
    }

    fun addTestMessages(count: Int = 3) {
        if (!hasNotificationPermission()) {
            return
        }

        clearGroupNotifications()


        for (i in 1..count) {
            val message = when (i) {
                1 -> "Привет! Как дела?"
                2 -> "Ты получил мое сообщение?"
                3 -> "Перезвони мне пожалуйста"
                4 -> "Встреча в 15:00"
                5 -> "Не забудь про отчет"
                else -> "Сообщение №$i"
            }

            showGroupedNotification(message, i, GROUP_KEY_MESSAGES)


            Thread.sleep(500)
        }
    }

    fun clearGroupNotifications() {
        if (!hasNotificationPermission()) {
            return
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val activeNotifications = notificationManager.activeNotifications


        for (notification in activeNotifications) {
            if (notification.id != GROUP_SUMMARY_ID) {
                notificationManager.cancel(notification.id)
            }
        }

        notificationManager.cancel(GROUP_SUMMARY_ID)
    }

    fun showCustomNotification() {
        if (!hasNotificationPermission()) {
            return
        }


        val remoteViews = RemoteViews(context.packageName, R.layout.custom_notification)


        remoteViews.setTextViewText(R.id.tv_title, "Встреча через 15 минут")
        remoteViews.setTextViewText(R.id.tv_subtitle, "Комната 405 · С докладом")
        remoteViews.setTextViewText(R.id.tv_time, "15:30")
        remoteViews.setTextViewText(R.id.tv_status, "● Скоро начнется")


        remoteViews.setTextColor(R.id.tv_status, android.graphics.Color.parseColor("#FF5722"))


        remoteViews.setImageViewResource(R.id.iv_avatar, R.drawable.ic_break)


        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("from_custom", true)
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context,
            CUSTOM_NOTIFICATION_ID,
            mainIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )


        val acceptIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_ACCEPT
        }
        val acceptPendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ACCEPT,
            acceptIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val declineIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_DECLINE
        }
        val declinePendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DECLINE,
            declineIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )


        remoteViews.setOnClickPendingIntent(R.id.btn_accept, acceptPendingIntent)
        remoteViews.setOnClickPendingIntent(R.id.btn_decline, declinePendingIntent)


        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setCustomContentView(remoteViews)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(true)
            .build()


        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(CUSTOM_NOTIFICATION_ID, notification)
    }

    fun showSimpleChatNotification() {
        if (!hasNotificationPermission()) return

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


        val chatMessages = """
        Анна (10 мин назад): Привет! Как дела?
        
        Анна (5 мин назад): Смотри, что я нашла! 📷
        
        Анна (1 мин назад): Тебе нравится?
    """.trimIndent()

        val bigTextStyle = NotificationCompat.BigTextStyle()
            .setBigContentTitle("💬 Чат с Анной")
            .bigText(chatMessages)
            .setSummaryText("3 новых сообщения")

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            CHAT_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val replyIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_REPLY
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REPLY,
            replyIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Анна")
            .setContentText("3 новых сообщения")
            .setStyle(bigTextStyle)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_menu_send, "Ответить", replyPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(CHAT_NOTIFICATION_ID, notification)
    }
}

