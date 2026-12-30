package com.yesunggpt.app

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val pickModel = 4102
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply {
            text = "예성지피티"
            textSize = 28f
            setPadding(0, 0, 0, 16)
        }
        status = TextView(this).apply { textSize = 15f }
        val permission = Button(this).apply {
            text = "1. 알림 접근 권한 설정"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        val model = Button(this).apply {
            text = "2. 로컬 AI 모델 파일 가져오기"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(intent, pickModel)
            }
        }
        val aiTest = Button(this).apply {
            text = "3. AI 단독 답변 테스트"
            setOnClickListener { runAiTest() }
        }
        val refresh = Button(this).apply {
            text = "4. 감지 기록 새로고침"
            setOnClickListener { refreshStatus() }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            addView(title)
            addView(status)
            addView(permission)
            addView(model)
            addView(aiTest)
            addView(refresh)
        }
        setContentView(layout)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    override fun onDestroy() {
        uiScope.cancel()
        super.onDestroy()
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

    private fun runAiTest() {
        status.text = "AI 테스트 중입니다. 첫 실행은 모델 초기화 때문에 시간이 걸릴 수 있습니다."
        uiScope.launch(Dispatchers.IO) {
            try {
                val answer = LocalAiEngine(applicationContext).answer("테스트", "안녕! 너는 누구야?")
                runOnUiThread {
                    status.text = "AI 테스트 성공\n생성된 답변: $answer\n\n" + diagnosticText()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "AI 테스트 실패\n오류: ${e.javaClass.simpleName}: ${e.message}\n\n" + diagnosticText()
                }
            }
        }
    }

    private fun diagnosticText(): String {
        val prefs = getSharedPreferences("yesung_gpt", MODE_PRIVATE)
        val path = ModelStore.path(this)
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
        val component = ComponentName(this, KakaoCommandListener::class.java).flattenToString()
        val permissionOn = enabled.split(':').any { it.equals(component, ignoreCase = true) }
        return "모델 파일: ${if (path != null) "확인됨" else "없음/크기 부족"}\n알림 접근: ${if (permissionOn) "허용됨" else "허용 안 됨"}\n마지막 감지 기록: ${prefs.getString("last_event", "기록 없음")}"
    }

    private fun refreshStatus() {
        status.text = diagnosticText()
    }
}
