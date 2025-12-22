package com.ssafy.ssafyfinalproject

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.ssafy.ssafyfinalproject.util.AuthInterceptor
import com.ssafy.ssafyfinalproject.util.AuthManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private const val TAG = "ApplicationClass_싸피"

class ApplicationClass : Application() {

    companion object {

        // 우분투 서버 주소
        // val SERVER_URL = "http://3.34.136.212:8080/"

        // 민서 주소
//       val SERVER_URL = "http://192.168.137.1:8080/"
        // 민서 삼성 사업장 ip 주소
       val SERVER_URL = "http://192.168.32.88:8080/"

        // 윤세 주소
//       val SERVER_URL = "http://192.168.0.4:8080/"

        // 윤세 삼성 사업장 ip 주소
//        val SERVER_URL = "http://192.168.32.87:8080/"





        // 전역변수 문법을 통해 Retrofit 인스턴스를 앱 실행 시 1번만 생성하여 사용
        lateinit var authManager: AuthManager // 전역 접근용

        lateinit var retrofit: Retrofit
    }

    override fun onCreate() {
        super.onCreate()

        // Context로 this(Application)를 넘겨서 싱글톤처럼 관리
        authManager = AuthManager(this)
        // 1. Firebase 초기화
        FirebaseApp.initializeApp(this)

        val dbUrl = FirebaseDatabase.getInstance().reference.toString()
        Log.d(TAG, "DB URL = $dbUrl")

        // 2. AuthManager 초기화 (ApplicationContext 전달)
        // 'context'라는 변수는 없으므로 'this' 또는 'applicationContext'를 사용해야 합니다.
        val authManager = AuthManager(this)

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

    // GSon 설정: 날짜 포맷 및 유연한 파싱(Lenient) 설정
    private val gson : Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        .setLenient()
        .create()
}