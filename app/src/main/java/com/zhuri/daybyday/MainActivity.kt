package com.zhuri.daybyday

import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.zhuri.daybyday.ui.LaunchSplash
import com.zhuri.daybyday.ui.Root
import com.zhuri.daybyday.ui.theme.ZhuriTheme

class MainActivity : ComponentActivity() {

    /** 本机屏幕支持的最高刷新率模式（165Hz / 144Hz / 120Hz…），用来向系统申请高刷档位 */
    private var maxRefreshRate: Float = 0f
    private var maxModeId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        resolveMaxRefreshRate()
        applyMaxRefreshRate()
        setContent {
            val dark = isSystemInDarkTheme()
            // Activity 声明了 configChanges=uiMode，切换深浅色不会重建，需要手动更新系统栏图标颜色
            LaunchedEffect(dark) { applySystemBarIcons(dark) }

            ZhuriTheme(darkTheme = dark) {
                var showSplash by remember { mutableStateOf(true) }

                Box(Modifier.fillMaxSize()) {
                    // 主界面先完成首帧，日升动画盖在上面，淡出后立即可交互
                    ZhuriRoot()
                    if (showSplash) {
                        LaunchSplash(onFinish = { showSplash = false })
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // 部分系统在失焦 / 切回前台后会把帧率降回默认档，重新申请一次最高刷新率
        if (hasFocus) applyMaxRefreshRate()
    }

    @Suppress("DEPRECATION")
    private fun currentDisplay(): Display? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display else windowManager.defaultDisplay

    private fun resolveMaxRefreshRate() {
        runCatching {
            val display = currentDisplay() ?: return@runCatching
            val current = display.mode
            val best = display.supportedModes.maxWithOrNull(
                compareBy<Display.Mode> { it.refreshRate }
                    .thenBy {
                        // 同为最高刷新率时，优先分辨率与当前一致的模式，避免切换分辨率时闪一下
                        if (it.physicalWidth == current.physicalWidth &&
                            it.physicalHeight == current.physicalHeight
                        ) 1 else 0
                    }
            )
            maxRefreshRate = best?.refreshRate ?: display.refreshRate
            maxModeId = best?.modeId ?: 0
        }
    }

    /**
     * 向系统申请最高刷新率档位（165/144/120Hz 屏幕会切到对应的显示模式）：
     * 同时写 preferredDisplayModeId 与 preferredRefreshRate，旧系统只看后者也能生效。
     * 只做申请不做强制锁帧：系统省电模式或系统级低刷设置下依旧由系统决定。
     */
    private fun applyMaxRefreshRate() {
        val rate = maxRefreshRate
        if (rate <= 0f) return
        runCatching {
            val lp = window.attributes
            if (lp.preferredRefreshRate != rate || lp.preferredDisplayModeId != maxModeId) {
                lp.preferredRefreshRate = rate
                if (maxModeId != 0) lp.preferredDisplayModeId = maxModeId
                window.attributes = lp
            }
        }
    }

    private fun applySystemBarIcons(dark: Boolean) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

@Composable
private fun ZhuriRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as ZhuriApp
    Root(repo = app.repo)
}