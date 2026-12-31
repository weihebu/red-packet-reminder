package com.redpacket.reminder.ui

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redpacket.reminder.data.MonitoredApp
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.data.ReminderSettings
import com.redpacket.reminder.ui.theme.MorandiPalette
import com.redpacket.reminder.update.ReleaseInfo
import com.redpacket.reminder.update.UpdateChecker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    currentVersionName: String,
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
    availableUpdate: ReleaseInfo?,
    isCheckingUpdate: Boolean,
    snackbarHostState: SnackbarHostState,
    onOpenAppInfo: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onTestAlert: () -> Unit,
    onClearHistory: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenBrowserUrl: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Column {
                        Text(
                            text = if (selectedTab == 0) "红包雷达" else "设置",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (availableUpdate != null) {
                                showUpdateDialog = true
                            } else {
                                onCheckUpdate()
                            }
                        }
                    ) {
                        BadgedBox(
                            badge = {
                                if (availableUpdate != null) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "检查更新",
                                tint = if (availableUpdate != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Radar, contentDescription = "雷达") },
                    label = { Text("雷达") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (availableUpdate != null) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error)
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = "设置")
                        }
                    },
                    label = { Text("设置") }
                )
            }
        }
    ) { innerPadding ->
        if (selectedTab == 0) {
            HomeTab(
                modifier = Modifier.padding(innerPadding),
                settings = settings,
                history = history,
                notificationListenerEnabled = notificationListenerEnabled,
                postNotificationsGranted = postNotificationsGranted,
                availableUpdate = availableUpdate,
                onOpenAppInfo = onOpenAppInfo,
                onOpenNotificationAccess = onOpenNotificationAccess,
                onRequestPostNotificationPermission = onRequestPostNotificationPermission,
                onToggleMaster = { enabled ->
                    onUpdateSettings { it.copy(masterEnabled = enabled) }
                },
                onTestAlert = onTestAlert,
                onClearHistory = onClearHistory,
                onOpenUpdateDialog = { showUpdateDialog = true }
            )
        } else {
            SettingsTab(
                modifier = Modifier.padding(innerPadding),
                currentVersionName = currentVersionName,
                settings = settings,
                availableUpdate = availableUpdate,
                isCheckingUpdate = isCheckingUpdate,
                onUpdateSettings = onUpdateSettings,
                onCheckUpdate = onCheckUpdate,
                onOpenUpdateDialog = { showUpdateDialog = true }
            )
        }
    }

    if (showUpdateDialog && availableUpdate != null) {
        UpdateDownloadDialog(
            currentVersionName = currentVersionName,
            release = availableUpdate,
            proxyPrefix = settings.downloadProxyPrefix,
            onProxyPrefixChange = { prefix ->
                onUpdateSettings { it.copy(downloadProxyPrefix = prefix) }
            },
            onDownloadDirect = {
                showUpdateDialog = false
                onOpenBrowserUrl(availableUpdate.apkDownloadUrl)
            },
            onDownloadViaProxy = { prefix ->
                showUpdateDialog = false
                val proxyUrl = UpdateChecker.buildProxyDownloadUrl(
                    directUrl = availableUpdate.apkDownloadUrl,
                    proxyPrefix = prefix
                )
                onOpenBrowserUrl(proxyUrl)
            },
            onDismiss = { showUpdateDialog = false }
        )
    }
}

@Composable
private fun HomeTab(
    modifier: Modifier,
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
    availableUpdate: ReleaseInfo?,
    onOpenAppInfo: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onToggleMaster: (Boolean) -> Unit,
    onTestAlert: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenUpdateDialog: () -> Unit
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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (availableUpdate != null) {
            item {
                UpdateBannerCard(
                    release = availableUpdate,
                    onClick = onOpenUpdateDialog
                )
            }
        }

        item {
            HeroStatusCard(
                active = notificationListenerEnabled && settings.masterEnabled,
                masterEnabled = settings.masterEnabled,
                listenerEnabled = notificationListenerEnabled,
                enabledAppCount = settings.enabledPackages.size,
                onToggleMaster = onToggleMaster
            )
        }

        if (!notificationListenerEnabled || !postNotificationsGranted) {
            item {
                PermissionGuideCard(
                    notificationListenerEnabled = notificationListenerEnabled,
                    postNotificationsGranted = postNotificationsGranted,
                    onOpenAppInfo = onOpenAppInfo,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    onRequestPostNotificationPermission = onRequestPostNotificationPermission
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TonalStatCard(
                    modifier = Modifier.weight(1f),
                    title = "今日捕获",
                    value = todayCount.toString(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    valueColor = MaterialTheme.colorScheme.primary
                )
                TonalStatCard(
                    modifier = Modifier.weight(1f),
                    title = "累计提醒",
                    value = history.size.toString(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    valueColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        item {
            TestAlertTonalCard(onTestAlert = onTestAlert)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, start = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "最近红包记录",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "清空",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("清空")
                    }
                }
            }
        }

        if (history.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "暂无红包提醒记录",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "授予通知使用权后，收到微信/QQ等红包通知会立刻响铃、震动并语音播报",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(history, key = { "${it.id}_${it.timestampMillis}" }) { record ->
                HistoryRecordCard(record = record)
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun UpdateBannerCard(
    release: ReleaseInfo,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "发现新版本 ${release.tagName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "点击选择直连或代理加速下载更新",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.CloudDownload,
                contentDescription = "下载更新",
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
private fun HeroStatusCard(
    active: Boolean,
    masterEnabled: Boolean,
    listenerEnabled: Boolean,
    enabledAppCount: Int,
    onToggleMaster: (Boolean) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.32f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val containerColor = if (active) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (active) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (active) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when {
                                !listenerEnabled -> "等待授予权限"
                                masterEnabled -> "红包监听中"
                                else -> "已暂停监听"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = contentColor
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when {
                            !listenerEnabled -> "完成下方两步授权即可生效"
                            masterEnabled -> "守护 $enabledAppCount 个应用 · 本地识别不上传"
                            else -> "打开右侧开关恢复实时监听"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.78f)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = masterEnabled,
                onCheckedChange = onToggleMaster
            )
        }
    }
}

@Composable
private fun PermissionGuideCard(
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
    onOpenAppInfo: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "权限引导（Android 13+ 必看）",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "若开关提示“由受限设置控制”，先点第 1 步解锁",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!notificationListenerEnabled) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "1. 打开「应用信息」→ 右上角 ⋮ → 点击「允许受限设置」",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "2. 返回打开「通知使用权」→ 开启「红包雷达」开关",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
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
                        Text("2. 通知权限", maxLines = 1)
                    }
                }
            }

            if (!postNotificationsGranted) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRequestPostNotificationPermission,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("允许发送顶部强提醒通知")
                }
            }
        }
    }
}

@Composable
private fun TonalStatCard(
    modifier: Modifier,
    title: String,
    value: String,
    containerColor: Color,
    valueColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineLarge,
                    color = valueColor
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "次",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun TestAlertTonalCard(onTestAlert: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onTestAlert),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "测试提醒效果",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "响铃 · 三段震动 · 中文语音播报",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FilledTonalButton(
                onClick = onTestAlert,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
            ) {
                Text("试一下")
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(record: RedPacketRecord) {
    val timeText = remember(record.timestampMillis) {
        SimpleDateFormat("MM-dd HH:mm:ss", Locale.CHINA).format(Date(record.timestampMillis))
    }
    val badgeColor = morandiAppColor(record.packageName)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = record.appName.take(1).ifBlank { "红" },
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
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
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = record.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (record.matchedKeyword.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "命中：${record.matchedKeyword}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    modifier: Modifier,
    currentVersionName: String,
    settings: ReminderSettings,
    availableUpdate: ReleaseInfo?,
    isCheckingUpdate: Boolean,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenUpdateDialog: () -> Unit
) {
    var editingTriggerKeywords by remember { mutableStateOf(false) }
    var editingIgnoreKeywords by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SettingsGroup(title = "版本与更新") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isCheckingUpdate) {
                            if (availableUpdate != null) {
                                onOpenUpdateDialog()
                            } else {
                                onCheckUpdate()
                            }
                        }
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
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "检查更新",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (availableUpdate != null) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.error)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "新版本 ${availableUpdate.tagName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Text(
                                text = "当前版本 v$currentVersionName · 支持直连 / 代理下载",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            onClick = onOpenUpdateDialog,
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            item {
                SettingsGroup(title = "外观风格") {
                    IconToggleRow(
                        icon = Icons.Rounded.Palette,
                        iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        title = "动态取色（Material You）",
                        subtitle = "开启后跟随手机壁纸变色，关闭为莫兰迪陶土红",
                        checked = settings.dynamicColorEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(dynamicColorEnabled = enabled) }
                        }
                    )
                }
            }
        }

        item {
            SettingsGroup(title = "监听应用") {
                MonitoredApp.entries.forEachIndexed { index, app ->
                    val checked = app.packageName in settings.enabledPackages
                    val brandColor = morandiAppColor(app.packageName)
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
                                    .clip(RoundedCornerShape(12.dp))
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
                                Text(text = app.displayName, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        TonalDivider()
                    }
                }
            }
        }

        item {
            SettingsGroup(title = "提醒方式") {
                IconToggleRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    iconContainer = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    title = "高优先级提示音",
                    subtitle = "检测到红包立刻播放响铃",
                    checked = settings.soundEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(soundEnabled = enabled) } }
                )
                TonalDivider()
                IconToggleRow(
                    icon = Icons.Rounded.Vibration,
                    iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    title = "三段节奏强震动",
                    subtitle = "静音放口袋也能明显感知",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(vibrationEnabled = enabled) } }
                )
                TonalDivider()
                IconToggleRow(
                    icon = Icons.Rounded.RecordVoiceOver,
                    iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    title = "中文语音播报（TTS）",
                    subtitle = "播报“来红包了，来自某某”",
                    checked = settings.ttsEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(ttsEnabled = enabled) } }
                )
                TonalDivider()
                IconToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    iconContainer = MaterialTheme.colorScheme.surfaceContainerHighest,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    title = "顶部悬浮提醒通知",
                    subtitle = "点击通知直达原聊天窗口",
                    checked = settings.bannerEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(bannerEnabled = enabled) } }
                )
            }
        }

        item {
            SettingsGroup(title = "关键词规则") {
                KeywordChipsBlock(
                    title = "触发关键词",
                    keywords = settings.triggerKeywords,
                    onEdit = { editingTriggerKeywords = true },
                    onRemove = { target ->
                        onUpdateSettings { it.copy(triggerKeywords = it.triggerKeywords - target) }
                    }
                )
                TonalDivider()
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

        item {
            SettingsGroup(title = "免打扰时段") {
                IconToggleRow(
                    icon = Icons.Rounded.Bedtime,
                    iconContainer = MaterialTheme.colorScheme.surfaceContainerHighest,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    title = "开启免打扰",
                    subtitle = "设定时段内暂停响铃、震动与播报",
                    checked = settings.quietHoursEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(quietHoursEnabled = enabled) }
                    }
                )
                if (settings.quietHoursEnabled) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HourStepperCard(
                            modifier = Modifier.weight(1f),
                            label = "开始时间",
                            hour = settings.quietStartHour,
                            onChange = { hour ->
                                onUpdateSettings { it.copy(quietStartHour = hour) }
                            }
                        )
                        HourStepperCard(
                            modifier = Modifier.weight(1f),
                            label = "结束时间",
                            hour = settings.quietEndHour,
                            onChange = { hour ->
                                onUpdateSettings { it.copy(quietEndHour = hour) }
                            }
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpdateDownloadDialog(
    currentVersionName: String,
    release: ReleaseInfo,
    proxyPrefix: String,
    onProxyPrefixChange: (String) -> Unit,
    onDownloadDirect: () -> Unit,
    onDownloadViaProxy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var customProxy by remember(proxyPrefix) { mutableStateOf(proxyPrefix) }
    val sizeText = remember(release.apkSizeBytes) {
        UpdateChecker.formatFileSize(release.apkSizeBytes)
    }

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
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = buildString {
                        append("当前 v$currentVersionName → 最新 ${release.tagName}")
                        if (sizeText.isNotBlank()) append("（$sizeText）")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (release.releaseNotes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = release.releaseNotes.take(400),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Text(
                    text = "选择代理加速节点（可自定义）：",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReminderSettings.PRESET_DOWNLOAD_PROXIES.forEach { preset ->
                        val label = preset.removePrefix("https://").removeSuffix("/")
                        FilterChip(
                            selected = customProxy.trim().trimEnd('/') == preset.trimEnd('/'),
                            onClick = {
                                customProxy = preset
                                onProxyPrefixChange(preset)
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                OutlinedTextField(
                    value = customProxy,
                    onValueChange = {
                        customProxy = it
                        onProxyPrefixChange(it)
                    },
                    label = { Text("代理前缀 URL") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onDownloadViaProxy(customProxy) },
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
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun TonalDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun IconToggleRow(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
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
                    .background(iconContainer),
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
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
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

@Composable
private fun HourStepperCard(
    modifier: Modifier,
    label: String,
    hour: Int,
    onChange: (Int) -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onChange((hour + 23) % 24) }) {
                    Text("-", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = String.format(Locale.US, "%02d:00", hour),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { onChange((hour + 1) % 24) }) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun KeywordEditDialog(
    title: String,
    hint: String,
    initialKeywords: List<String>,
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

private fun morandiAppColor(packageName: String): Color = when (packageName) {
    MonitoredApp.WECHAT.packageName -> MorandiPalette.SageGreen
    MonitoredApp.QQ.packageName -> MorandiPalette.MistBlue
    MonitoredApp.WECOM.packageName -> MorandiPalette.MistBlue
    MonitoredApp.DINGTALK.packageName -> MorandiPalette.DustyPlum
    MonitoredApp.ALIPAY.packageName -> MorandiPalette.WarmSand
    else -> MorandiPalette.Terracotta
}
