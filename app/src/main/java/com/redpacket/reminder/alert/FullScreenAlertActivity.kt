package com.redpacket.reminder.alert

import android.app.KeyguardManager
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redpacket.reminder.R
import com.redpacket.reminder.RedPacketApp
import com.redpacket.reminder.data.AppThemeMode
import com.redpacket.reminder.ui.theme.LocalGlassPalette
import com.redpacket.reminder.ui.theme.RedPacketReminderTheme

class FullScreenAlertActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        val app = application as RedPacketApp
        val alert = PendingAlertStore.latest ?: PendingRedPacketAlert(
            appName = intent.getStringExtra(EXTRA_APP_NAME).orEmpty().ifBlank { "微信" },
            title = intent.getStringExtra(EXTRA_TITLE).orEmpty(),
            content = intent.getStringExtra(EXTRA_CONTENT).orEmpty().ifBlank { "[微信红包] 点击进入聊天" },
            contentIntent = null
        )

        setContent {
            val settings by app.repository.settings.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val useDark = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            LaunchedEffect(useDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            RedPacketReminderTheme(darkTheme = useDark) {
                FullScreenAlertScreen(
                    alert = alert,
                    onJumpToChat = {
                        app.alertManager.stopAllFeedback()
                        val pending = alert.contentIntent
                        val keyguardManager = getSystemService(KeyguardManager::class.java)
                        if (keyguardManager?.isKeyguardLocked == true) {
                            keyguardManager.requestDismissKeyguard(
                                this,
                                object : KeyguardManager.KeyguardDismissCallback() {
                                    override fun onDismissSucceeded() {
                                        if (pending != null) {
                                            FloatingCapsuleManager.sendPendingIntentSafely(pending)
                                        }
                                        finish()
                                    }

                                    override fun onDismissCancelled() {
                                        finish()
                                    }
                                }
                            )
                        } else {
                            if (pending != null) {
                                FloatingCapsuleManager.sendPendingIntentSafely(pending)
                            }
                            finish()
                        }
                    },
                    onDismiss = {
                        app.alertManager.stopAllFeedback()
                        finish()
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_APP_NAME = "extra_app_name"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_CONTENT = "extra_content"
    }
}

@Composable
fun FullScreenAlertScreen(
    alert: PendingRedPacketAlert,
    onJumpToChat: () -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "fullscreen_radar")
    val outerScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outer_ring"
    )
    val midScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mid_ring"
    )

    val sourceText = if (alert.title.isNotBlank()) {
        "${alert.appName} · ${alert.title}"
    } else {
        alert.appName
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(glass.bgTop, glass.bgMid, glass.bgBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))

            // Unified 3 concentric glass radar rings + exact Liquid Glass envelope emblem
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringTint = if (glass.isDark) ComposeColor.White else glass.accent
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .scale(outerScale)
                        .clip(CircleShape)
                        .background(ringTint.copy(alpha = if (glass.isDark) 0.05f else 0.07f))
                        .border(1.dp, ringTint.copy(alpha = if (glass.isDark) 0.14f else 0.22f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(182.dp)
                        .scale(midScale)
                        .clip(CircleShape)
                        .background(ringTint.copy(alpha = if (glass.isDark) 0.08f else 0.11f))
                        .border(1.dp, ringTint.copy(alpha = if (glass.isDark) 0.20f else 0.30f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, glass.heroBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_glass_full),
                        contentDescription = "红包雷达",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            // Middle content: pill badge + headline + frosted message card
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(glass.miniPillFill)
                        .border(1.dp, glass.cardBorderTop, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = sourceText,
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "收到新红包",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = glass.textPrimary
                )

                Spacer(Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(glass.cardFill)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(glass.cardBorderTop, glass.cardBorderBottom)
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = alert.content.ifBlank { "[微信红包] 点击进入聊天查看" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = glass.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom CTA: luminous glass pill "立即进入聊天 →" + "稍后关闭"
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ComposeColor(0xFF4A8DF8),
                                    ComposeColor(0xFF6BC5F8)
                                )
                            )
                        )
                        .border(1.dp, ComposeColor.White.copy(alpha = 0.55f), CircleShape)
                        .clickable(onClick = onJumpToChat),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "立即进入聊天",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ComposeColor.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "→",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ComposeColor.White
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "稍后关闭",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
            }
        }
    }
}
