package com.ssafy.ssafyfinalproject.util


import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity

private const val TAG = "MyFirebaseMsgSvc_싸피"

class MyFirebaseMessageService : FirebaseMessagingService() {
    // 새로운 토큰이 생성될 때 마다 해당 콜백이 호출된다.
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "onNewToken: $token")
        // 새로운 토큰 수신 시 서버로 전송
        UserSessionStore(this).getUserId()?.let { user ->
            MenuActivity.uploadToken(user,token)
            Log.d(TAG, "onNewToken: 서버로 fcm토큰 전송함")
        }

    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"]
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"]
        val data = remoteMessage.data
        if (data.isNotEmpty()) {
            Log.d(TAG, "data.message: $data")
        }

        Log.d(TAG, "FCM 수신 title=$title body=$body")


        val store = NotificationStore(this)
        store.addNotification(title, body)

        // 🔥 포그라운드에서도 직접 알림 띄우기
        val actionType = data["actionType"]
            ?: data["data1"]
            ?: data["navigate_to"]
        val dataValueRaw = data["itemId"]
            ?: data["data2"]
            ?: data["data_value"]
        val dataValue = dataValueRaw?.toIntOrNull() ?: -1

        Log.d(TAG, "showFcmNotification actionType=$actionType dataValue=$dataValue")
        showFcmNotification(this, title, body, actionType, dataValue)
        // 알림 왔으니까 툴바 갱신
        sendBroadcast(Intent("refresh_notification_badge"))

        // 필요하면 내부 브로드캐스트
        val intent = Intent("incoming_firebase_message").apply {
            putExtra("firebase_message_title", title)
            putExtra("firebase_message_body", body)
            if (data.isNotEmpty()) {
                putExtra("firebase_message_data1", data["data1"])
                putExtra("firebase_message_data2", data["data2"])
            }
        }
        sendBroadcast(intent)
    }
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showFcmNotification(
        context: Context,
        title: String?,
        body: String?,
        actionType: String?,
        dataValue: Int
    ) {

        val isLoggedIn = !UserSessionStore(context).getUserId().isNullOrBlank()
        val targetActivity = if (isLoggedIn) {
            MenuActivity::class.java
        } else {
            MainActivity::class.java
        }

        // 안전하게 데이터 꺼내기
        
        // 알림 목적(actionType) (다르면 다른 알림이 된다.)
        
        // 알림에서 보낸 추가 데이터

        // 알림 클릭 시 실행될 Intent 생성 - MenuActivity를 시작하도록 설정
        val intent = Intent(context, targetActivity).apply {
            // 기존 액티비티 스택을 모두 지우고 새로운 Task로 시작 (클릭 시 앱이 새로 시작되는 느낌)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            // 알림 목적 전달
            putExtra("navigate_to", actionType)

            // 알림에 필요한 추가 데이터를 전달
            putExtra("data_value", dataValue)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, "FCM_CHANNEL")
            .setSmallIcon(R.drawable.ic_home_black_24dp)
            .setContentTitle(title ?: "알림")
            .setContentText(body ?: "")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        NotificationManagerCompat.from(context).notify(
            System.currentTimeMillis().toInt(),
            builder.build()
        )
    }



}
