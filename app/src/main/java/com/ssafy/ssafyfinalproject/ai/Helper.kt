package com.ssafy.ssafyfinalproject.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import com.google.mediapipe.tasks.genai.llminference.GraphOptions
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

    private var isProcessing = false

    // 초기화
    fun initialize(context: Context) {
        if (engine != null) return

        appContext = context.applicationContext

        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        require(modelFile.exists()) { "모델 파일 없음" }

        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelFile.path)
            .setMaxTokens(DEFAULT_MAX_TOKEN)
            .setPreferredBackend(LlmInference.Backend.GPU)
            .setMaxNumImages(1)
            .build()

        engine = LlmInference.createFromOptions(context, options)

        Log.d(TAG, "LlmInference engine initialized")
    }

    // 예술품 1개 분석
    fun analyzeArtwork(
        prompt: String,
        image: Bitmap?,
        onResult: (String) -> Unit
    ) {
        // AI가 작업 중 다른 작업 오지 못 하게 막기
        if (isProcessing) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    appContext,
                    "이전 분석이 진행 중입니다. 잠시만 기다려주세요.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            return
        }

        val engine = engine ?: run {
            Log.w(TAG, "AI engine not ready")

            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    appContext,
                    "온 디바이스 AI가 준비 중입니다.잠시 후 다시 이미지를 선택해주세요.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            return
        }

        // AI가 작업 중 다른 작업 오지 못 하게 막기
        isProcessing = true

        Toast.makeText(
            appContext,
            "온 디바이스 AI가 분석 중 입니다. 잠시만 기다려주세요.",
            Toast.LENGTH_SHORT
        ).show()

        val session = LlmInferenceSession.createFromOptions(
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

        session.addQueryChunk(buildArtworkPrompt(prompt))

        if (image != null) {
            session.addImage(BitmapImageBuilder(image).build())
        }

        val buffer = StringBuilder()

        session.generateResponseAsync { text, done ->
            if (text.isNotBlank()) buffer.append(text)

            if (done) {
                val finalResult = buffer.toString().trim()

                Log.d(TAG, "AI 분석 완료 결과:\n$finalResult")

                Handler(Looper.getMainLooper()).post {
                    onResult(finalResult)
                }

                isProcessing = false
                session.close()
            }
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
