package com.example.dynamiciconapp

import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // 순서대로 전환할 5개의 아이콘 alias 이름
    private val iconAliases = listOf(
        "com.example.dynamiciconapp.IconAlias1",
        "com.example.dynamiciconapp.IconAlias2",
        "com.example.dynamiciconapp.IconAlias3",
        "com.example.dynamiciconapp.IconAlias4",
        "com.example.dynamiciconapp.IconAlias5"
    )

    // 앱 실행 시 실제로 켜져 있는(enabled) alias의 인덱스.
    // AndroidManifest.xml 에서 IconAlias1 이 기본 enabled="true" 이므로 0부터 시작.
    private var currentIndex = 0

    private val handler = Handler(Looper.getMainLooper())
    private val intervalMillis = 10_000L // 10초

    private val switchRunnable = object : Runnable {
        override fun run() {
            switchToNextIcon()
            handler.postDelayed(this, intervalMillis)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        updateStatusText()

        // 10초 뒤부터 아이콘 순환 시작
        handler.postDelayed(switchRunnable, intervalMillis)
    }

    override fun onDestroy() {
        super.onDestroy()
        // 액티비티가 사라지면 반복 작업도 정리
        handler.removeCallbacks(switchRunnable)
    }

    /**
     * 현재 아이콘을 비활성화(disable)하고, 다음 순서의 아이콘을 활성화(enable)한다.
     * PackageManager.DONT_KILL_APP 플래그를 사용해야 아이콘 전환 시 앱이 강제 종료되지 않는다.
     */
    private fun switchToNextIcon() {
        val previousIndex = currentIndex
        currentIndex = (currentIndex + 1) % iconAliases.size

        setAliasEnabled(iconAliases[previousIndex], enabled = false)
        setAliasEnabled(iconAliases[currentIndex], enabled = true)

        updateStatusText()
    }

    private fun setAliasEnabled(aliasName: String, enabled: Boolean) {
        val componentName = ComponentName(packageName, aliasName)
        val newState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }

        packageManager.setComponentEnabledSetting(
            componentName,
            newState,
            PackageManager.DONT_KILL_APP
        )
    }

    private fun updateStatusText() {
        findViewById<TextView>(R.id.tvCurrentIcon).text =
            "현재 아이콘: ${currentIndex + 1} / ${iconAliases.size}"
    }
}
