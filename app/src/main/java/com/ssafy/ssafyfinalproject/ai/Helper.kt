package com.ssafy.ssafyfinalproject.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.genai.llminference.GraphOptions
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import java.io.File

private const val MODEL_FILE_NAME = "gemma-3n-E4B-it-int4.litertlm"
private const val DEFAULT_MAX_TOKEN = 4096
private const val DEFAULT_TOPK = 64
private const val DEFAULT_TOPP = 0.95f
private const val DEFAULT_TEMPERATURE = 1.0f
private const val TAG = "Helper_싸피"

object Helper {

    private var engine: LlmInference? = null
    private lateinit var appContext: Context
    private val lock = Any()

    // 변수는 모든 스레드가 항상 “최신 값”을 읽기 위한 어노테이션
    @Volatile
    private var isInitializing = false

    @Volatile
    private var isInitialized = false

    @Volatile
    private var isProcessing = false

    @Volatile
    private var activeRequestId = 0

    @Volatile
    private var currentSession: LlmInferenceSession? = null

    /* =========================
     * 비동기 초기화
     * ========================= */
    fun initializeAsync(context: Context) {
        if (isInitialized || isInitializing) return

        isInitializing = true
        appContext = context.applicationContext

        Thread {
            try {
                val modelFile = File(appContext.filesDir, MODEL_FILE_NAME)
                require(modelFile.exists()) { "모델 파일 없음" }

                val options = LlmInference.LlmInferenceOptions.builder()
                    .setModelPath(modelFile.path)
                    .setMaxTokens(DEFAULT_MAX_TOKEN)
                    .setPreferredBackend(LlmInference.Backend.GPU)
                    .setMaxNumImages(1)
                    .build()

                engine = LlmInference.createFromOptions(appContext, options)
                isInitialized = true

                Log.d(TAG, "LlmInference async initialized")

            } catch (e: Exception) {
                Log.e(TAG, "AI 초기화 실패", e)
            } finally {
                isInitializing = false
            }
        }.start()
    }

    /* =========================
     * 예술품 분석
     * ========================= */
    fun analyzeArtwork(
        prompt: String,
        image: Bitmap?,
        onResult: (String) -> Unit
    ) {
        if (image == null) {
            if (::appContext.isInitialized) {
                Handler(Looper.getMainLooper()).post {
                    Toast.makeText(
                        appContext,
                        "이미지를 불러오지 못했습니다.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            Log.w(TAG, "analyzeArtwork called with null image")
            return
        }

        // 초기화 안 됐으면 즉시 차단
        if (!isInitialized || engine == null) {
            if (::appContext.isInitialized) {
                Handler(Looper.getMainLooper()).post {
                    Toast.makeText(
                        appContext,
                        "온 디바이스 AI가 준비 중입니다. 잠시 후 다시 시도하세요.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            Log.w(TAG, "analyzeArtwork called before initialization")
            return
        }

        // 중복 실행 방지
        var alreadyProcessing = false
        var requestId = 0
        synchronized(lock) {
            if (isProcessing) {
                alreadyProcessing = true
            } else {
                isProcessing = true
                activeRequestId += 1
                requestId = activeRequestId
            }
        }

        if (alreadyProcessing) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    appContext,
                    "이전 분석이 진행 중입니다. 잠시만 기다려주세요.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            return
        }

        val engine = engine ?: return
        isProcessing = true

        Handler(Looper.getMainLooper()).post {
            Toast.makeText(
                appContext,
                "온 디바이스 AI가 분석 중입니다. 잠시만 기다려주세요.",
                Toast.LENGTH_SHORT
            ).show()
        }

        val session = try {
            LlmInferenceSession.createFromOptions(
                engine,
                LlmInferenceSession.LlmInferenceSessionOptions.builder()
                    .setTopK(DEFAULT_TOPK)
                    .setTopP(DEFAULT_TOPP)
                    .setTemperature(DEFAULT_TEMPERATURE)
                    .setGraphOptions(
                        GraphOptions.builder()
                            .setEnableVisionModality(true)
                            .build()
                    )
                    .build()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create inference session", e)
            synchronized(lock) {
                isProcessing = false
                currentSession = null
            }
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    appContext,
                    "AI 세션 생성에 실패했습니다.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            return
        }

        synchronized(lock) {
            currentSession = session
        }

        session.addQueryChunk(buildArtworkPrompt(prompt))

        session.addImage(BitmapImageBuilder(image).build())

        val buffer = StringBuilder()

        session.generateResponseAsync { text, done ->
            if (text.isNotBlank()) buffer.append(text)

            if (done) {
                val finalResult = buffer.toString().trim()

                Log.d(TAG, "AI 분석 완료 결과:\n$finalResult")

                val shouldDeliver = synchronized(lock) {
                    val isActive = requestId == activeRequestId
                    isProcessing = false
                    currentSession = null
                    isActive
                }

        if (shouldDeliver) {
            Handler(Looper.getMainLooper()).post {
                onResult(finalResult)
            }
        }

        // close는 done 시점에만 수행 (처리 중 close로 인한 네이티브 크래시 방지)
        try {
            session.close()
        } catch (e: Exception) {
            Log.w(TAG, "Session close failed", e)
        }
    }
}
    }

    fun isProcessing(): Boolean = synchronized(lock) { isProcessing }

    fun cancelCurrentSession() {
        synchronized(lock) {
            // 결과 무시만 하고 세션 close는 done 시점에만 수행
            activeRequestId += 1
        }
    }

    private fun buildArtworkPrompt(description: String): String {
        return """
            당신은 최고의 예술품 평론가입니다.
            작품을 분석하고 시장 가치를 평가하세요.

            조건:
            - 프롬프트 엔지니어링 내용은 출력하지 마세요
            - 작가, 화가, 도예가 등 누구인지 분명하면 인물을 표기한다.
            - 작품의 이름이 명확하면 정확한 이름을 표기한다.
            - 분석 결과는 1~2문장으로 간결하게 작성하세요
            - 마지막 줄은 오직 숫자(0~9)만으로 이루어진 가격
            - 마지막 줄은 공백, 문자, 기호를 절대 포함하지 말 것
            - 가격 줄 뒤에는 아무 내용도 출력하지 말 것

            작품 설명: $description
        """.trimIndent()
    }
}
