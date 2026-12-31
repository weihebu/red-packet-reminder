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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.redpacket.reminder.data.MonitoredApp
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.data.ReminderSettings
import com.redpacket.reminder.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MainScreen(
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
    onOpenAppInfo: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onTestAlert: () -> Unit,
    onClearHistory: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            TopHeader(
                selectedTab = selectedTab,
                active = notificationListenerEnabled && settings.masterEnabled
            )

            if (selectedTab == 0) {
                HomeTab(
                    settings = settings,
                    history = history,
                    notificationListenerEnabled = notificationListenerEnabled,
                    postNotificationsGranted = postNotificationsGranted,
                    onOpenAppInfo = onOpenAppInfo,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    onRequestPostNotificationPermission = onRequestPostNotificationPermission,
                    onToggleMaster = { enabled ->
                        onUpdateSettings { it.copy(masterEnabled = enabled) }
                    },
                    onTestAlert = onTestAlert,
                    onClearHistory = onClearHistory
                )
            } else {
                SettingsTab(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings
                )
            }
        }

        FloatingPillNavBar(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun TopHeader(
    selectedTab: Int,
    active: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = if (selectedTab == 0) "红包雷达" else "偏好设置",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (selectedTab == 0) "本地通知守护 · 零延迟提醒" else "应用过滤 · 提醒方式 · 免打扰",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = CircleShape,
            color = if (active) {
                AppColors.EmeraldActive.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) AppColors.EmeraldActive
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (active) "守护中" else "未激活",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) AppColors.EmeraldActive else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FloatingPillNavBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillNavItem(
                selected = selectedTab == 0,
                icon = Icons.Rounded.Radar,
                label = "雷达",
                onClick = { onSelectTab(0) }
            )
            PillNavItem(
                selected = selectedTab == 1,
                icon = Icons.Rounded.Tune,
                label = "设置",
                onClick = { onSelectTab(1) }
            )
        }
    }
}

@Composable
private fun PillNavItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "nav_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "nav_fg"
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}

@Composable
private fun HomeTab(
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
    onOpenAppInfo: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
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
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroRadarCard(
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
                BentoStatCard(
                    modifier = Modifier.weight(1f),
                    title = "今日捕获",
                    value = todayCount.toString(),
                    unit = "次",
                    accentColor = AppColors.CrimsonStart
                )
                BentoStatCard(
                    modifier = Modifier.weight(1f),
                    title = "累计提醒",
                    value = history.size.toString(),
                    unit = "次",
                    accentColor = AppColors.GoldAccent
                )
            }
        }

        item {
            TestAlertCard(onTestAlert = onTestAlert)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 4.dp, end = 4.dp),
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
                            contentDescription = "清空记录",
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
                BentoCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "还没有捕获到红包消息",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "授权通知使用权后，收到微信/QQ等红包通知会立刻响铃、震动并语音播报",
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
    }
}

@Composable
private fun HeroRadarCard(
    active: Boolean,
    masterEnabled: Boolean,
    listenerEnabled: Boolean,
    enabledAppCount: Int,
    onToggleMaster: (Boolean) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val gradientColors = if (active) {
        listOf(AppColors.CrimsonStart, AppColors.CrimsonMid, AppColors.CoralEnd)
    } else {
        listOf(Color(0xFF272B36), Color(0xFF343A4A))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(gradientColors))
            .padding(20.dp)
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
                    modifier = Modifier.size(60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (active) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = pulseAlpha))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = when {
                            !listenerEnabled -> "等待授予通知权限"
                            masterEnabled -> "红包雷达已开启"
                            else -> "红包雷达已暂停"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when {
                            !listenerEnabled -> "请按下方引导开启通知使用权"
                            masterEnabled -> "正在监听 $enabledAppCount 个应用的红包通知"
                            else -> "点击右侧按钮恢复实时监听"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Surface(
                shape = CircleShape,
                color = if (masterEnabled) Color.White else Color.White.copy(alpha = 0.16f),
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onToggleMaster(!masterEnabled) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = if (masterEnabled) "暂停监听" else "开启监听",
                        tint = if (masterEnabled) AppColors.CrimsonStart else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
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
    BentoCard(
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "权限快速引导（Android 13+ 必看）",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "侧载安装的应用若提示“由受限设置控制”，先点第 1 步解锁",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!notificationListenerEnabled) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "1. 打开「应用信息」→ 点右上角 ⋮ → 选择「允许受限设置」",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "2. 返回打开「通知使用权」→ 开启「红包雷达」开关",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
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

@Composable
private fun BentoStatCard(
    modifier: Modifier,
    title: String,
    value: String,
    unit: String,
    accentColor: Color
) {
    BentoCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = accentColor
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = unit,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
    }
}

@Composable
private fun TestAlertCard(onTestAlert: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onTestAlert),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "测试提醒效果",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "立即触发提示音 · 三段震动 · 语音播报",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "试一下",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(record: RedPacketRecord) {
    val timeText = remember(record.timestampMillis) {
        SimpleDateFormat("MM-dd HH:mm:ss", Locale.CHINA).format(Date(record.timestampMillis))
    }
    val badgeColor = appAccentColor(record.packageName)

    BentoCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = record.appName.take(1).ifBlank { "红" },
                    color = badgeColor,
                    fontWeight = FontWeight.Bold,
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
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (record.matchedKeyword.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = "命中：${record.matchedKeyword}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsTab(
    settings: ReminderSettings,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit
) {
    var editingTriggerKeywords by remember { mutableStateOf(false) }
    var editingIgnoreKeywords by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SettingsSectionCard(title = "监听应用") {
                MonitoredApp.entries.forEachIndexed { index, app ->
                    val checked = app.packageName in settings.enabledPackages
                    val brandColor = appAccentColor(app.packageName)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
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
                                    .background(brandColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.displayName.take(1),
                                    color = brandColor,
                                    fontWeight = FontWeight.Bold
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
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        item {
            SettingsSectionCard(title = "提醒方式") {
                IconToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    iconTint = AppColors.CrimsonStart,
                    title = "高优先级提示音",
                    subtitle = "检测到红包立刻播放响铃",
                    checked = settings.soundEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(soundEnabled = enabled) } }
                )
                SectionDivider()
                IconToggleRow(
                    icon = Icons.Rounded.Vibration,
                    iconTint = AppColors.GoldAccent,
                    title = "三段节奏强震动",
                    subtitle = "静音口袋里也能明显感知",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(vibrationEnabled = enabled) } }
                )
                SectionDivider()
                IconToggleRow(
                    icon = Icons.Rounded.RecordVoiceOver,
                    iconTint = AppColors.WeComBlue,
                    title = "中文语音播报（TTS）",
                    subtitle = "播报“来红包了，来自某某”",
                    checked = settings.ttsEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(ttsEnabled = enabled) } }
                )
                SectionDivider()
                IconToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = AppColors.EmeraldActive,
                    title = "顶部悬浮提醒通知",
                    subtitle = "点击通知直达原聊天窗口",
                    checked = settings.bannerEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(bannerEnabled = enabled) } }
                )
            }
        }

        item {
            SettingsSectionCard(title = "关键词规则") {
                KeywordChipsBlock(
                    title = "触发关键词",
                    keywords = settings.triggerKeywords,
                    chipColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    chipTextColor = MaterialTheme.colorScheme.primary,
                    onEdit = { editingTriggerKeywords = true },
                    onRemove = { target ->
                        onUpdateSettings { it.copy(triggerKeywords = it.triggerKeywords - target) }
                    }
                )
                SectionDivider()
                KeywordChipsBlock(
                    title = "忽略关键词（黑名单 / 屏蔽群名）",
                    keywords = settings.ignoreKeywords,
                    chipColor = MaterialTheme.colorScheme.surfaceVariant,
                    chipTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onEdit = { editingIgnoreKeywords = true },
                    onRemove = { target ->
                        onUpdateSettings { it.copy(ignoreKeywords = it.ignoreKeywords - target) }
                    }
                )
            }
        }

        item {
            SettingsSectionCard(title = "免打扰时段") {
                IconToggleRow(
                    icon = Icons.Rounded.Bedtime,
                    iconTint = Color(0xFF6366F1),
                    title = "开启免打扰",
                    subtitle = "设定时间段内暂停响铃、震动与播报",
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

@Composable
private fun BentoCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp)
        )
        BentoCard {
            content()
        }
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        modifier = Modifier.padding(vertical = 8.dp)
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
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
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
    chipColor: Color,
    chipTextColor: Color,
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
    if (keywords.isEmpty()) {
        Text(
            text = "暂未添加关键词，点击右上角编辑添加",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            keywords.forEach { keyword ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = chipColor
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = keyword,
                            style = MaterialTheme.typography.labelMedium,
                            color = chipTextColor
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "删除 $keyword",
                            tint = chipTextColor.copy(alpha = 0.75f),
                            modifier = Modifier
                                .size(15.dp)
                                .clickable { onRemove(keyword) }
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.clickable(onClick = onEdit)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "添加",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "添加",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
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
                    fontWeight = FontWeight.Bold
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
        shape = RoundedCornerShape(24.dp),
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
            Button(
                onClick = {
                    val parsed = text.lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                    onSave(parsed)
                },
                shape = RoundedCornerShape(12.dp)
            ) {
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

private fun appAccentColor(packageName: String): Color = when (packageName) {
    MonitoredApp.WECHAT.packageName -> AppColors.WeChatGreen
    MonitoredApp.QQ.packageName -> AppColors.QqBlue
    MonitoredApp.WECOM.packageName -> AppColors.WeComBlue
    MonitoredApp.DINGTALK.packageName -> AppColors.DingTalkBlue
    MonitoredApp.ALIPAY.packageName -> AppColors.AlipayBlue
    else -> AppColors.CrimsonStart
}
