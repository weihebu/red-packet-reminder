package com.redpacket.reminder.alert

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class FloatingCapsuleManager(context: Context) {

    private val appContext = context.applicationContext
    private val windowManager = appContext.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var currentView: View? = null
    private var dismissRunnable: Runnable? = null

    fun show(
        appName: String,
        title: String,
        content: String,
        contentIntent: PendingIntent?,
        durationMillis: Long = 6_000L
    ) {
        if (!Settings.canDrawOverlays(appContext) || windowManager == null) return

        handler.post {
            dismissInternal()

            val capsuleView = buildCapsuleView(
                appName = appName,
                title = title,
                content = content,
                onTapJump = {
                    dismissInternal()
                    if (contentIntent != null) {
                        sendPendingIntentSafely(contentIntent)
                    }
                },
                onClose = { dismissInternal() }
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
                y = dp(42)
            }

            runCatching {
                windowManager.addView(capsuleView, params)
                currentView = capsuleView
                val runnable = Runnable { dismissInternal() }
                dismissRunnable = runnable
                handler.postDelayed(runnable, durationMillis)
            }
        }
    }

    fun dismiss() {
        handler.post { dismissInternal() }
    }

    private fun dismissInternal() {
        dismissRunnable?.let { handler.removeCallbacks(it) }
        dismissRunnable = null
        currentView?.let { view ->
            runCatching { windowManager?.removeViewImmediate(view) }
        }
        currentView = null
    }

    private fun buildCapsuleView(
        appName: String,
        title: String,
        content: String,
        onTapJump: () -> Unit,
        onClose: () -> Unit
    ): View {
        val outer = LinearLayout(appContext).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), 0, dp(16), 0)
        }

        val card = LinearLayout(appContext).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(12), dp(12))
            elevation = dp(10).toFloat()
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24).toFloat()
                setColor(Color.parseColor("#E8141B2B"))
                setStroke(dp(1), Color.parseColor("#3DFFFFFF"))
            }
            setOnClickListener { onTapJump() }
        }

        val textColumn = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val headerText = TextView(appContext).apply {
            text = if (title.isNotBlank()) "🧧 $appName · $title" else "🧧 $appName 来红包了"
            setTextColor(Color.parseColor("#F3F6FC"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }

        val bodyText = TextView(appContext).apply {
            text = content.ifBlank { "点击直达该聊天窗口" }
            setTextColor(Color.parseColor("#A7B4CA"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }

        textColumn.addView(headerText)
        textColumn.addView(bodyText)

        val jumpBadge = TextView(appContext).apply {
            text = "前往"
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

        val closeBtn = TextView(appContext).apply {
            text = "✕"
            setTextColor(Color.parseColor("#9AA7BD"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(dp(10), dp(4), dp(4), dp(4))
            setOnClickListener { onClose() }
        }

        card.addView(textColumn)
        card.addView(jumpBadge)
        card.addView(closeBtn)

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
        fun sendPendingIntentSafely(pendingIntent: PendingIntent): Boolean {
            return runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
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
