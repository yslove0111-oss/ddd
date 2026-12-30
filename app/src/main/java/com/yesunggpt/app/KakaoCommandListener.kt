package com.yesunggpt.app

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class KakaoCommandListener : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handled = ConcurrentHashMap.newKeySet<String>()
    private var aiEngine: LocalAiEngine? = null

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.kakao.talk") return
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (!body.contains("/예성지피티")) return

        val message = body.replace("/예성지피티", "").trim()
        if (message.isBlank()) return

        val dedupeKey = "${sbn.key}:${sbn.postTime}"
        if (!handled.add(dedupeKey)) return
        if (handled.size > 200) handled.clear()

        val action = notification.actions
            ?.firstOrNull { it.remoteInputs?.isNotEmpty() == true } ?: return
        val remoteInput = action.remoteInputs?.firstOrNull() ?: return

        serviceScope.launch {
            try {
                val engine = aiEngine ?: LocalAiEngine(this@KakaoCommandListener).also { aiEngine = it }
                val answer = engine.answer(title, message)
                val fillInIntent = Intent()
                val results = Bundle().apply { putCharSequence(remoteInput.resultKey, answer) }
                RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillInIntent, results)
                action.actionIntent.send(this@KakaoCommandListener, 0, fillInIntent)
            } catch (e: Exception) {
                android.util.Log.e("YesungGPT", "자동 답장 실패: ${e.message}", e)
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
