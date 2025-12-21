package com.ssafy.ssafyfinalproject.util

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.ssafy.ssafyfinalproject.firstActivity.activity.MainActivity
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val authManager: AuthManager,
                      private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = authManager.getAccessToken()

        // 토큰이 있으면 헤더에 추가, 없으면 그냥 보냄
        val requestBuilder = originalRequest.newBuilder()
        token?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        // 2. 서버로 요청 보내고 응답 받기
        val response = chain.proceed(requestBuilder.build())

        // 3. 응답 코드 확인 (401 Unauthorized인 경우 토큰 만료 처리)
        if (response.code == 401) {
            handleTokenExpired()
        }

        return response
    }
    private fun handleTokenExpired() {
        // 토큰 삭제
        authManager.clearToken()

        // 메인 스레드에서 토스트 띄우기 및 화면 이동
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, "세션이 만료되었습니다. 다시 로그인해주세요.", Toast.LENGTH_SHORT).show()

            // 로그인 화면(MainActivity)으로 이동하고 기존 스택 다 날리기
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            context.startActivity(intent)
        }
    }
}