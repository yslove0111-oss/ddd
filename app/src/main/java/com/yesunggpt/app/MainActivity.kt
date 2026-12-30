package com.yesunggpt.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val pickModel = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply {
            text = "예성지피티"
            textSize = 28f
            setPadding(0, 0, 0, 16)
        }
        status = TextView(this).apply { textSize = 16f }
        val permission = Button(this).apply {
            text = "1. 알림 접근 권한 설정"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        val model = Button(this).apply {
            text = "2. 로컬 AI 모델 파일 가져오기"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/octet-stream"
                }
                startActivityForResult(intent, pickModel)
            }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            addView(title)
            addView(status)
            addView(permission)
            addView(model)
        }
        setContentView(layout)
        refreshStatus()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickModel || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        Thread {
            try {
                val folder = File(filesDir, "models").apply { mkdirs() }
                val target = File(folder, "yesung-gpt.litertlm")
                contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) { "선택한 파일을 열 수 없습니다." }
                    target.outputStream().use { output -> input.copyTo(output) }
                }
                getSharedPreferences("yesung_gpt", MODE_PRIVATE).edit()
                    .putString("model_path", target.absolutePath).apply()
                runOnUiThread { refreshStatus() }
            } catch (e: Exception) {
                runOnUiThread { status.text = "모델 가져오기 실패: ${e.message}" }
            }
        }.start()
    }

    private fun refreshStatus() {
        val path = ModelStore.path(this)
        status.text = if (path != null && File(path).exists()) {
            "로컬 모델 준비됨\n명령어가 포함된 카카오톡 알림에 자동 답장을 시도합니다."
        } else {
            "로컬 모델이 아직 없습니다.\n모델 파일을 가져오기 전에는 답장을 보내지 않습니다."
        }
    }
}
