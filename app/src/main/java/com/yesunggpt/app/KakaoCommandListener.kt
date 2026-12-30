package com.yesunggpt.app

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class KakaoCommandListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.kakao.talk") return
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (!body.contains("/예성지피티")) return

        // Deliberately do not send a placeholder or fabricated answer.
        // The local model integration must be ready before this can reply.
        val replyAction = notification.actions
            ?.firstOrNull { action -> action.remoteInputs?.isNotEmpty() == true }
        if (replyAction == null) return

        // The action is discovered here; actual send is gated on a validated local model.
        // Conversation context is limited to notification content available to Android.
        val context = "상대: $title\n메시지: $body"
        if (!LocalAiEngine().isReady()) return
    }
}
