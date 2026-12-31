package com.redpacket.reminder.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redpacket.reminder.R
import com.redpacket.reminder.ui.theme.LocalGlassPalette
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import java.util.Locale
import kotlin.math.abs

private const val HOURS_COUNT = 24
private const val LOOP_CYCLES = 200
private const val TOTAL_ITEMS = HOURS_COUNT * LOOP_CYCLES
private const val MIDDLE_BASE = (LOOP_CYCLES / 2) * HOURS_COUNT

private class WheelTickPlayer(context: Context) {
    private val soundPool: SoundPool
    private var tickSoundId: Int = 0
    @Volatile
    private var loaded: Boolean = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0 && sampleId == tickSoundId) {
                loaded = true
            }
        }
        tickSoundId = soundPool.load(context.applicationContext, R.raw.sound_wheel_tick, 1)
    }

    fun playTick() {
        if (!loaded || tickSoundId == 0) return
        runCatching {
            soundPool.play(tickSoundId, 0.55f, 0.55f, 1, 0, 1.0f)
        }
    }

    fun release() {
        runCatching { soundPool.release() }
    }
}

@Composable
fun IosHourWheelPicker(
    modifier: Modifier = Modifier,
    label: String,
    hour: Int,
    onHourChange: (Int) -> Unit
) {
    val glass = LocalGlassPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val latestOnHourChange by rememberUpdatedState(onHourChange)

    val tickPlayer = remember { WheelTickPlayer(context) }
    DisposableEffect(tickPlayer) {
        onDispose { tickPlayer.release() }
    }

    val itemHeight = 40.dp
    val initialIndex = remember { MIDDLE_BASE + hour.coerceIn(0, 23) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centeredIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { item ->
                abs((item.offset + item.size / 2) - viewportCenter)
            }?.index ?: listState.firstVisibleItemIndex
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { centeredIndex }
            .distinctUntilChanged()
            .drop(1)
            .collect { index ->
                tickPlayer.playTick()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                latestOnHourChange(((index % HOURS_COUNT) + HOURS_COUNT) % HOURS_COUNT)
            }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(glass.miniPillFill)
            .border(0.75.dp, glass.miniPillBorder, RoundedCornerShape(18.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary
        )
        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * 3),
            contentAlignment = Alignment.Center
        ) {
            // Centered frosted selection bar (iOS UIPickerView style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (glass.isDark) Color.White.copy(alpha = 0.08f)
                        else glass.accent.copy(alpha = 0.10f)
                    )
                    .border(
                        width = 0.5.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                glass.dividerColor.copy(alpha = if (glass.isDark) 0.25f else 0.45f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
            )

            LazyColumn(
                state = listState,
                flingBehavior = snapBehavior,
                contentPadding = PaddingValues(vertical = itemHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                items(count = TOTAL_ITEMS) { index ->
                    val displayHour = ((index % HOURS_COUNT) + HOURS_COUNT) % HOURS_COUNT
                    val distance = abs(index - centeredIndex)
                    val isSelected = distance == 0
                    val itemAlpha = when (distance) {
                        0 -> 1.0f
                        1 -> 0.42f
                        else -> 0.18f
                    }
                    val itemScale = if (isSelected) 1.0f else 0.86f
                    val rotation = when {
                        index < centeredIndex -> 24f
                        index > centeredIndex -> -24f
                        else -> 0f
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .graphicsLayer {
                                alpha = itemAlpha
                                scaleX = itemScale
                                scaleY = itemScale
                                rotationX = rotation
                                cameraDistance = 12f * density
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format(Locale.US, "%02d:00", displayHour),
                            fontSize = if (isSelected) 18.sp else 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) glass.textPrimary else glass.textSecondary
                        )
                    }
                }
            }
        }
    }
}
