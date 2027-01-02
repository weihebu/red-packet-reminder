package com.redpacket.reminder.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redpacket.reminder.data.AlertSoundPreset
import com.redpacket.reminder.data.AppThemeMode
import com.redpacket.reminder.data.DirectJumpMode
import com.redpacket.reminder.data.MonitoredApp
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.data.ReminderSettings
import com.redpacket.reminder.ui.theme.LocalGlassPalette
import com.redpacket.reminder.update.ReleaseInfo
import com.redpacket.reminder.update.UpdateChecker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MainScreen(
    currentVersionName: String,
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    serviceConnected: Boolean,
    postNotificationsGranted: Boolean,
    batteryOptimizationIgnored: Boolean,
    overlayPermissionGranted: Boolean,
    fullScreenIntentGranted: Boolean,
    backgroundStartAllowed: Boolean,
    availableUpdate: ReleaseInfo?,
    isCheckingUpdate: Boolean,
    snackbarHostState: SnackbarHostState,
    onRefreshPermissions: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenSystemPermissions: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onRequestIgnoreBatteryOptimizations: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestFullScreenIntentPermission: () -> Unit,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onPreviewSound: (AlertSoundPreset) -> Unit,
    onTestAlert: () -> Unit,
    onClearHistory: () -> Unit,
    onCheckUpdate: ((ReleaseInfo) -> Unit) -> Unit,
    onOpenBrowserUrl: (String) -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }
    var dialogRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    val glass = LocalGlassPalette.current

    BackHandler(enabled = showSettings) {
        showSettings = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(glass.bgTop, glass.bgMid, glass.bgBottom)
                )
            )
    ) {
        // Subtle atmospheric ambient light orbs behind frosted glass panels
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = (-70).dp, y = (-40).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(glass.ambientOrbPrimary, Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = 120.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(glass.ambientOrbSecondary, Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            GlassTopHeader(
                title = if (!showSettings) "红包雷达" else "设置",
                subtitle = if (!showSettings) "本地通知守护 · 零延迟强提醒" else "外观 · 跳转方式 · 免打扰 · 提示音",
                onBackClick = if (showSettings) ({ showSettings = false }) else null,
                onGearClick = if (!showSettings) ({ showSettings = true }) else null
            )

            Box(modifier = Modifier.weight(1f)) {
                if (!showSettings) {
                    HomeTab(
                        settings = settings,
                        history = history,
                        notificationListenerEnabled = notificationListenerEnabled,
                        serviceConnected = serviceConnected,
                        postNotificationsGranted = postNotificationsGranted,
                        batteryOptimizationIgnored = batteryOptimizationIgnored,
                        overlayPermissionGranted = overlayPermissionGranted,
                        fullScreenIntentGranted = fullScreenIntentGranted,
                        backgroundStartAllowed = backgroundStartAllowed,
                        onRefreshPermissions = onRefreshPermissions,
                        onOpenAppInfo = onOpenAppInfo,
                        onOpenSystemPermissions = onOpenSystemPermissions,
                        onOpenNotificationAccess = onOpenNotificationAccess,
                        onRequestPostNotificationPermission = onRequestPostNotificationPermission,
                        onRequestIgnoreBatteryOptimizations = onRequestIgnoreBatteryOptimizations,
                        onRequestOverlayPermission = onRequestOverlayPermission,
                        onRequestFullScreenIntentPermission = onRequestFullScreenIntentPermission,
                        onToggleMaster = { enabled ->
                            onUpdateSettings { it.copy(masterEnabled = enabled) }
                        },
                        onTestAlert = onTestAlert,
                        onClearHistory = onClearHistory
                    )
                } else {
                    SettingsTab(
                        currentVersionName = currentVersionName,
                        settings = settings,
                        history = history,
                        availableUpdate = availableUpdate,
                        isCheckingUpdate = isCheckingUpdate,
                        onUpdateSettings = onUpdateSettings,
                        onPreviewSound = onPreviewSound,
                        onCheckUpdate = {
                            onCheckUpdate { latest ->
                                dialogRelease = latest
                            }
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }

    val activeRelease = dialogRelease
    if (activeRelease != null) {
        UpdateDownloadDialog(
            release = activeRelease,
            proxyPrefix = settings.downloadProxyPrefix,
            onProxyPrefixChange = { prefix ->
                onUpdateSettings { it.copy(downloadProxyPrefix = prefix) }
            },
            onDownloadDirect = {
                dialogRelease = null
                onOpenBrowserUrl(activeRelease.apkDownloadUrl)
            },
            onDownloadViaProxy = { prefix ->
                dialogRelease = null
                val proxyUrl = UpdateChecker.buildProxyDownloadUrl(
                    directUrl = activeRelease.apkDownloadUrl,
                    proxyPrefix = prefix
                )
                onOpenBrowserUrl(proxyUrl)
            },
            onDismiss = { dialogRelease = null }
        )
    }
}

@Composable
private fun GlassTopHeader(
    title: String,
    subtitle: String,
    onBackClick: (() -> Unit)? = null,
    onGearClick: (() -> Unit)? = null
) {
    val glass = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(glass.miniPillFill)
                        .border(0.75.dp, glass.miniPillBorder, CircleShape)
                        .clickable(onClick = onBackClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = glass.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }
        if (onGearClick != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(glass.miniPillFill)
                    .border(0.75.dp, glass.miniPillBorder, CircleShape)
                    .clickable(onClick = onGearClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "设置",
                    tint = glass.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeTab(
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    serviceConnected: Boolean,
    postNotificationsGranted: Boolean,
    batteryOptimizationIgnored: Boolean,
    overlayPermissionGranted: Boolean,
    fullScreenIntentGranted: Boolean,
    backgroundStartAllowed: Boolean,
    onRefreshPermissions: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenSystemPermissions: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onRequestIgnoreBatteryOptimizations: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestFullScreenIntentPermission: () -> Unit,
    onToggleMaster: (Boolean) -> Unit,
    onTestAlert: () -> Unit,
    onClearHistory: () -> Unit
) {
    val todayCount = remember(history) {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        history.count { it.timestampMillis >= startOfDay }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroGlassRadarCard(
                active = notificationListenerEnabled && settings.masterEnabled,
                masterEnabled = settings.masterEnabled,
                listenerEnabled = notificationListenerEnabled,
                todayCount = todayCount,
                totalCount = history.size,
                enabledAppCount = settings.enabledPackages.size,
                onToggleMaster = onToggleMaster
            )
        }

        item {
            PermissionGlassCard(
                notificationListenerEnabled = notificationListenerEnabled,
                serviceConnected = serviceConnected,
                postNotificationsGranted = postNotificationsGranted,
                batteryOptimizationIgnored = batteryOptimizationIgnored,
                overlayPermissionGranted = overlayPermissionGranted,
                fullScreenIntentGranted = fullScreenIntentGranted,
                backgroundStartAllowed = backgroundStartAllowed,
                onRefreshPermissions = onRefreshPermissions,
                onOpenAppInfo = onOpenAppInfo,
                onOpenSystemPermissions = onOpenSystemPermissions,
                onOpenNotificationAccess = onOpenNotificationAccess,
                onRequestPostNotificationPermission = onRequestPostNotificationPermission,
                onRequestIgnoreBatteryOptimizations = onRequestIgnoreBatteryOptimizations,
                onRequestOverlayPermission = onRequestOverlayPermission,
                onRequestFullScreenIntentPermission = onRequestFullScreenIntentPermission
            )
        }

        item {
            TestAlertGlassCard(
                soundName = settings.alertSoundPreset.displayName,
                onTestAlert = onTestAlert
            )
        }

        item {
            HistoryGlassCard(
                history = history,
                onClearHistory = onClearHistory
            )
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun HeroGlassRadarCard(
    active: Boolean,
    masterEnabled: Boolean,
    listenerEnabled: Boolean,
    todayCount: Int,
    totalCount: Int,
    enabledAppCount: Int,
    onToggleMaster: (Boolean) -> Unit
) {
    val glass = LocalGlassPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "glass_radar")
    val outerScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outer_scale"
    )
    val midScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mid_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(glass.heroStart, glass.heroMid, glass.heroEnd)
                )
            )
            .border(1.dp, glass.heroBorder, RoundedCornerShape(28.dp))
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top status & master switch row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when {
                                !listenerEnabled -> "等待授予权限"
                                masterEnabled -> "红包监听中"
                                else -> "已暂停监听"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) glass.activeGreen
                                    else glass.textSecondary.copy(alpha = 0.45f)
                                )
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = when {
                            !listenerEnabled -> "请按下方引导开启通知使用权"
                            masterEnabled -> "雷达正在后台实时守护"
                            else -> "打开右侧开关即可恢复监听"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                Switch(
                    checked = masterEnabled,
                    onCheckedChange = onToggleMaster
                )
            }

            Spacer(Modifier.height(18.dp))

            // Center translucent concentric glass radar emblem
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringColor = if (active) glass.accent else glass.textSecondary
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .scale(if (active) outerScale else 1f)
                        .clip(CircleShape)
                        .background(ringColor.copy(alpha = if (glass.isDark) 0.08f else 0.10f))
                        .border(1.dp, ringColor.copy(alpha = 0.22f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(if (active) midScale else 1f)
                        .clip(CircleShape)
                        .background(ringColor.copy(alpha = if (glass.isDark) 0.14f else 0.15f))
                        .border(1.dp, ringColor.copy(alpha = 0.30f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) glass.accent.copy(alpha = 0.24f)
                            else glass.miniPillFill
                        )
                        .border(1.dp, glass.heroBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (active) glass.warmGold else glass.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // 4 signature mini translucent glass stat pills inside Hero card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniGlassPill(
                    modifier = Modifier.weight(1f),
                    label = "今日",
                    value = "$todayCount"
                )
                MiniGlassPill(
                    modifier = Modifier.weight(1f),
                    label = "累计",
                    value = "$totalCount"
                )
                MiniGlassPill(
                    modifier = Modifier.weight(1f),
                    label = "应用",
                    value = "${enabledAppCount}个"
                )
                MiniGlassPill(
                    modifier = Modifier.weight(1f),
                    label = "状态",
                    value = if (active) "守护中" else "待机",
                    valueColor = if (active) glass.activeGreen else glass.textSecondary
                )
            }
        }
    }
}

@Composable
private fun MiniGlassPill(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color = LocalGlassPalette.current.textPrimary
) {
    val glass = LocalGlassPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(glass.miniPillFill)
            .border(0.75.dp, glass.miniPillBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun PermissionGlassCard(
    notificationListenerEnabled: Boolean,
    serviceConnected: Boolean,
    postNotificationsGranted: Boolean,
    batteryOptimizationIgnored: Boolean,
    overlayPermissionGranted: Boolean,
    fullScreenIntentGranted: Boolean,
    backgroundStartAllowed: Boolean,
    onRefreshPermissions: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenSystemPermissions: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onRequestIgnoreBatteryOptimizations: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestFullScreenIntentPermission: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val allCoreReady = notificationListenerEnabled && postNotificationsGranted

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (allCoreReady) glass.activeGreen.copy(alpha = 0.16f)
                            else glass.warmGold.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = if (allCoreReady) glass.activeGreen else glass.warmGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "权限状态检测",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary
                    )
                    Text(
                        text = when {
                            allCoreReady && serviceConnected -> "核心权限已就绪 · 监听服务已连接"
                            allCoreReady -> "核心权限已就绪 · 等待系统绑定服务"
                            else -> "请完成以下授权以确保及时提醒"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
            TextButton(
                onClick = onRefreshPermissions,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("刷新")
            }
        }

        Spacer(Modifier.height(10.dp))

        PermissionStatusRow(
            title = "通知使用权（核心）",
            subtitle = if (notificationListenerEnabled) {
                if (serviceConnected) "已授权 · 实时监听中" else "已授权 · 系统调度中"
            } else {
                "用于本地识别微信/QQ红包通知"
            },
            granted = notificationListenerEnabled,
            actionText = "去开启",
            onAction = onOpenNotificationAccess
        )
        GlassDivider()
        PermissionStatusRow(
            title = "发送通知权限",
            subtitle = if (postNotificationsGranted) "已授权 · 可弹出高优先级横幅" else "允许弹出红包强提醒通知",
            granted = postNotificationsGranted,
            actionText = "去授权",
            onAction = onRequestPostNotificationPermission
        )
        GlassDivider()
        PermissionStatusRow(
            title = "后台弹出界面（亮屏直跳）",
            subtitle = if (backgroundStartAllowed) "已授权 · 亮屏可直接跳转聊天框" else "开启后刷抖音/视频时可直接切进微信聊天",
            granted = backgroundStartAllowed,
            actionText = "去开启",
            onAction = onOpenSystemPermissions
        )
        GlassDivider()
        PermissionStatusRow(
            title = "全屏通知（锁屏唤醒）",
            subtitle = if (fullScreenIntentGranted) "已授权 · 锁屏时可弹出全屏提醒" else "开启后锁屏状态也可亮屏全屏提醒",
            granted = fullScreenIntentGranted,
            actionText = "去开启",
            onAction = onRequestFullScreenIntentPermission
        )
        GlassDivider()
        PermissionStatusRow(
            title = "悬浮窗（胶囊直达）",
            subtitle = if (overlayPermissionGranted) "已授权 · 可弹出可滑动取消的悬浮胶囊" else "开启后支持悬浮胶囊直达与自动跳转兜底",
            granted = overlayPermissionGranted,
            actionText = "去开启",
            onAction = onRequestOverlayPermission
        )
        GlassDivider()
        PermissionStatusRow(
            title = "后台保活（忽略电池优化）",
            subtitle = if (batteryOptimizationIgnored) "已开启 · 不易被系统后台清理" else "建议开启以防锁屏漏提醒",
            granted = batteryOptimizationIgnored,
            actionText = "去开启",
            onAction = onRequestIgnoreBatteryOptimizations
        )

        if (!notificationListenerEnabled) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(glass.miniPillFill)
                    .border(0.75.dp, glass.miniPillBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Android 13+ 若提示「由受限设置控制」：",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.warmGold
                )
                Text(
                    text = "1. 点下方「解除受限」→ 滑到底部开启「允许受限制的设置」（原生安卓在右上角 ⋮）",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textPrimary
                )
                Text(
                    text = "2. 返回点「通知使用权」→ 开启「红包雷达」开关",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textPrimary
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenAppInfo,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("1. 解除受限", maxLines = 1)
                }
                Button(
                    onClick = onOpenNotificationAccess,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("2. 通知使用权", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionText: String,
    onAction: () -> Unit
) {
    val glass = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = glass.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
        }
        Spacer(Modifier.width(10.dp))
        if (granted) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.activeGreen.copy(alpha = 0.14f))
                    .border(0.75.dp, glass.activeGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "已授权",
                    tint = glass.activeGreen,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "已授权",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.activeGreen
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.warmGold.copy(alpha = 0.16f))
                    .border(0.75.dp, glass.warmGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.warmGold
                )
            }
        }
    }
}

@Composable
private fun TestAlertGlassCard(
    soundName: String,
    onTestAlert: () -> Unit
) {
    val glass = LocalGlassPalette.current
    GlassCard(onClick = onTestAlert) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(glass.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = glass.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "测试提醒效果",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "提示音：$soundName · 震动 · 语音播报",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(glass.miniPillFill)
                    .border(1.dp, glass.navPillBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "试一下",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.textPrimary
                )
            }
        }
    }
}

@Composable
private fun HistoryGlassCard(
    history: List<RedPacketRecord>,
    onClearHistory: () -> Unit
) {
    val glass = LocalGlassPalette.current
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = glass.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "最近红包记录",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary
                )
            }
            if (history.isNotEmpty()) {
                TextButton(
                    onClick = onClearHistory,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "清空",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("清空")
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = glass.textSecondary.copy(alpha = 0.55f),
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "暂无红包捕获记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textPrimary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "开启通知使用权后，收到红包通知会自动记录并强提醒",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        } else {
            history.take(25).forEachIndexed { index, record ->
                HistoryRow(record = record)
                if (index < minOf(history.size, 25) - 1) {
                    GlassDivider()
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(record: RedPacketRecord) {
    val glass = LocalGlassPalette.current
    val timeText = remember(record.timestampMillis) {
        SimpleDateFormat("MM-dd HH:mm:ss", Locale.CHINA).format(Date(record.timestampMillis))
    }
    val badgeColor = glassAppColor(record.packageName)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(badgeColor.copy(alpha = 0.18f))
                .border(0.75.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = record.appName.take(1).ifBlank { "红" },
                color = badgeColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${record.appName} · ${record.title}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = record.content,
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsTab(
    currentVersionName: String,
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    availableUpdate: ReleaseInfo?,
    isCheckingUpdate: Boolean,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onPreviewSound: (AlertSoundPreset) -> Unit,
    onCheckUpdate: () -> Unit
) {
    val glass = LocalGlassPalette.current
    var editingTriggerKeywords by remember { mutableStateOf(false) }
    var editingIgnoreKeywords by remember { mutableStateOf(false) }
    var editingWhitelistGroups by remember { mutableStateOf(false) }
    var editingQuietHourTarget by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Appearance Theme (3-way manual selection: System / Light / Dark)
        item {
            SettingsGlassGroup(title = "外观主题") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) glass.accent.copy(alpha = 0.18f)
                                    else glass.miniPillFill
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) glass.accent.copy(alpha = 0.55f)
                                    else glass.miniPillBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onUpdateSettings { it.copy(themeModeId = mode.id) }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) glass.textPrimary else glass.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // 2. Direct Jump Mode (2-way selection: Floating Capsule / Smart Direct)
        item {
            SettingsGlassGroup(title = "跳转方式") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DirectJumpMode.entries.forEach { mode ->
                        val selected = settings.directJumpMode == mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) glass.accent.copy(alpha = 0.16f)
                                    else glass.miniPillFill
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) glass.accent.copy(alpha = 0.55f)
                                    else glass.miniPillBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    onUpdateSettings { it.copy(directJumpModeId = mode.id) }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "已选中",
                                    tint = glass.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Quiet Hours (swapped with Check Update; modal iOS wheel picker on tap)
        item {
            SettingsGlassGroup(title = "免打扰时段") {
                IconToggleRow(
                    icon = Icons.Rounded.Bedtime,
                    iconTint = Color(0xFFA78BFA),
                    title = "开启免打扰",
                    subtitle = "设定时段内暂停响铃、震动与播报",
                    checked = settings.quietHoursEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(quietHoursEnabled = enabled) }
                    }
                )
                if (settings.quietHoursEnabled) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuietTimePill(
                            modifier = Modifier.weight(1f),
                            label = "开始时间",
                            hour = settings.quietStartHour,
                            onClick = { editingQuietHourTarget = "start" }
                        )
                        QuietTimePill(
                            modifier = Modifier.weight(1f),
                            label = "结束时间",
                            hour = settings.quietEndHour,
                            onClick = { editingQuietHourTarget = "end" }
                        )
                    }
                }
            }
        }

        // 4. Built-in Alert Sounds section (tap any tone to select & immediately audition!)
        item {
            SettingsGlassGroup(title = "提示音设置") {
                IconToggleRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    iconTint = glass.accent,
                    title = "开启提示音",
                    subtitle = "当前：${settings.alertSoundPreset.displayName}（点击下方音色试听）",
                    checked = settings.soundEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(soundEnabled = enabled) }
                    }
                )
                if (settings.soundEnabled) {
                    GlassDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlertSoundPreset.entries.forEach { preset ->
                            val selected = settings.alertSoundPreset == preset
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) glass.accent.copy(alpha = 0.16f)
                                        else glass.miniPillFill
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) glass.accent.copy(alpha = 0.55f)
                                        else glass.miniPillBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        onUpdateSettings { it.copy(alertSoundId = preset.id) }
                                        onPreviewSound(preset)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = if (selected) glass.accent else glass.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = preset.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = glass.textPrimary
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = glass.textSecondary
                                        )
                                    }
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "已选中",
                                        tint = glass.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Other Alert Channels
        item {
            SettingsGlassGroup(title = "提醒方式") {
                IconToggleRow(
                    icon = Icons.Rounded.Vibration,
                    iconTint = glass.warmGold,
                    title = "三段节奏强震动",
                    subtitle = "静音放口袋也能明显感知",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(vibrationEnabled = enabled) } }
                )
                GlassDivider()
                IconToggleRow(
                    icon = Icons.Rounded.RecordVoiceOver,
                    iconTint = glass.activeGreen,
                    title = "中文语音播报（TTS）",
                    subtitle = "播报“来红包了，来自某某”",
                    checked = settings.ttsEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(ttsEnabled = enabled) } }
                )
                GlassDivider()
                IconToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = glass.accent,
                    title = "顶部悬浮提醒通知",
                    subtitle = "点击通知直达原聊天窗口",
                    checked = settings.bannerEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(bannerEnabled = enabled) } }
                )
            }
        }

        // 6. Monitored Apps
        item {
            SettingsGlassGroup(title = "监听应用") {
                MonitoredApp.entries.forEachIndexed { index, app ->
                    val checked = app.packageName in settings.enabledPackages
                    val brandColor = glassAppColor(app.packageName)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(brandColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.displayName.take(1),
                                    color = brandColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = app.displayName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                        Switch(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                onUpdateSettings { current ->
                                    val next = current.enabledPackages.toMutableSet()
                                    if (isChecked) next.add(app.packageName) else next.remove(app.packageName)
                                    current.copy(enabledPackages = next)
                                }
                            }
                        )
                    }
                    if (index < MonitoredApp.entries.lastIndex) {
                        GlassDivider()
                    }
                }
            }
        }

        // 7. Keywords & VIP Group Whitelist
        item {
            SettingsGlassGroup(title = "关键词与白名单") {
                IconToggleRow(
                    icon = Icons.Rounded.Shield,
                    iconTint = glass.warmGold,
                    title = "仅监听指定群（VIP 白名单）",
                    subtitle = "开启后只响应下方重点群，其他群彻底静默",
                    checked = settings.whitelistOnlyEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(whitelistOnlyEnabled = enabled) }
                    }
                )
                if (settings.whitelistOnlyEnabled) {
                    Spacer(Modifier.height(6.dp))
                    KeywordChipsBlock(
                        title = "重点群名（支持模糊包含）",
                        keywords = settings.whitelistGroups,
                        onEdit = { editingWhitelistGroups = true },
                        onRemove = { target ->
                            onUpdateSettings { it.copy(whitelistGroups = it.whitelistGroups - target) }
                        }
                    )
                    if (settings.whitelistGroups.isEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "尚未添加重点群，请点「添加」输入群名关键字（如“公司大群”），否则暂不会触发提醒。",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.warmGold
                        )
                    }
                }
                GlassDivider()
                KeywordChipsBlock(
                    title = "触发关键词",
                    keywords = settings.triggerKeywords,
                    onEdit = { editingTriggerKeywords = true },
                    onRemove = { target ->
                        onUpdateSettings { it.copy(triggerKeywords = it.triggerKeywords - target) }
                    }
                )
                GlassDivider()
                KeywordChipsBlock(
                    title = "忽略关键词（黑名单 / 屏蔽群名）",
                    keywords = settings.ignoreKeywords,
                    onEdit = { editingIgnoreKeywords = true },
                    onRemove = { target ->
                        onUpdateSettings { it.copy(ignoreKeywords = it.ignoreKeywords - target) }
                    }
                )
            }
        }

        // 8. Update section (at the VERY BOTTOM — ONLY place showing red dot!)
        item {
            SettingsGlassGroup(title = "版本与更新") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isCheckingUpdate) {
                            onCheckUpdate()
                        }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(glass.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = glass.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "检查更新",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = glass.textPrimary
                                )
                                if (availableUpdate != null) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(glass.alertRed)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "新版本 ${availableUpdate.tagName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = glass.alertRed
                                    )
                                }
                            }
                            Text(
                                text = "当前 v$currentVersionName · 支持直连 / 代理下载",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }
                    }

                    if (isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else if (availableUpdate != null) {
                        FilledTonalButton(
                            onClick = onCheckUpdate,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text("去更新")
                        }
                    } else {
                        TextButton(onClick = onCheckUpdate) {
                            Text("检查")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    if (editingTriggerKeywords) {
        KeywordEditDialog(
            title = "编辑触发关键词",
            hint = "每行一个关键词，通知包含任意一个即触发提醒",
            initialKeywords = settings.triggerKeywords,
            onDismiss = { editingTriggerKeywords = false },
            onSave = { updated ->
                onUpdateSettings { it.copy(triggerKeywords = updated) }
                editingTriggerKeywords = false
            }
        )
    }

    if (editingIgnoreKeywords) {
        KeywordEditDialog(
            title = "编辑忽略关键词",
            hint = "每行一个关键词或群名，命中则自动忽略",
            initialKeywords = settings.ignoreKeywords,
            onDismiss = { editingIgnoreKeywords = false },
            onSave = { updated ->
                onUpdateSettings { it.copy(ignoreKeywords = updated) }
                editingIgnoreKeywords = false
            }
        )
    }

    if (editingWhitelistGroups) {
        val recentGroups = remember(history) {
            history.map { it.title.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(6)
        }
        KeywordEditDialog(
            title = "编辑重点群白名单",
            hint = "每行一个群名关键字（模糊包含即可，如输入“某某科技”即可匹配完整公司群名）",
            initialKeywords = settings.whitelistGroups,
            quickSuggestions = recentGroups,
            onDismiss = { editingWhitelistGroups = false },
            onSave = { updated ->
                onUpdateSettings { it.copy(whitelistGroups = updated) }
                editingWhitelistGroups = false
            }
        )
    }

    editingQuietHourTarget?.let { target ->
        val isStart = target == "start"
        val initialHour = if (isStart) settings.quietStartHour else settings.quietEndHour
        QuietHourPickerDialog(
            title = if (isStart) "选择免打扰开始时间" else "选择免打扰结束时间",
            label = if (isStart) "开始时间" else "结束时间",
            initialHour = initialHour,
            onDismiss = { editingQuietHourTarget = null },
            onConfirm = { chosenHour ->
                onUpdateSettings { current ->
                    if (isStart) current.copy(quietStartHour = chosenHour)
                    else current.copy(quietEndHour = chosenHour)
                }
                editingQuietHourTarget = null
            }
        )
    }
}

@Composable
private fun QuietTimePill(
    label: String,
    hour: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(glass.miniPillFill)
            .border(1.dp, glass.miniPillBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = String.format(Locale.CHINA, "%02d:00", hour.coerceIn(0, 23)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = glass.textPrimary
            )
        }
        Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = glass.accent,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun QuietHourPickerDialog(
    title: String,
    label: String,
    initialHour: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var selectedHour by remember(initialHour) { mutableStateOf(initialHour.coerceIn(0, 23)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                com.redpacket.reminder.ui.components.IosHourWheelPicker(
                    modifier = Modifier.fillMaxWidth(0.75f),
                    label = label,
                    hour = selectedHour,
                    onHourChange = { selectedHour = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedHour) },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun UpdateDownloadDialog(
    release: ReleaseInfo,
    proxyPrefix: String,
    onProxyPrefixChange: (String) -> Unit,
    onDownloadDirect: () -> Unit,
    onDownloadViaProxy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val presets = ReminderSettings.PRESET_DOWNLOAD_PROXIES
    val initialSelected = remember(proxyPrefix) {
        presets.firstOrNull { it.trimEnd('/') == proxyPrefix.trim().trimEnd('/') }
            ?: ReminderSettings.DEFAULT_DOWNLOAD_PROXY
    }
    var selectedProxy by remember(initialSelected) { mutableStateOf(initialSelected) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "发现新版本 ${release.tagName}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "选择加速代理节点：",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        val label = preset.removePrefix("https://").removeSuffix("/")
                        FilterChip(
                            selected = selectedProxy == preset,
                            onClick = {
                                selectedProxy = preset
                                onProxyPrefixChange(preset)
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onDownloadViaProxy(selectedProxy) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("代理加速下载（浏览器）")
                    }
                    FilledTonalButton(
                        onClick = onDownloadDirect,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("直连下载（GitHub 官方）")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("暂不更新")
            }
        }
    )
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(24.dp)
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(glass.cardFill)
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(glass.cardBorderTop, glass.cardBorderBottom)
            ),
            shape = shape
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(modifier = baseModifier.padding(16.dp)) {
        content()
    }
}

@Composable
private fun SettingsGlassGroup(
    title: String,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = glass.textSecondary,
            modifier = Modifier.padding(start = 6.dp)
        )
        GlassCard {
            content()
        }
    }
}

@Composable
private fun GlassDivider() {
    val glass = LocalGlassPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(0.5.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        glass.dividerColor,
                        glass.dividerColor,
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
private fun IconToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val glass = LocalGlassPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeywordChipsBlock(
    title: String,
    keywords: List<String>,
    onEdit: () -> Unit,
    onRemove: (String) -> Unit
) {
    val glass = LocalGlassPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
        TextButton(onClick = onEdit) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "编辑",
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text("编辑")
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keywords.forEach { keyword ->
            InputChip(
                selected = false,
                onClick = { onRemove(keyword) },
                label = { Text(keyword) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "移除 $keyword",
                        modifier = Modifier.size(15.dp)
                    )
                }
            )
        }
        AssistChip(
            onClick = onEdit,
            label = { Text("添加") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "添加",
                    modifier = Modifier.size(15.dp)
                )
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeywordEditDialog(
    title: String,
    hint: String,
    initialKeywords: List<String>,
    quickSuggestions: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var text by remember { mutableStateOf(initialKeywords.joinToString("\n")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 4,
                    maxLines = 8
                )
                if (quickSuggestions.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "最近收过红包的群（点击一键添加）：",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickSuggestions.forEach { groupName ->
                            AssistChip(
                                onClick = {
                                    val existing = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
                                    if (groupName !in existing) {
                                        text = (existing + groupName).joinToString("\n")
                                    }
                                },
                                label = {
                                    Text(
                                        text = groupName,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val parsed = text.lines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                onSave(parsed)
            }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

private fun glassAppColor(packageName: String): Color = when (packageName) {
    MonitoredApp.WECHAT.packageName -> Color(0xFF34D399)
    MonitoredApp.QQ.packageName -> Color(0xFF60A5FA)
    MonitoredApp.WECOM.packageName -> Color(0xFF818CF8)
    MonitoredApp.DINGTALK.packageName -> Color(0xFF38BDF8)
    MonitoredApp.ALIPAY.packageName -> Color(0xFFFBBF24)
    else -> Color(0xFFF87171)
}
