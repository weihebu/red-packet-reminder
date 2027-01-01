package com.redpacket.reminder

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.redpacket.reminder.data.AppThemeMode
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.service.RedPacketNotificationListenerService
import com.redpacket.reminder.ui.MainScreen
import com.redpacket.reminder.ui.theme.RedPacketReminderTheme
import com.redpacket.reminder.update.ReleaseInfo
import com.redpacket.reminder.update.UpdateCheckResult
import com.redpacket.reminder.update.UpdateChecker
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var onPermissionRefresh: (() -> Unit)? = null

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            onPermissionRefresh?.invoke()
        }

    @SuppressLint("BatteryLife")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as RedPacketApp
        val currentVersion = BuildConfig.VERSION_NAME

        setContent {
            val settings by app.repository.settings.collectAsState()
            val history by app.repository.history.collectAsState()
            val serviceConnected by RedPacketNotificationListenerService.isConnected.collectAsState()

            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            LaunchedEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            RedPacketReminderTheme(darkTheme = useDarkTheme) {
                var listenerEnabled by remember {
                    mutableStateOf(RedPacketNotificationListenerService.isNotificationAccessEnabled(this))
                }
                var postNotificationsGranted by remember {
                    mutableStateOf(hasPostNotificationPermission())
                }
                var batteryOptimizationIgnored by remember {
                    mutableStateOf(isIgnoringBatteryOptimizations())
                }
                var overlayPermissionGranted by remember {
                    mutableStateOf(Settings.canDrawOverlays(this))
                }
                var fullScreenIntentGranted by remember {
                    mutableStateOf(canUseFullScreenIntent())
                }
                var availableUpdate by remember { mutableStateOf<ReleaseInfo?>(null) }
                var isCheckingUpdate by remember { mutableStateOf(false) }

                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                val refreshPermissions = {
                    listenerEnabled = RedPacketNotificationListenerService.isNotificationAccessEnabled(this)
                    postNotificationsGranted = hasPostNotificationPermission()
                    batteryOptimizationIgnored = isIgnoringBatteryOptimizations()
                    overlayPermissionGranted = Settings.canDrawOverlays(this)
                    fullScreenIntentGranted = canUseFullScreenIntent()
                }
                onPermissionRefresh = refreshPermissions

                LaunchedEffect(Unit) {
                    val result = UpdateChecker.checkLatestRelease(currentVersion)
                    if (result is UpdateCheckResult.UpdateAvailable) {
                        availableUpdate = result.release
                    }
                }

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            refreshPermissions()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                MainScreen(
                    currentVersionName = currentVersion,
                    settings = settings,
                    history = history,
                    notificationListenerEnabled = listenerEnabled,
                    serviceConnected = serviceConnected,
                    postNotificationsGranted = postNotificationsGranted,
                    batteryOptimizationIgnored = batteryOptimizationIgnored,
                    overlayPermissionGranted = overlayPermissionGranted,
                    fullScreenIntentGranted = fullScreenIntentGranted,
                    availableUpdate = availableUpdate,
                    isCheckingUpdate = isCheckingUpdate,
                    snackbarHostState = snackbarHostState,
                    onRefreshPermissions = {
                        refreshPermissions()
                        coroutineScope.launch {
                            val summary = if (listenerEnabled && postNotificationsGranted) {
                                "权限状态已刷新：核心权限已就绪"
                            } else {
                                "权限状态已刷新：仍有未授权项"
                            }
                            snackbarHostState.showSnackbar(summary)
                        }
                    },
                    onOpenAppInfo = {
                        startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", packageName, null)
                            )
                        )
                    },
                    onOpenNotificationAccess = {
                        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    onRequestPostNotificationPermission = {
                        requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                    onRequestIgnoreBatteryOptimizations = {
                        runCatching {
                            startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    Uri.parse("package:$packageName")
                                )
                            )
                        }.onFailure {
                            runCatching {
                                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                            }
                        }
                    },
                    onRequestOverlayPermission = {
                        runCatching {
                            startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:$packageName")
                                )
                            )
                        }.onFailure {
                            runCatching {
                                startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", packageName, null)
                                    )
                                )
                            }
                        }
                    },
                    onRequestFullScreenIntentPermission = {
                        runCatching {
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                                        Uri.parse("package:$packageName")
                                    )
                                )
                            } else {
                                startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", packageName, null)
                                    )
                                )
                            }
                        }.onFailure {
                            runCatching {
                                startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", packageName, null)
                                    )
                                )
                            }
                        }
                    },
                    onUpdateSettings = { transform ->
                        app.repository.updateSettings(transform)
                    },
                    onPreviewSound = { preset ->
                        app.alertManager.previewSound(preset)
                    },
                    onTestAlert = {
                        val now = System.currentTimeMillis()
                        app.repository.addRecord(
                            RedPacketRecord(
                                id = now,
                                packageName = packageName,
                                appName = "测试",
                                title = "红包雷达测试",
                                content = "[微信红包] 恭喜发财，大吉大利！",
                                matchedKeyword = "[微信红包]",
                                timestampMillis = now
                            )
                        )
                        app.alertManager.triggerAlert(
                            appName = "微信（测试）",
                            title = "家庭群",
                            content = "[微信红包] 恭喜发财，大吉大利！",
                            settings = settings
                        )
                    },
                    onClearHistory = {
                        app.repository.clearHistory()
                    },
                    onCheckUpdate = { onReady ->
                        if (!isCheckingUpdate) {
                            coroutineScope.launch {
                                isCheckingUpdate = true
                                when (val result = UpdateChecker.checkLatestRelease(currentVersion)) {
                                    is UpdateCheckResult.UpdateAvailable -> {
                                        availableUpdate = result.release
                                        onReady(result.release)
                                    }
                                    is UpdateCheckResult.UpToDate -> {
                                        availableUpdate = null
                                        snackbarHostState.showSnackbar("当前已是最新版本 v$currentVersion")
                                    }
                                    is UpdateCheckResult.Error -> {
                                        snackbarHostState.showSnackbar("检查更新失败：${result.message}")
                                    }
                                }
                                isCheckingUpdate = false
                            }
                        }
                    },
                    onOpenBrowserUrl = { url ->
                        runCatching {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }.onFailure {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("无法打开浏览器，请检查链接格式")
                            }
                        }
                    }
                )
            }
        }
    }

    private fun hasPostNotificationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    private fun isIgnoringBatteryOptimizations(): Boolean {
        val powerManager = getSystemService(PowerManager::class.java) ?: return false
        return runCatching {
            powerManager.isIgnoringBatteryOptimizations(packageName)
        }.getOrDefault(false)
    }

    private fun canUseFullScreenIntent(): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return true
        }
        val manager = getSystemService(android.app.NotificationManager::class.java) ?: return false
        return runCatching {
            manager.canUseFullScreenIntent()
        }.getOrDefault(false)
    }
}
