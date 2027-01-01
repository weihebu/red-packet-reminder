package com.redpacket.reminder.alert

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings

object XiaomiPermissionHelper {

    private const val OP_BACKGROUND_START_ACTIVITY = 10021

    fun isXiaomiDevice(): Boolean {
        val brand = Build.BRAND.orEmpty().lowercase()
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()
        return brand in setOf("xiaomi", "redmi", "poco") ||
            manufacturer in setOf("xiaomi", "redmi", "poco")
    }

    /**
     * Checks Xiaomi HyperOS / MIUI's dedicated "后台弹出界面" permission (AppOps 10021).
     * On non-Xiaomi devices, returns whether overlay permission is granted.
     */
    fun isBackgroundStartAllowed(context: Context): Boolean {
        if (!isXiaomiDevice()) {
            return Settings.canDrawOverlays(context)
        }
        return runCatching {
            val ops = context.getSystemService(AppOpsManager::class.java) ?: return false
            val method = ops.javaClass.getMethod(
                "checkOpNoThrow",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                String::class.java
            )
            val result = method.invoke(
                ops,
                OP_BACKGROUND_START_ACTIVITY,
                Process.myUid(),
                context.packageName
            ) as? Int
            result == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(Settings.canDrawOverlays(context))
    }

    /**
     * Opens Xiaomi's dedicated App Permission Editor (containing 后台弹出界面 / 锁屏显示 / 显示悬浮窗),
     * falling back to standard App Info settings on other devices.
     */
    fun openPermissionSettings(context: Context) {
        if (isXiaomiDevice()) {
            val miuiIntent = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                putExtra("extra_pkgname", context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(miuiIntent) }.isSuccess) {
                return
            }
        }
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
