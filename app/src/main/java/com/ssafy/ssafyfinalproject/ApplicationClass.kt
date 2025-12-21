package com.ssafy.ssafyfinalproject

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private const val TAG = "ApplicationClass_싸피"
class ApplicationClass : Application(){



    companion object {

        // 우분투 서버 주소
//        val SERVER_URL = "http://3.34.136.212:8080/"

        // 민서 주소
//       val SERVER_URL = "http://192.168.137.1:8080/"

        // 윤세 주소
       val SERVER_URL = "http://192.168.0.4:8080/"

        // 윤세 삼성 사업장 ip 주소
//        val SERVER_URL = "http://192.168.32.87:8080/"
        
        //싸피 민서자리
//        val SERVER_URL = "http://192.168.32.88:8080/"

        // 전역변수 문법을 통해 Retrofit 인스턴스를 앱 실행 시 1번만 생성하여 사용
        lateinit var retrofit: Retrofit
    }

    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)

        val dbUrl = FirebaseDatabase.getInstance().reference.toString()
        Log.d(TAG, "DB URL = $dbUrl")

        val client: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)   // 🔥 중요
            .writeTimeout(30, TimeUnit.SECONDS)
            // 로그캣에 okhttp.OkHttpClient로 검색하면 http 통신 내용을 보여줍니다.
           .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .build()

        // 앱이 처음 생성되는 순간, retrofit 인스턴스를 생성
        retrofit = Retrofit.Builder()
            .baseUrl(SERVER_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    //GSon은 엄격한 json type을 요구하는데, 느슨하게 하기 위한 설정.
    // success, fail등 문자로 리턴될 경우 오류 발생한다. json 문자열이 아니라고..
    val gson : Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        .setLenient()
        .create()
}