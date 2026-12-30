package com.yesunggpt.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply { text = "예성지피티"; textSize = 28f; setPadding(0, 0, 0, 16) }
        val status = TextView(this).apply {
            text = "무료 로컬 AI 자동응답 준비 단계입니다.\n현재는 알림 접근 권한과 카카오톡 답장 경로를 연결하는 기반입니다."
            textSize = 16f
        }
        val permission = Button(this).apply {
            text = "알림 접근 설정 열기"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            addView(title); addView(status); addView(permission)
        }
        setContentView(layout)
    }
}
