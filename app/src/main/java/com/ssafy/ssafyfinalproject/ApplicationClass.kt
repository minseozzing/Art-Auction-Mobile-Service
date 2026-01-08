package com.ssafy.ssafyfinalproject

import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.kakao.sdk.common.KakaoSdk
import com.ssafy.ssafyfinalproject.util.AuthInterceptor
import com.ssafy.ssafyfinalproject.util.AuthManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import android.util.Base64
import java.security.MessageDigest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.content.Context
import com.ssafy.ssafyfinalproject.baseCode.data.local.SharedPreferencesUtil

private const val TAG = "ApplicationClass_싸피"

class ApplicationClass : Application() {

    companion object {

        lateinit var sharedPreferences: SharedPreferencesUtil

        // JWT Token Header 키 값
        const val X_ACCESS_TOKEN = "X-ACCESS-TOKEN"
        const val SHARED_PREFERENCES_NAME = "SSAFY_TEMPLATE_APP"
        const val COOKIES_KEY_NAME = "cookies"

        // 우분투 서버 주소

         val SERVER_URL = "http:/43.201.98.185:8080/"

        // 민서 주소
     // val SERVER_URL = "http://192.168.32.88:8080/"

        //  민서 삼성 사업장 ip 주소
//        val SERVER_URL = "http://192.168.137.1:8080/"


        // 윤세 주소
//       val SERVER_URL = "http://10.61.104.59:8080/"

        // 윤세 삼성 사업장 ip 주소
//        val SERVER_URL = "http://192.168.32.87:8080/"


        // 전역변수 문법을 통해 Retrofit 인스턴스를 앱 실행 시 1번만 생성하여 사용
        lateinit var authManager: AuthManager // 전역 접근용

        lateinit var retrofit: Retrofit
    }

    override fun onCreate() {
        super.onCreate()

        // 🔔 알림 채널 생성 (딱 1번)
        createNotificationChannels()

        printKeyHash()

        KakaoSdk.init(this, BuildConfig.KAKAO_NATIVE_APP_KEY)
        sharedPreferences = SharedPreferencesUtil(this)
        // Context로 this(Application)를 넘겨서 싱글톤처럼 관리
        authManager = AuthManager(this)
        // 1. Firebase 초기화
        FirebaseApp.initializeApp(this)

        val dbUrl = FirebaseDatabase.getInstance().reference.toString()
        Log.d(TAG, "DB URL = $dbUrl")

        // 3. OkHttpClient 설정
        val client: OkHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(authManager, this)) // JWT 자동 첨부 인터셉터
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            // HttpLoggingInterceptor는 하나만 추가해도 충분합니다.
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        // 4. Retrofit 인스턴스 생성
        retrofit = Retrofit.Builder()
            .baseUrl(SERVER_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    //Kakao Key hash등록하기위해 찍어보기
    fun printKeyHash() {
        try {
            val packageInfo = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                packageManager.getPackageInfo(
                        packageName,
                        PackageManager.GET_SIGNING_CERTIFICATES
                )
            } else {
                packageManager.getPackageInfo(
                        packageName,
                        PackageManager.GET_SIGNATURES
                )
            }

            val signatures = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                packageInfo.signingInfo?.apkContentsSigners
            } else {
                packageInfo.signatures
            }

            signatures?.forEach { signature ->
                val md = MessageDigest.getInstance("SHA")
                md.update(signature.toByteArray())
                val keyHash = Base64.encodeToString(md.digest(), Base64.NO_WRAP)
                Log.d("KAKAO_KEY_HASH", keyHash)
            }

        } catch (e: Exception) {
            Log.e("KAKAO_KEY_HASH", "Error", e)
        }
    }
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val fcmChannel = NotificationChannel(
                "FCM_CHANNEL",
                "FCM 알림",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Firebase 푸시 알림"
            }

            val beaconChannel = NotificationChannel(
                "BEACON_CHANNEL",
                "비콘 알림",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "비콘 감지 알림"
            }

            val manager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            manager.createNotificationChannel(fcmChannel)
            manager.createNotificationChannel(beaconChannel)
        }
    }

    // GSon 설정: 날짜 포맷 및 유연한 파싱(Lenient) 설정
    private val gson : Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        .setLenient()
        .create()
}
