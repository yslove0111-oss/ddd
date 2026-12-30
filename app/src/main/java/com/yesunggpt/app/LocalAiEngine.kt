package com.yesunggpt.app

/**
 * AI responses must be generated on-device. No paid API or remote inference is used.
 * A real local model runtime must be integrated and validated before auto-replies are enabled.
 */
class LocalAiEngine {
    fun isReady(): Boolean = false

    suspend fun answer(context: String): String {
        throw IllegalStateException("로컬 AI 모델이 아직 설치·연결되지 않았습니다.")
    }
}
