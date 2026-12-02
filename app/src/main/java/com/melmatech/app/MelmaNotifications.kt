package com.melmatech.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object MelmaNotifications {
    private const val CHANNEL_ID = "melmatech_alertes"
    private const val CHANNEL_NAME = "Alertes MelmaTech"

    fun initialiser(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alertes de stock, ventes et paiements de MelmaTech"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun notifierUneFois(context: Context, cle: String, titre: String, message: String) {
        val prefs = context.getSharedPreferences("melmatech_notifications", Context.MODE_PRIVATE)
        if (prefs.getBoolean(cle, false)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        initialiser(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titre)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(cle.hashCode(), notification)
        prefs.edit().putBoolean(cle, true).apply()
    }
}
