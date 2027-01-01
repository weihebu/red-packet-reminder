package com.redpacket.reminder.alert

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class FloatingCapsuleManager(context: Context) {

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var activeWindowManager: WindowManager? = null
    private var currentView: View? = null
    private var dismissRunnable: Runnable? = null

    private fun resolveOverlayContext(): Context {
        return runCatching {
            val dm = appContext.getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            if (display != null) {
                appContext.createDisplayContext(display)
                    .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
            } else {
                appContext
            }
        }.getOrDefault(appContext)
    }

    fun show(
        appName: String,
        title: String,
        content: String,
        contentIntent: PendingIntent?,
        onStopFeedback: () -> Unit = {},
        durationMillis: Long = 7_000L
    ): Boolean {
        if (!Settings.canDrawOverlays(appContext)) return false

        handler.post {
            dismissInternal()

            val overlayCtx = resolveOverlayContext()
            val wm = overlayCtx.getSystemService(WindowManager::class.java) ?: return@post

            val capsuleView = buildCapsuleView(
                ctx = overlayCtx,
                appName = appName,
                title = title,
                content = content,
                onTapJump = {
                    onStopFeedback()
                    dismissInternal()
                    if (contentIntent != null) {
                        sendPendingIntentSafely(contentIntent)
                    }
                },
                onSwipeDismiss = {
                    onStopFeedback()
                    dismissInternal()
                }
            )

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = dp(44)
            }

            runCatching {
                wm.addView(capsuleView, params)
                activeWindowManager = wm
                currentView = capsuleView
                val runnable = Runnable { dismissInternal() }
                dismissRunnable = runnable
                handler.postDelayed(runnable, durationMillis)
            }
        }
        return true
    }

    fun dismiss() {
        handler.post { dismissInternal() }
    }

    private fun dismissInternal() {
        dismissRunnable?.let { handler.removeCallbacks(it) }
        dismissRunnable = null
        currentView?.let { view ->
            runCatching { activeWindowManager?.removeViewImmediate(view) }
        }
        currentView = null
        activeWindowManager = null
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildCapsuleView(
        ctx: Context,
        appName: String,
        title: String,
        content: String,
        onTapJump: () -> Unit,
        onSwipeDismiss: () -> Unit
    ): View {
        val outer = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), 0, dp(16), 0)
        }

        val card = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(14), dp(12))
            elevation = dp(12).toFloat()
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24).toFloat()
                setColor(Color.parseColor("#EB141B2B"))
                setStroke(dp(1), Color.parseColor("#44FFFFFF"))
            }
        }

        val textColumn = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val headerText = TextView(ctx).apply {
            text = if (title.isNotBlank()) "🧧 $appName · $title" else "🧧 $appName 来红包了"
            setTextColor(Color.parseColor("#F3F6FC"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }

        val bodyText = TextView(ctx).apply {
            text = content.ifBlank { "点击直达聊天 · 滑动取消" }
            setTextColor(Color.parseColor("#A7B4CA"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }

        textColumn.addView(headerText)
        textColumn.addView(bodyText)

        val jumpBadge = TextView(ctx).apply {
            text = "前往 →"
            setTextColor(Color.parseColor("#0A1926"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setColor(Color.parseColor("#7DD3FC"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(10)
            }
        }

        card.addView(textColumn)
        card.addView(jumpBadge)

        // Support tap-to-jump AND swipe left/right/up to dismiss smoothly
        var downX = 0f
        var downY = 0f
        var isSwiping = false
        val touchSlop = dp(10).toFloat()
        val dismissThreshold = dp(56).toFloat()

        card.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    isSwiping = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    if (!isSwiping && (abs(dx) > touchSlop || dy < -touchSlop)) {
                        isSwiping = true
                    }
                    if (isSwiping) {
                        if (abs(dx) >= abs(dy)) {
                            v.translationX = dx
                            v.alpha = (1f - abs(dx) / (dismissThreshold * 2.4f)).coerceIn(0.2f, 1f)
                        } else if (dy < 0) {
                            v.translationY = dy
                            v.alpha = (1f - abs(dy) / (dismissThreshold * 2.0f)).coerceIn(0.2f, 1f)
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    if (isSwiping && (abs(dx) > dismissThreshold || dy < -dismissThreshold * 0.7f)) {
                        onSwipeDismiss()
                    } else if (!isSwiping && event.actionMasked == MotionEvent.ACTION_UP) {
                        onTapJump()
                    } else {
                        v.animate().translationX(0f).translationY(0f).alpha(1f).setDuration(150).start()
                    }
                    true
                }
                else -> false
            }
        }

        outer.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
        return outer
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            appContext.resources.displayMetrics
        ).toInt()

    companion object {
        @Suppress("DEPRECATION")
        fun sendPendingIntentSafely(pendingIntent: PendingIntent): Boolean {
            return runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                    val options = ActivityOptions.makeBasic()
                        .setPendingIntentBackgroundActivityStartMode(
                            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS
                        )
                    pendingIntent.send(
                        null,
                        0,
                        null,
                        null,
                        null,
                        null,
                        options.toBundle()
                    )
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val options = ActivityOptions.makeBasic()
                        .setPendingIntentBackgroundActivityStartMode(
                            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                        )
                    pendingIntent.send(
                        null,
                        0,
                        null,
                        null,
                        null,
                        null,
                        options.toBundle()
                    )
                } else {
                    pendingIntent.send()
                }
                true
            }.getOrDefault(false)
        }
    }
}
