package com.gathin.tvhome

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings

/** Mở Cài đặt hệ thống, thử lần lượt các đường dự phòng (TCL chặn Settings.ACTION_SETTINGS). */
fun Context.openTvSettings(clearTask: Boolean) {
    val flags = Intent.FLAG_ACTIVITY_NEW_TASK or (if (clearTask) Intent.FLAG_ACTIVITY_CLEAR_TASK else 0)
    val candidates = listOfNotNull(
        Intent(Settings.ACTION_SETTINGS),
        packageManager.getLeanbackLaunchIntentForPackage("com.android.tv.settings"),
        Intent().setComponent(ComponentName("com.tcl.settings", "com.tcl.settings.MainActivity")),
    )
    for (intent in candidates) {
        if (runCatching { startActivity(intent.addFlags(flags)) }.isSuccess) return
    }
}

/**
 * Trang Bluetooth của tivi (app không tự bật/tắt Bluetooth trên Android 13+); null nếu firmware không có
 * màn Bluetooth riêng (ví dụ Android TV 14 gốc) để ẩn dòng đi.
 */
fun Context.bluetoothIntent(): Intent? {
    val standard = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
    val resolved = packageManager.resolveActivity(standard, PackageManager.MATCH_DEFAULT_ONLY) ?: return null
    return if (resolved.activityInfo?.name?.contains("CTSDummy") == true) null else standard
}
