package com.yesunggpt.app

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class KakaoCommandListener : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handled = ConcurrentHashMap.newKeySet<String>()
    private var aiEngine: LocalAiEngine? = null

    private fun record(message: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.KOREA).format(Date())
        getSharedPreferences("yesung_gpt", MODE_PRIVATE).edit()
            .putString("last_event", "$time - $message").apply()
        Log.i("YesungGPT", message)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        record("알림 감지 서비스 연결됨")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.kakao.talk") return
        record("카카오톡 알림 감지됨")
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        if (!body.contains("/예성지피티")) {
            record("카카오톡 알림은 감지했지만 명령어가 없어 건너뜀")
            return
        }

        val message = body.replace("/예성지피티", "").trim()
        if (message.isBlank()) {
            record("명령어 뒤에 답변할 메시지가 없음")
            return
        }

        val dedupeKey = "${sbn.key}:${sbn.postTime}"
        if (!handled.add(dedupeKey)) {
            record("중복 알림으로 건너뜀")
            return
        }
        if (handled.size > 200) handled.clear()

        val action = notification.actions
            ?.firstOrNull { it.remoteInputs?.isNotEmpty() == true }
        if (action == null) {
            record("명령어 감지 실패: 알림에 인라인 답장(RemoteInput) 버튼이 없음")
            return
        }
        val remoteInput = action.remoteInputs?.firstOrNull()
        if (remoteInput == null) {
            record("명령어 감지 실패: RemoteInput 항목이 없음")
            return
        }

        record("명령어와 답장 버튼 확인됨: AI 답변 생성 시작")
        serviceScope.launch {
            try {
                val engine = aiEngine ?: LocalAiEngine(this@KakaoCommandListener).also { aiEngine = it }
                val answer = engine.answer(title, message)
                record("AI 답변 생성 완료: 카카오톡 전송 시도")
                val fillInIntent = Intent()
                val results = Bundle().apply { putCharSequence(remoteInput.resultKey, answer) }
                RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillInIntent, results)
                action.actionIntent.send(this@KakaoCommandListener, 0, fillInIntent)
                record("카카오톡 답장 전송 요청 완료")
            } catch (e: Exception) {
                record("자동 답장 실패: ${e.javaClass.simpleName}: ${e.message}")
                Log.e("YesungGPT", "자동 답장 실패", e)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        try { aiEngine?.close() } catch (_: Exception) { }
        aiEngine = null
        super.onDestroy()
    }
}
