package com.redpacket.reminder.alert

import android.app.PendingIntent
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Outline
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.redpacket.reminder.R
import com.redpacket.reminder.data.AppThemeMode

/**
 * Full-screen Liquid Glass overlay for unlocked screen on Android 13-16.
 * Mirrors FullScreenAlertActivity's exact layout and dark/light glassmorphism palette
 * while remaining 100% immune to Android 14-16 background activity launch restrictions.
 */
class FullScreenOverlayManager(context: Context) {

    private val appContext = context.applicationContext
    private val windowManager = appContext.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var currentView: View? = null
    private var dismissRunnable: Runnable? = null

    fun show(
        appName: String,
        title: String,
        content: String,
        themeMode: AppThemeMode,
        contentIntent: PendingIntent?,
        onStopFeedback: () -> Unit,
        autoDismissMillis: Long = 25_000L
    ): Boolean {
        if (!Settings.canDrawOverlays(appContext) || windowManager == null) return false

        val systemDark = (appContext.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val isDark = when (themeMode) {
            AppThemeMode.SYSTEM -> systemDark
            AppThemeMode.LIGHT -> false
            AppThemeMode.DARK -> true
        }

        handler.post {
            dismissInternal()

            val overlayView = buildFullScreenView(
                isDark = isDark,
                appName = appName,
                title = title,
                content = content,
                onJump = {
                    onStopFeedback()
                    dismissInternal()
                    if (contentIntent != null) {
                        FloatingCapsuleManager.sendPendingIntentSafely(contentIntent)
                    }
                },
                onClose = {
                    onStopFeedback()
                    dismissInternal()
                }
            )

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }

            runCatching {
                windowManager.addView(overlayView, params)
                currentView = overlayView
                val runnable = Runnable {
                    onStopFeedback()
                    dismissInternal()
                }
                dismissRunnable = runnable
                handler.postDelayed(runnable, autoDismissMillis)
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
            runCatching { windowManager?.removeViewImmediate(view) }
        }
        currentView = null
    }

    private fun buildFullScreenView(
        isDark: Boolean,
        appName: String,
        title: String,
        content: String,
        onJump: () -> Unit,
        onClose: () -> Unit
    ): View {
        val bgColors = if (isDark) {
            intArrayOf(Color.parseColor("#F50A0E19"), Color.parseColor("#F5111726"), Color.parseColor("#F50B0F1A"))
        } else {
            intArrayOf(Color.parseColor("#F5E7EFF8"), Color.parseColor("#F5F3F7FC"), Color.parseColor("#F5EBF1F8"))
        }
        val textPrimary = if (isDark) Color.parseColor("#F3F6FC") else Color.parseColor("#141C2B")
        val textSecondary = if (isDark) Color.parseColor("#9AA7BD") else Color.parseColor("#5D6B82")
        val cardFill = if (isDark) Color.parseColor("#B8161D2E") else Color.parseColor("#BDFFFFFF")
        val cardStroke = if (isDark) Color.parseColor("#2EFFFFFF") else Color.parseColor("#F0FFFFFF")
        val pillFill = if (isDark) Color.parseColor("#17FFFFFF") else Color.parseColor("#C2FFFFFF")
        val ringFillOuter = if (isDark) Color.parseColor("#0DFFFFFF") else Color.parseColor("#123B7DDD")
        val ringStrokeOuter = if (isDark) Color.parseColor("#24FFFFFF") else Color.parseColor("#383B7DDD")
        val ringFillMid = if (isDark) Color.parseColor("#14FFFFFF") else Color.parseColor("#1C3B7DDD")
        val ringStrokeMid = if (isDark) Color.parseColor("#33FFFFFF") else Color.parseColor("#4D3B7DDD")

        val root = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(64), dp(28), dp(48))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, bgColors)
        }

        // Top spacer
        root.addView(View(appContext), LinearLayout.LayoutParams(1, 0, 0.7f))

        // 3 concentric radar rings + circular Liquid Glass envelope artwork
        val radarContainer = FrameLayout(appContext).apply {
            layoutParams = LinearLayout.LayoutParams(dp(236), dp(236)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }

        val outerRing = View(appContext).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ringFillOuter)
                setStroke(dp(1), ringStrokeOuter)
            }
        }
        radarContainer.addView(
            outerRing,
            FrameLayout.LayoutParams(dp(230), dp(230), Gravity.CENTER)
        )

        val midRing = View(appContext).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ringFillMid)
                setStroke(dp(1), ringStrokeMid)
            }
        }
        radarContainer.addView(
            midRing,
            FrameLayout.LayoutParams(dp(182), dp(182), Gravity.CENTER)
        )

        val emblemImage = ImageView(appContext).apply {
            setImageResource(R.drawable.ic_launcher_glass_full)
            scaleType = ImageView.ScaleType.CENTER_CROP
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setOval(0, 0, view.width, view.height)
                }
            }
            clipToOutline = true
        }
        radarContainer.addView(
            emblemImage,
            FrameLayout.LayoutParams(dp(134), dp(134), Gravity.CENTER)
        )
        root.addView(radarContainer)

        root.addView(View(appContext), LinearLayout.LayoutParams(1, 0, 0.8f))

        // Source pill badge
        val sourceText = if (title.isNotBlank()) "$appName · $title" else appName
        val badge = TextView(appContext).apply {
            text = sourceText
            setTextColor(textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(dp(16), dp(6), dp(16), dp(6))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(20).toFloat()
                setColor(pillFill)
                setStroke(dp(1), cardStroke)
            }
        }
        root.addView(
            badge,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        // Headline
        val headline = TextView(appContext).apply {
            text = "收到新红包"
            setTextColor(textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(18))
        }
        root.addView(headline)

        // Message preview frosted glass card
        val previewCard = TextView(appContext).apply {
            text = content.ifBlank { "[微信红包] 点击进入聊天查看" }
            setTextColor(textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            gravity = Gravity.CENTER
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(20).toFloat()
                setColor(cardFill)
                setStroke(dp(1), cardStroke)
            }
        }
        root.addView(
            previewCard,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(View(appContext), LinearLayout.LayoutParams(1, 0, 1.0f))

        // Luminous sky-blue glass pill CTA: "立即进入聊天 →"
        val ctaButton = TextView(appContext).apply {
            text = "立即进入聊天  →"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.parseColor("#4A8DF8"), Color.parseColor("#6BC5F8"))
            ).apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(30).toFloat()
                setStroke(dp(1), Color.parseColor("#8CFFFFFF"))
            }
            setOnClickListener { onJump() }
        }
        root.addView(
            ctaButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )

        // Quiet dismiss button: "稍后关闭"
        val dismissButton = TextView(appContext).apply {
            text = "稍后关闭"
            setTextColor(textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(16), dp(24), dp(8))
            setOnClickListener { onClose() }
        }
        root.addView(
            dismissButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        return root
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            appContext.resources.displayMetrics
        ).toInt()
}
