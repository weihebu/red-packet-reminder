package com.redpacket.reminder.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.redpacket.reminder.data.MonitoredApp
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.data.ReminderSettings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onTestAlert: () -> Unit,
    onClearHistory: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (selectedTab == 0) "红包雷达" else "提醒设置",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "首页") },
                    label = { Text("首页") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "设置") },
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
                modifier = Modifier.padding(innerPadding),
                settings = settings,
                onUpdateSettings = onUpdateSettings
            )
        }
    }
}

@Composable
private fun HomeTab(
    modifier: Modifier,
    settings: ReminderSettings,
    history: List<RedPacketRecord>,
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!notificationListenerEnabled || !postNotificationsGranted) {
            item {
                PermissionCard(
                    notificationListenerEnabled = notificationListenerEnabled,
                    postNotificationsGranted = postNotificationsGranted,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    onRequestPostNotificationPermission = onRequestPostNotificationPermission
                )
            }
        }

        item {
            StatusCard(
                active = notificationListenerEnabled && settings.masterEnabled,
                masterEnabled = settings.masterEnabled,
                listenerEnabled = notificationListenerEnabled,
                onToggleMaster = onToggleMaster,
                onTestAlert = onTestAlert
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "今日提醒",
                    value = todayCount.toString()
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "累计提醒",
                    value = history.size.toString()
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "最近红包记录",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "清空记录",
                            modifier = Modifier.size(18.dp)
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
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "暂无红包提醒记录",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "开启通知使用权后，收到微信/QQ红包通知时会自动响铃、震动并语音播报。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(history, key = { "${it.id}_${it.timestampMillis}" }) { record ->
                HistoryItemCard(record = record)
            }
        }
    }
}

@Composable
private fun PermissionCard(
    notificationListenerEnabled: Boolean,
    postNotificationsGranted: Boolean,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "需要开启权限才能监听红包通知",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "本应用仅在本地读取通知关键词并触发响铃/震动提醒，不会模拟点击，也不上传任何消息内容。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!notificationListenerEnabled) {
                    Button(onClick = onOpenNotificationAccess) {
                        Text("去开启通知使用权")
                    }
                }
                if (!postNotificationsGranted) {
                    OutlinedButton(onClick = onRequestPostNotificationPermission) {
                        Text("允许发送通知")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCard(
    active: Boolean,
    masterEnabled: Boolean,
    listenerEnabled: Boolean,
    onToggleMaster: (Boolean) -> Unit,
    onTestAlert: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = when {
                                !listenerEnabled -> "未授权通知监听"
                                masterEnabled -> "红包监听运行中"
                                else -> "已暂停监听"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (active) "检测到红包通知将立即强提醒" else "打开开关并授权后生效",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = masterEnabled,
                    onCheckedChange = onToggleMaster
                )
            }
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                onClick = onTestAlert,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("测试提醒效果（铃声 / 震动 / 语音）")
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HistoryItemCard(record: RedPacketRecord) {
    val timeText = remember(record.timestampMillis) {
        SimpleDateFormat("MM-dd HH:mm:ss", Locale.CHINA).format(Date(record.timestampMillis))
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${record.appName} · ${record.title}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = record.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (record.matchedKeyword.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "命中关键词：${record.matchedKeyword}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(
    modifier: Modifier,
    settings: ReminderSettings,
    onUpdateSettings: ((ReminderSettings) -> ReminderSettings) -> Unit
) {
    var editingTriggerKeywords by remember { mutableStateOf(false) }
    var editingIgnoreKeywords by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionCard(title = "监听应用") {
                MonitoredApp.entries.forEachIndexed { index, app ->
                    val checked = app.packageName in settings.enabledPackages
                    ToggleRow(
                        title = app.displayName,
                        subtitle = app.packageName,
                        checked = checked,
                        onCheckedChange = { isChecked ->
                            onUpdateSettings { current ->
                                val next = current.enabledPackages.toMutableSet()
                                if (isChecked) next.add(app.packageName) else next.remove(app.packageName)
                                current.copy(enabledPackages = next)
                            }
                        }
                    )
                    if (index < MonitoredApp.entries.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }

        item {
            SectionCard(title = "提醒方式") {
                ToggleRow(
                    title = "提示音",
                    subtitle = "检测到红包时播放高优先级提示音",
                    checked = settings.soundEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(soundEnabled = enabled) } }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                ToggleRow(
                    title = "强震动",
                    subtitle = "三段节奏震动，避免错过消息",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(vibrationEnabled = enabled) } }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                ToggleRow(
                    title = "语音播报（TTS）",
                    subtitle = "播报“来红包了，来自某某”",
                    checked = settings.ttsEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(ttsEnabled = enabled) } }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                ToggleRow(
                    title = "顶部弹窗通知",
                    subtitle = "发送高优先级通知，点击直达原聊天",
                    checked = settings.bannerEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(bannerEnabled = enabled) } }
                )
            }
        }

        item {
            SectionCard(title = "关键词规则") {
                KeywordPreviewRow(
                    title = "触发关键词",
                    keywords = settings.triggerKeywords,
                    onEdit = { editingTriggerKeywords = true }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                KeywordPreviewRow(
                    title = "忽略关键词（黑名单）",
                    keywords = settings.ignoreKeywords,
                    onEdit = { editingIgnoreKeywords = true }
                )
            }
        }

        item {
            SectionCard(title = "免打扰时段") {
                ToggleRow(
                    title = "开启免打扰",
                    subtitle = "在设定时间段内暂停红包提醒",
                    checked = settings.quietHoursEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(quietHoursEnabled = enabled) }
                    }
                )
                if (settings.quietHoursEnabled) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HourStepper(
                            label = "开始时间",
                            hour = settings.quietStartHour,
                            onChange = { hour ->
                                onUpdateSettings { it.copy(quietStartHour = hour) }
                            }
                        )
                        HourStepper(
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
            hint = "每行一个关键词或群名，命中则不提醒",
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
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun KeywordPreviewRow(
    title: String,
    keywords: List<String>,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = if (keywords.isEmpty()) "未设置" else keywords.joinToString("、"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        TextButton(onClick = onEdit) {
            Text("编辑")
        }
    }
}

@Composable
private fun HourStepper(
    label: String,
    hour: Int,
    onChange: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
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
        title = { Text(title) },
        text = {
            Column {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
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
