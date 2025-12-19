package com.ssafy.ssafyfinalproject.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.genai.llminference.LlmInference // LlmInference 관련 import
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession // LlmInferenceSession 관련 import
import com.google.mediapipe.tasks.genai.llminference.GraphOptions // GraphOptions 관련 import
import com.google.mediapipe.tasks.genai.llminference.AudioModelOptions // AudioModelOptions 관련 import
import java.io.File
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MultipartBody

private const val DEFAULT_TOPK = 64
private const val DEFAULT_TOPP = 0.95f
private const val DEFAULT_TEMPERATURE = 1.0f
private const val MODEL_FILE_NAME = "gemma-3n-E2B-it-int4.litertlm"
private const val DEFAULT_MAX_TOKEN = 4096
private val DEFAULT_BACKEND = LlmInference.Backend.GPU
private const val IS_ENABLE_VISION = true
private const val IS_ENABLE_AUDIO = true

typealias CleanUpListener = () -> Unit
typealias ResultListener = (partialResult: String, done: Boolean) -> Unit

private const val TAG = "Helper_싸피"

object Helper {

    private lateinit var fileName: String
    private var engine: LlmInference? = null
    private var session: LlmInferenceSession? = null

    // 초기화
    fun initialize(context: Context, onDone: (String) -> Unit) {
        Log.d(TAG, "초기화 중 ...")
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        if (!modelFile.exists()) {
            Log.d(TAG, "initialize: 엔진 파일이 존재하지 않습니다.")
            onDone("모델 파일이 존재하지 않습니다.")
            return
        }

        val optionsBuilder = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelFile.path)
            .setMaxTokens(DEFAULT_MAX_TOKEN)
            .setPreferredBackend(DEFAULT_BACKEND)

        if (IS_ENABLE_VISION) optionsBuilder.setMaxNumImages(1) else optionsBuilder.setMaxNumImages(0)
        if (IS_ENABLE_AUDIO) {
            optionsBuilder.setAudioModelOptions(AudioModelOptions.builder().build())
        }

        val options = optionsBuilder.build()

        try {
            val engine = LlmInference.createFromOptions(context, options)
            val session = LlmInferenceSession.createFromOptions(
                engine,
                LlmInferenceSession.LlmInferenceSessionOptions.builder()
                    .setTopK(DEFAULT_TOPK)
                    .setTopP(DEFAULT_TOPP)
                    .setTemperature(DEFAULT_TEMPERATURE)
                    .setGraphOptions(
                        GraphOptions.builder()
                            .setEnableVisionModality(IS_ENABLE_VISION)
                            .setEnableAudioModality(IS_ENABLE_AUDIO)
                            .build()
                    ).build(),
            )

            this.fileName = MODEL_FILE_NAME
            this.engine = engine
            this.session = session
            onDone("현재 사용 중 모델: ${this.fileName}")
        } catch (e: Exception) {
            onDone(e.message ?: "Unknown error")
            return
        }
    }

    // 예술품 분석과 가격 제시
    fun analyzeArtwork(
        artworkDescription: String,
        resultListener: ResultListener,
        cleanUpListener: CleanUpListener? = null,
        image: Bitmap? = null
    ) {
        Log.d(TAG, "analyzeArtwork: ")

        // 프롬프트 생성
        val input = buildArtworkPrompt(artworkDescription)
        // 추론 실행
        runInference(input, resultListener, cleanUpListener, image)
    }

    // 예술품에 관한 프롬프트 생성
    private fun buildArtworkPrompt(description: String): String {
        return """
            당신은 최고의 예술품 평론가입니다. 미술 역사와 작품의 미학적 요소에 대한 깊은 이해를 바탕으로 작품을 분석하고 평가합니다.
            작품에 대해 다음과 같은 기준을 고려하세요:
            1. 작품의 스타일과 기법: 어떤 미술 기법과 스타일을 사용했는지, 그것이 작품의 미학에 어떤 영향을 미쳤는지 분석하세요.
            2. 역사적 맥락: 이 작품이 만들어진 시대적 배경과 역사적 사건들이 작품에 어떤 영향을 미쳤는지 설명하세요.
            3. 작가의 의도와 메시지: 작가가 이 작품을 통해 무엇을 전달하고자 했는지, 작가의 의도를 파악하고 분석하세요.
            4. 시장에서의 가치: 작품이 예술 시장에서 차지하는 위치와 그 가격 책정에 영향을 미친 요소들을 설명하세요.
            5. 예술적 중요성: 작품이 예술계에 미친 영향과 그 중요성을 평가하세요.
            
            작품 설명: $description
            
            분석 및 가격 제시:
        """.trimIndent()
    }

    // 추론 실행
    fun runInference(
        input: String,
        resultListener: ResultListener,
        cleanUpListener: CleanUpListener? = null,
        photo: Bitmap? = null
    ) {
        if (cleanUpListener != null && !cleanUpListeners.containsKey(this.fileName)) {
            cleanUpListeners[this.fileName] = cleanUpListener
        }

        if (input.trim().isNotEmpty()) {
            try {
                this.session?.addQueryChunk(input)
            } catch (e: Exception) {
                Log.d(TAG, "runInference: ${e.message}")
                this.resetSession()
            }
        }

        // 이미지가 있을 경우 추가
        if (photo != null) {
            this.session?.addImage(BitmapImageBuilder(photo).build())
        }

        Log.d(TAG, "runInference 추론완료: ${resultListener}")
        // 비동기 방식으로 결과를 반환하며 UI 업데이트
        this.session?.generateResponseAsync { partialResult, done ->
            // 결과가 완료되었을 때, UI 업데이트 (UI 쓰레드에서)
            if (done) {
                // UI 업데이트: 결과를 UI 쓰레드에서 처리
                Handler(Looper.getMainLooper()).post {
                    resultListener(partialResult, done)
                }
            }
        }
    }

    // 세션 재설정
    fun resetSession() {
        try {
            Log.d(TAG, "'${this.fileName}' 엔진의 Session 재설정")
            this.session?.close()

            val newSession = LlmInferenceSession.createFromOptions(
                this.engine,
                LlmInferenceSession.LlmInferenceSessionOptions.builder()
                    .setTopK(DEFAULT_TOPK)
                    .setTopP(DEFAULT_TOPP)
                    .setTemperature(DEFAULT_TEMPERATURE)
                    .setGraphOptions(
                        GraphOptions.builder()
                            .setEnableVisionModality(IS_ENABLE_VISION)
                            .setEnableAudioModality(IS_ENABLE_AUDIO)
                            .build()
                    ).build(),
            )

            this.session = newSession
            Log.d(TAG, "Session 재설정 완료")
        } catch (e: Exception) {
            Log.d(TAG, "Session 재설정 실패", e)
        }
    }

    private val cleanUpListeners: MutableMap<String, CleanUpListener> = mutableMapOf()

    // 정리
    fun cleanUp(onDone: () -> Unit) {
        try { this.session?.close() } catch (e: Exception) { Log.e(TAG, "LLM Inference session 닫기 실패: ${e.message}") }
        try { this.engine?.close() } catch (e: Exception) { Log.e(TAG, "LLM Inference 닫기 실패: ${e.message}") }

        val onCleanUp = cleanUpListeners.remove(this.fileName)
        onCleanUp?.invoke()
        this.engine = null
        this.session = null

        onDone()
        Log.d(TAG, "정리 완료")
    }
}
