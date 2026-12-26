package com.gathin.tvhome

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class HomeKeyService : AccessibilityService() {
    private var cfg = LauncherConfig()
    private val handler = Handler(Looper.getMainLooper())
    private var learnUntilMs = 0L
    private var learnId: String? = null
    private var learnedId: String? = null
    private var volDir = 0
    private var blankView: View? = null
    private var unblankKeyCode = 0
    private var blankOffReceiver: BroadcastReceiver? = null

    private val volRunnable = object : Runnable {
        override fun run() {
            if (volDir != 0) {
                val am = getSystemService(AudioManager::class.java)
                am?.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    if (volDir > 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
                    AudioManager.FLAG_SHOW_UI
                )
                handler.postDelayed(this, 140)
            }
        }
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                ConfigStore.ACTION_RELOAD_CONFIG -> cfg = ConfigStore.load(this@HomeKeyService)
                ConfigStore.ACTION_LEARN_KEY, "com.gathin.tvhome.LEARN_KEY" -> {
                    val id = intent.getStringExtra("id")
                    if (id == null || id != learnedId) {
                        learnId = id
                        learnUntilMs = System.currentTimeMillis() + 20_000L
                    }
                }
                ConfigStore.ACTION_TYPE_TEXT, "com.gathin.tvhome.TYPE_TEXT" -> {
                    val text = intent.getStringExtra("b64")?.let {
                        runCatching { String(android.util.Base64.decode(it, android.util.Base64.DEFAULT), Charsets.UTF_8) }.getOrNull()
                    } ?: intent.getStringExtra("text") ?: return
                    if (injectText(text)) resultCode = 1
                }
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        running = this
        cfg = ConfigStore.load(this)
        val filter = IntentFilter().apply {
            addAction(ConfigStore.ACTION_RELOAD_CONFIG)
            addAction(ConfigStore.ACTION_LEARN_KEY)
            addAction("com.gathin.tvhome.LEARN_KEY")
            addAction(ConfigStore.ACTION_TYPE_TEXT)
            addAction("com.gathin.tvhome.TYPE_TEXT")
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(receiver, filter)
        }
    }

    override fun onDestroy() {
        if (running === this) running = null
        hideBlank()
        handler.removeCallbacks(volRunnable)
        handler.removeCallbacks(resumeFilter)
        runCatching { unregisterReceiver(receiver) }
        super.onDestroy()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        hideBlank()
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!cfg.stockHomeRedirect || event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return
        if ((cfg.stockHomePackage.isNotBlank() && pkg == cfg.stockHomePackage) ||
            pkg == "com.google.android.tvlauncher" ||
            pkg == "com.google.android.apps.tv.launcherx" ||
            pkg == "com.google.android.leanbacklauncher" ||
            pkg == "com.mitv.tvhome"
        ) {
            android.util.Log.i("CleanTxaBoot", "stock home seen, opening this one")
            launchHome()
        }
    }

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (handleUnblankKey(event)) return true
        val code = event.keyCode
        val scan = event.scanCode

        if (System.currentTimeMillis() < learnUntilMs && event.action == KeyEvent.ACTION_DOWN) {
            learnUntilMs = 0L
            val idPart = learnId?.let { " id=$it" }.orEmpty()
            learnedId = learnId
            android.util.Log.i("CleanTxaKey", "key=$code scan=$scan$idPart")
            sendBroadcast(
                Intent(ConfigStore.ACTION_KEY_LEARNED)
                    .setPackage(packageName)
                    .putExtra("keycode", code)
                    .putExtra("scancode", scan)
            )
            return true
        }

        // Mi TV: bộ lọc phím chặn nút âm lượng -> tạm tắt bộ lọc 4 giây để nút chạy như thường.
        if (cfg.volumePausesFilter && (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            pauseKeyFilter()
            return false
        }

        if (cfg.volumeKeyRepeat && (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                volDir = if (code == KeyEvent.KEYCODE_VOLUME_UP) 1 else -1
                handler.removeCallbacks(volRunnable)
                handler.postDelayed(volRunnable, 350)
            } else if (event.action == KeyEvent.ACTION_UP) {
                volDir = 0
                handler.removeCallbacks(volRunnable)
            }
            return false
        }

        if (event.action != KeyEvent.ACTION_DOWN) return false

        if (code == KeyEvent.KEYCODE_HOME && cfg.stockHomeRedirect) {
            launchHome()
            return true
        }

        if (!isNavigationKey(code)) {
            // Mở đè Home gốc trên Google TV (4.1.5): vẫn xử lý nút app và nút Cài đặt từ bảng phím remote.
            val mappedTarget = cfg.appKeys[code] ?: cfg.appScancodes[scan]
            if (mappedTarget != null) {
                launchTarget(mappedTarget)
                return true
            }

            if (code in cfg.settingsKeycodes || scan in cfg.settingsKeycodes) {
                openSystemSettings()
                return true
            }
        }

        return false
    }

    private val resumeFilter = Runnable { setKeyFilter(true) }

    private fun pauseKeyFilter() {
        setKeyFilter(false)
        handler.removeCallbacks(resumeFilter)
        handler.postDelayed(resumeFilter, 4_000)
    }

    private fun setKeyFilter(on: Boolean) {
        if (!on) hideBlank()
        val info = serviceInfo ?: return
        val flag = AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        info.flags = if (on) info.flags or flag else info.flags and flag.inv()
        serviceInfo = info
    }

    @Suppress("DEPRECATION")
    private fun showBlank(): Boolean {
        if (blankView != null) return true
        val wm = getSystemService(WindowManager::class.java) ?: return false
        val v = View(this).apply { setBackgroundColor(Color.BLACK) }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
            PixelFormat.OPAQUE,
        ).apply {
            screenBrightness = 0f
        }
        try {
            wm.addView(v, lp)
        } catch (_: RuntimeException) {
            return false
        }
        blankView = v
        unblankKeyCode = 0
        val r = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                hideBlank()
            }
        }
        blankOffReceiver = r
        val f = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(r, f, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(r, f)
        }
        return true
    }

    fun hideBlank() {
        blankOffReceiver?.let { r ->
            runCatching { unregisterReceiver(r) }
            blankOffReceiver = null
        }
        val v = blankView ?: return
        runCatching { getSystemService(WindowManager::class.java)?.removeView(v) }
        blankView = null
    }

    private fun handleUnblankKey(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (unblankKeyCode != 0) {
            if (code == unblankKeyCode) {
                if (event.action == KeyEvent.ACTION_UP) unblankKeyCode = 0
                return true
            }
            if (event.action == KeyEvent.ACTION_DOWN) unblankKeyCode = 0
        }
        if (blankView == null || event.action != KeyEvent.ACTION_DOWN) return false
        if (code == KeyEvent.KEYCODE_VOLUME_UP ||
            code == KeyEvent.KEYCODE_VOLUME_DOWN ||
            code == KeyEvent.KEYCODE_VOLUME_MUTE
        ) return false
        hideBlank()
        if (code == KeyEvent.KEYCODE_POWER ||
            code == KeyEvent.KEYCODE_SLEEP ||
            code == KeyEvent.KEYCODE_WAKEUP
        ) return false
        unblankKeyCode = code
        return true
    }

    private fun isNavigationKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_UP,
        KeyEvent.KEYCODE_DPAD_DOWN,
        KeyEvent.KEYCODE_DPAD_LEFT,
        KeyEvent.KEYCODE_DPAD_RIGHT,
        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BACK -> true
        else -> false
    }

    private fun launchHome(openLibrary: Boolean = false) {
        runCatching {
            val intent = Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            if (openLibrary) intent.action = ConfigStore.ACTION_OPEN_LIBRARY
            startActivity(intent)
        }
    }

    private fun openSystemSettings() = openTvSettings(cfg.settingsKeyClearTask)

    private fun launchTarget(target: String) {
        when (target) {
            "recents" -> performGlobalAction(GLOBAL_ACTION_RECENTS)
            "library" -> launchHome(openLibrary = true)
            "sleep" -> if (Build.VERSION.SDK_INT >= 28) performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            else -> {
                val i = packageManager.getLeanbackLaunchIntentForPackage(target)
                    ?: packageManager.getLaunchIntentForPackage(target)
                    ?: return
                runCatching { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            }
        }
    }

    private fun injectText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    companion object {
        @Volatile
        private var running: HomeKeyService? = null

        fun recentsNow(): Boolean = running?.performGlobalAction(GLOBAL_ACTION_RECENTS) == true

        fun sleepNow(): Boolean =
            Build.VERSION.SDK_INT >= 28 && running?.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) == true

        /** Hiện dòng "Tắt hình, vẫn nghe tiếng" khi dịch vụ phím đang chạy và bắt phím remote. */
        fun canBlank(): Boolean {
            val s = running ?: return false
            val info = s.serviceInfo ?: return false
            return (info.flags and AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS) != 0
        }

        fun blankScreen(): Boolean {
            val s = running ?: return false
            return canBlank() && s.showBlank()
        }
    }
}

