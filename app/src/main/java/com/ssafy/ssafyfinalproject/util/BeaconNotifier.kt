package com.ssafy.ssafyfinalproject.util

import android.annotation.SuppressLint
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ssafy.ssafyfinalproject.R

private const val BEACON_NOTIFICATION_CHANNEL_ID = "BEACON_CHANNEL_V2"

class BeaconNotifier(private val context: Context) {
    @SuppressLint("MissingPermission")
    fun show(message: String) {
        val builder = NotificationCompat.Builder(context, BEACON_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_home_black_24dp)
            .setContentTitle("비콘 감지")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
}
