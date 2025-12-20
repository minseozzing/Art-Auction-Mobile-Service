package com.ssafy.ssafyfinalproject.util


import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity

private const val TAG = "MyFirebaseMsgSvc_싸피"

class MyFirebaseMessageService : FirebaseMessagingService() {
    // 새로운 토큰이 생성될 때 마다 해당 콜백이 호출된다.
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "onNewToken: $token")
        // 새로운 토큰 수신 시 서버로 전송
        val pref = getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        MenuActivity.uploadToken(pref.getString("userId", null)?:"-1",token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        remoteMessage.notification?.let { message ->
            Log.d(TAG, "onMessageReceived: $message")

            /* Service 에서 Activity로 Message를 보내기*/
            val newIntent = Intent("incoming_firebase_message")
            newIntent.putExtra("firebase_message_title", message.title)
            newIntent.putExtra("firebase_message_body", message.body)

            val data = remoteMessage.data
            if(data.isNotEmpty()){
                Log.d(TAG, "data.message: ${data}")
                Log.d(TAG, "data.message: data1 : ${data.get("data1")}")
                Log.d(TAG, "data.message: data2: ${data.get("data2")}")

                newIntent.putExtra("firebase_message_data1", data.get("data1"))
                newIntent.putExtra("firebase_message_data2", data.get("data2"))
            }

            sendBroadcast(newIntent)
        } ?: run {  // notification 이 없다면 fg, bg 모두 여기서 수행함.
            val data = remoteMessage.data
            Log.d(TAG, "data.message: ${data}")
            Log.d(TAG, "data.message: data1 : ${data.get("data1")}")
            Log.d(TAG, "data.message: data2: ${data.get("data2")}")

            // 사용자 알림 없이 20초 이내에 다양한 background작업을 수행할 수 있다.
        }
    }
}
