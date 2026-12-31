package com.redpacket.reminder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.service.RedPacketNotificationListenerService
import com.redpacket.reminder.ui.MainScreen
import com.redpacket.reminder.ui.theme.RedPacketReminderTheme

class MainActivity : ComponentActivity() {

    private var onPermissionRefresh: (() -> Unit)? = null

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            onPermissionRefresh?.invoke()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as RedPacketApp

        setContent {
            RedPacketReminderTheme {
                val settings by app.repository.settings.collectAsState()
                val history by app.repository.history.collectAsState()
                var listenerEnabled by remember {
                    mutableStateOf(RedPacketNotificationListenerService.isNotificationAccessEnabled(this))
                }
                var postNotificationsGranted by remember {
                    mutableStateOf(hasPostNotificationPermission())
                }

                val refreshPermissions = {
                    listenerEnabled = RedPacketNotificationListenerService.isNotificationAccessEnabled(this)
                    postNotificationsGranted = hasPostNotificationPermission()
                }
                onPermissionRefresh = refreshPermissions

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
                    settings = settings,
                    history = history,
                    notificationListenerEnabled = listenerEnabled,
                    postNotificationsGranted = postNotificationsGranted,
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
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onUpdateSettings = { transform ->
                        app.repository.updateSettings(transform)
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
                    }
                )
            }
        }
    }

    private fun hasPostNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
