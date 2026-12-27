package com.example.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppTab
import com.example.data.BubbleCustomization
import com.example.data.BubbleIconStyle
import com.example.data.BubbleTool
import com.example.data.PetalKitDatabase
import com.example.data.PetalKitRepository
import com.example.data.PreferencesStore
import com.example.data.SubScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object FloatingBubbleController {
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_OPEN_SUBSCREEN = "extra_open_subscreen"
    const val EXTRA_OPEN_ADD_SLOT = "extra_open_add_slot"
    const val ACTION_STOP = "com.example.action.STOP_BUBBLE"

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    internal fun setRunning(running: Boolean) {
        _isRunning.value = running
    }

    fun canDrawOverlays(context: Context): Boolean =
        Settings.canDrawOverlays(context)

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
                Toast.makeText(context, "Open Settings → Display over other apps", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun start(context: Context): Boolean {
        if (!canDrawOverlays(context)) return false
        val intent = Intent(context, FloatingBubbleService::class.java)
        return try {
            ContextCompat.startForegroundService(context, intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stop(context: Context) {
        context.stopService(Intent(context, FloatingBubbleService::class.java))
        _isRunning.value = false
    }
}

class FloatingBubbleService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var windowManager: WindowManager
    private lateinit var repository: PetalKitRepository

    private var anchorContainer: FrameLayout? = null
    private var anchorParams: WindowManager.LayoutParams? = null
    private var menuContainer: View? = null
    private var menuParams: WindowManager.LayoutParams? = null
    private var anchorBubble: Bubble3DView? = null

    private var currentConfig: BubbleCustomization = BubbleCustomization()
    private var isExpanded = false
    private var floatAnimator: ValueAnimator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        repository = PetalKitRepository(
            PetalKitDatabase.getInstance(applicationContext),
            PreferencesStore(applicationContext)
        )
        startForegroundWithNotification()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        createAnchorBubble()
        observeCustomizationChanges()
        FloatingBubbleController.setRunning(true)
    }

    private fun observeCustomizationChanges() {
        serviceScope.launch(Dispatchers.Main) {
            repository.preferences
                .map { it.bubbleCustomization }
                .distinctUntilChanged()
                .collect { config ->
                    currentConfig = config
                    applyCustomization(config)
                }
        }
    }

    private fun applyCustomization(config: BubbleCustomization) {
        val bubble = anchorBubble ?: return
        val params = anchorParams ?: return
        val container = anchorContainer ?: return

        val sizePx = dp(config.sizeDp.coerceIn(48, 92))
        val bp = config.palette
        bubble.tintMain = bp.mainHex.toInt()
        bubble.tintSecondary = bp.secondaryHex.toInt()
        bubble.tintRim = bp.rimHex.toInt()
        bubble.alphaFactor = config.opacity.coerceIn(0.50f, 1.0f)
        if (!isExpanded) {
            bubble.symbol = mapIconStyle(config.iconStyle)
        }
        bubble.layoutParams = FrameLayout.LayoutParams(sizePx, sizePx)

        params.width = sizePx
        params.height = sizePx
        runCatching { windowManager.updateViewLayout(container, params) }

        if (config.bobAnimation) {
            if (floatAnimator?.isRunning != true) floatAnimator?.start()
        } else {
            floatAnimator?.pause()
            bubble.translationY = 0f
            bubble.sheenPhase = 0f
        }
        bubble.invalidate()
    }

    private fun mapIconStyle(style: BubbleIconStyle): BubbleSymbol = when (style) {
        BubbleIconStyle.PETAL -> BubbleSymbol.PETAL
        BubbleIconStyle.DROP -> BubbleSymbol.DROP
        BubbleIconStyle.MIC -> BubbleSymbol.MIC
        BubbleIconStyle.HEART -> BubbleSymbol.HEART
        BubbleIconStyle.STAR -> BubbleSymbol.STAR
        BubbleIconStyle.MOON -> BubbleSymbol.MOON
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == FloatingBubbleController.ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (anchorContainer == null) {
            createAnchorBubble()
        }
        FloatingBubbleController.setRunning(true)
        return START_STICKY
    }

    private fun startForegroundWithNotification() {
        val channelId = "petalkit_bubble_service"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                channelId,
                "Floating 3D Bubble",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps your wiwi's 3D quick bubble visible over other apps"
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }

        val openPending = PendingIntent.getActivity(
            this,
            5101,
            Intent(this, MainActivity::class.java).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            ),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopPending = PendingIntent.getService(
            this,
            5102,
            Intent(this, FloatingBubbleService::class.java).apply {
                action = FloatingBubbleController.ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notif_petal)
            .setContentTitle("wiwi's 3D Bubble active")
            .setContentText("Tap your floating bubble anytime for water, speech, or sleep")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPending)
            .addAction(0, "Hide Bubble", stopPending)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                5100,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(5100, notification)
        }
    }

    private fun overlayWindowType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    @SuppressLint("ClickableViewAccessibility")
    private fun createAnchorBubble() {
        val bubbleSizePx = dp(currentConfig.sizeDp)
        val screenW = resources.displayMetrics.widthPixels
        val screenH = resources.displayMetrics.heightPixels

        val params = WindowManager.LayoutParams(
            bubbleSizePx,
            bubbleSizePx,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = screenW - bubbleSizePx - dp(10)
            y = (screenH * 0.42f).toInt()
        }

        val container = FrameLayout(this)
        val bp = currentConfig.palette
        val bubbleView = Bubble3DView(
            context = this,
            tintMain = bp.mainHex.toInt(),
            tintSecondary = bp.secondaryHex.toInt(),
            tintRim = bp.rimHex.toInt(),
            symbol = mapIconStyle(currentConfig.iconStyle)
        ).apply {
            alphaFactor = currentConfig.opacity
            layoutParams = FrameLayout.LayoutParams(bubbleSizePx, bubbleSizePx)
        }
        container.addView(bubbleView)

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            val currentSizePx = params.width
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    bubbleView.animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).start()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) {
                        moved = true
                        if (isExpanded) collapseMenu()
                    }
                    params.x = (initialX + dx).coerceIn(0, screenW - currentSizePx)
                    params.y = (initialY + dy).coerceIn(dp(24), screenH - currentSizePx - dp(40))
                    runCatching { windowManager.updateViewLayout(container, params) }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    bubbleView.animate().scaleX(1f).scaleY(1f)
                        .setInterpolator(OvershootInterpolator(2.2f))
                        .setDuration(220)
                        .start()
                    if (!moved) {
                        toggleMenu()
                    } else if (currentConfig.edgeSnap) {
                        snapToNearestEdge(params, container, currentSizePx, screenW)
                    }
                    true
                }
                else -> false
            }
        }

        floatAnimator = ValueAnimator.ofFloat(0f, (Math.PI * 2).toFloat()).apply {
            duration = 3800L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { anim ->
                if (!currentConfig.bobAnimation) return@addUpdateListener
                val phase = anim.animatedValue as Float
                bubbleView.sheenPhase = phase
                bubbleView.translationY = sin(phase.toDouble()).toFloat() * dp(2.4f)
                bubbleView.invalidate()
            }
            start()
        }

        anchorBubble = bubbleView
        anchorContainer = container
        anchorParams = params
        runCatching { windowManager.addView(container, params) }
    }

    private fun snapToNearestEdge(
        params: WindowManager.LayoutParams,
        container: View,
        bubbleSizePx: Int,
        screenW: Int
    ) {
        val margin = dp(8)
        val targetX = if (params.x + bubbleSizePx / 2 > screenW / 2) {
            screenW - bubbleSizePx - margin
        } else {
            margin
        }
        ValueAnimator.ofInt(params.x, targetX).apply {
            duration = 260L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                params.x = it.animatedValue as Int
                runCatching { windowManager.updateViewLayout(container, params) }
            }
            start()
        }
    }

    private fun toggleMenu() {
        if (isExpanded) collapseMenu() else expandMenu()
    }

    private fun expandMenu() {
        val aParams = anchorParams ?: return
        val screenW = resources.displayMetrics.widthPixels
        val screenH = resources.displayMetrics.heightPixels
        val onRight = aParams.x + aParams.width / 2 > screenW / 2

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (onRight) Gravity.END else Gravity.START
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        val toolItems: List<Pair<Triple<String, BubbleSymbol, Int>, () -> Unit>> =
            currentConfig.enabledTools.map { tool ->
                when (tool) {
                    BubbleTool.WATER -> Triple("+250 ml Water", BubbleSymbol.DROP, Color.parseColor("#9AC3D9")) to {
                        logWaterFromOverlay(250)
                        collapseMenu()
                    }
                    BubbleTool.VOICE -> Triple("Speech Studio", BubbleSymbol.MIC, Color.parseColor("#EEA6B9")) to {
                        openAppTab(AppTab.VOICE)
                        collapseMenu()
                    }
                    BubbleTool.SLEEP -> Triple("Sleep Garden", BubbleSymbol.MOON, Color.parseColor("#C5A8E0")) to {
                        openSubScreen(SubScreen.SLEEP)
                        collapseMenu()
                    }
                    BubbleTool.REMINDERS -> Triple("Reminders", BubbleSymbol.BELL, Color.parseColor("#F1AE5D")) to {
                        openAppTab(AppTab.REMINDERS)
                        collapseMenu()
                    }
                    BubbleTool.TIMER -> Triple("Tea Timer", BubbleSymbol.TIMER, Color.parseColor("#93B652")) to {
                        openSubScreen(SubScreen.TIMER)
                        collapseMenu()
                    }
                    BubbleTool.CHECKLIST -> Triple("Checklist", BubbleSymbol.CHECKLIST, Color.parseColor("#A9CCA0")) to {
                        openSubScreen(SubScreen.CHECKLIST)
                        collapseMenu()
                    }
                    BubbleTool.MOOD -> Triple("Mood Check-In", BubbleSymbol.HEART, Color.parseColor("#F0B4C5")) to {
                        openSubScreen(SubScreen.MOOD)
                        collapseMenu()
                    }
                    BubbleTool.BREATHE -> Triple("Box Breathe", BubbleSymbol.BREATHE, Color.parseColor("#9ACBD6")) to {
                        openSubScreen(SubScreen.BREATHE)
                        collapseMenu()
                    }
                    BubbleTool.SPLIT_CALC -> Triple("Split & Tip", BubbleSymbol.CALC, Color.parseColor("#E8BC82")) to {
                        openSubScreen(SubScreen.SPLIT_CALC)
                        collapseMenu()
                    }
                    BubbleTool.UNITS -> Triple("Unit Converter", BubbleSymbol.UNITS, Color.parseColor("#C2B5DF")) to {
                        openSubScreen(SubScreen.UNITS)
                        collapseMenu()
                    }
                    BubbleTool.SOUNDS -> Triple("Ambient Sounds", BubbleSymbol.SOUNDS, Color.parseColor("#9ACBD6")) to {
                        openSubScreen(SubScreen.SOUNDS)
                        collapseMenu()
                    }
                    BubbleTool.THEMES -> Triple("Themes & Bubble", BubbleSymbol.STAR, Color.parseColor("#E7B8C8")) to {
                        openSubScreen(SubScreen.THEMES)
                        collapseMenu()
                    }
                    BubbleTool.ADD_SLOT -> Triple("Add Tool Slot", BubbleSymbol.ADD, Color.parseColor("#93B652")) to {
                        openAddSlotDialog()
                        collapseMenu()
                    }
                }
            }

        val items = toolItems + listOf(
            Triple("Open wiwi's", BubbleSymbol.HOME, Color.parseColor("#93B652")) to {
                openAppTab(AppTab.HOME)
                collapseMenu()
            },
            Triple("Hide Bubble", BubbleSymbol.CLOSE, Color.parseColor("#C9B8AA")) to {
                serviceScope.launch {
                    repository.preferencesStore.setShowMiniBubbles(false)
                }
                stopSelf()
            }
        )

        items.forEachIndexed { idx, (spec, action) ->
            val (label, symbol, mainColor) = spec
            val row = build3DMenuRow(label, symbol, mainColor, onRight) { action() }
            row.alpha = 0f
            row.scaleX = 0.72f
            row.scaleY = 0.72f
            column.addView(row)
            row.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay((idx.coerceAtMost(8) * 24).toLong())
                .setDuration(200L)
                .setInterpolator(OvershootInterpolator(1.5f))
                .start()
        }

        val maxAllowedHeight = (screenH - dp(156)).coerceAtLeast(dp(220))
        val estimatedMenuHeight = (items.size * dp(54) + dp(14)).coerceAtMost(maxAllowedHeight)
        val menuRoot: View = if (items.size > 7) {
            ScrollView(this).apply {
                isVerticalScrollBarEnabled = false
                addView(column)
            }
        } else {
            column
        }

        val menuY = (aParams.y - estimatedMenuHeight + dp(4)).let { candidate ->
            if (candidate < dp(48)) (aParams.y + aParams.height + dp(6)).coerceAtMost(screenH - estimatedMenuHeight - dp(24))
            else candidate
        }

        val mParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (items.size > 7) estimatedMenuHeight else WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = if (onRight) Gravity.TOP or Gravity.END else Gravity.TOP or Gravity.START
            x = dp(14)
            y = menuY.coerceAtLeast(dp(32))
        }

        menuContainer = menuRoot
        menuParams = mParams
        isExpanded = true
        anchorBubble?.symbol = BubbleSymbol.CLOSE
        anchorBubble?.invalidate()
        runCatching { windowManager.addView(menuRoot, mParams) }
    }

    private fun build3DMenuRow(
        label: String,
        symbol: BubbleSymbol,
        tintColor: Int,
        alignRight: Boolean,
        onClick: () -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(2), dp(4), dp(2))
            setOnClickListener { onClick() }
        }

        val pill = TextView(this).apply {
            text = label
            setTextColor(Color.parseColor("#423A33"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor("#F4FAF6EC"))
                setStroke(dp(1), Color.parseColor("#667D6B5D"))
            }
            elevation = dp(4).toFloat()
        }

        val orb = Bubble3DView(
            context = this,
            tintMain = tintColor,
            tintSecondary = Color.parseColor("#FAF6EC"),
            tintRim = Color.WHITE,
            symbol = symbol
        ).apply {
            alphaFactor = currentConfig.opacity
            layoutParams = LinearLayout.LayoutParams(dp(46), dp(46)).apply {
                if (alignRight) leftMargin = dp(6) else rightMargin = dp(6)
            }
        }

        if (alignRight) {
            row.addView(pill)
            row.addView(orb)
        } else {
            row.addView(orb)
            row.addView(pill)
        }
        return row
    }

    private fun collapseMenu() {
        menuContainer?.let { runCatching { windowManager.removeView(it) } }
        menuContainer = null
        menuParams = null
        isExpanded = false
        anchorBubble?.symbol = mapIconStyle(currentConfig.iconStyle)
        anchorBubble?.invalidate()
    }

    private fun logWaterFromOverlay(amountMl: Int) {
        serviceScope.launch {
            repository.addWaterLog(amountMl)
        }
        Toast.makeText(applicationContext, "+${amountMl} ml logged to wiwi's", Toast.LENGTH_SHORT).show()
    }

    private fun openAppTab(tab: AppTab) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(FloatingBubbleController.EXTRA_OPEN_TAB, tab.name)
        }
        startActivity(intent)
    }

    private fun openSubScreen(subScreen: SubScreen) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(FloatingBubbleController.EXTRA_OPEN_SUBSCREEN, subScreen.name)
        }
        startActivity(intent)
    }

    private fun openAddSlotDialog() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(FloatingBubbleController.EXTRA_OPEN_ADD_SLOT, true)
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        floatAnimator?.cancel()
        collapseMenu()
        anchorContainer?.let { runCatching { windowManager.removeView(it) } }
        anchorContainer = null
        anchorBubble = null
        serviceScope.cancel()
        FloatingBubbleController.setRunning(false)
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            resources.displayMetrics
        )
}

enum class BubbleSymbol {
    PETAL, DROP, MIC, BELL, HOME, CLOSE, HEART, STAR, MOON,
    TIMER, CHECKLIST, BREATHE, CALC, UNITS, SOUNDS, ADD
}

class Bubble3DView(
    context: Context,
    var tintMain: Int,
    var tintSecondary: Int,
    var tintRim: Int,
    var symbol: BubbleSymbol = BubbleSymbol.PETAL
) : View(context) {

    var sheenPhase: Float = 0f
    var alphaFactor: Float = 0.96f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#423A33")
        style = Paint.Style.FILL
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h / 2f - w * 0.03f
        val r = (minOf(w, h) / 2f) * 0.78f
        if (r <= 2f) return
        val af = alphaFactor.coerceIn(0.45f, 1.0f)

        // 1. Soft 3D contact shadow beneath the sphere
        paint.shader = RadialGradient(
            cx, cy + r * 0.92f, r * 0.85f,
            intArrayOf(Color.argb((72 * af).toInt(), 66, 58, 51), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(cx - r * 0.72f, cy + r * 0.72f, cx + r * 0.72f, cy + r * 1.12f, paint)

        // 2. Main 3D glass sphere body
        paint.shader = RadialGradient(
            cx - r * 0.30f, cy - r * 0.34f, r * 1.38f,
            intArrayOf(
                Color.argb((242 * af).toInt(), 255, 253, 249),
                withAlpha(tintMain, (198 * af).toInt()),
                withAlpha(tintSecondary, (215 * af).toInt()),
                withAlpha(darken(tintMain, 0.78f), (232 * af).toInt())
            ),
            floatArrayOf(0f, 0.42f, 0.78f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, paint)

        // 3. Iridescent rim sweep
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = r * 0.10f
        paint.shader = SweepGradient(
            cx, cy,
            intArrayOf(
                withAlpha(Color.WHITE, (185 * af).toInt()),
                withAlpha(tintMain, (140 * af).toInt()),
                withAlpha(tintSecondary, (155 * af).toInt()),
                withAlpha(tintRim, (130 * af).toInt()),
                withAlpha(Color.WHITE, (185 * af).toInt())
            ),
            null
        )
        canvas.drawCircle(cx, cy, r - paint.strokeWidth * 0.5f, paint)
        paint.style = Paint.Style.FILL
        paint.shader = null

        // 4. Bottom caustic bounce glow
        paint.shader = RadialGradient(
            cx + r * 0.18f, cy + r * 0.52f, r * 0.55f,
            intArrayOf(Color.argb((145 * af).toInt(), 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx + r * 0.14f, cy + r * 0.42f, r * 0.45f, paint)
        paint.shader = null

        // 5. Top-left glossy specular highlight
        val wobble = sin(sheenPhase.toDouble()).toFloat() * r * 0.03f
        paint.color = Color.argb((230 * af).toInt(), 255, 255, 255)
        canvas.save()
        canvas.rotate(-34f, cx - r * 0.34f, cy - r * 0.40f + wobble)
        rect.set(
            cx - r * 0.56f, cy - r * 0.55f + wobble,
            cx - r * 0.12f, cy - r * 0.28f + wobble
        )
        canvas.drawOval(rect, paint)
        canvas.restore()

        paint.color = Color.argb((215 * af).toInt(), 255, 255, 255)
        canvas.drawCircle(cx - r * 0.12f, cy - r * 0.56f, r * 0.075f, paint)

        drawSymbol(canvas, cx, cy, r * 0.40f)
    }

    private fun drawSymbol(canvas: Canvas, cx: Float, cy: Float, s: Float) {
        iconPaint.color = Color.parseColor("#423A33")
        iconPaint.style = Paint.Style.FILL
        when (symbol) {
            BubbleSymbol.PETAL -> {
                iconPaint.color = Color.argb(215, 255, 255, 255)
                for (i in 0 until 5) {
                    canvas.save()
                    canvas.rotate(i * 72f, cx, cy)
                    canvas.drawCircle(cx, cy - s * 0.56f, s * 0.42f, iconPaint)
                    canvas.restore()
                }
                iconPaint.color = Color.parseColor("#F1AE5D")
                canvas.drawCircle(cx, cy, s * 0.32f, iconPaint)
            }
            BubbleSymbol.DROP -> {
                val path = android.graphics.Path().apply {
                    moveTo(cx, cy - s * 0.95f)
                    cubicTo(cx + s * 0.85f, cy + s * 0.05f, cx + s * 0.72f, cy + s * 0.92f, cx, cy + s * 0.92f)
                    cubicTo(cx - s * 0.72f, cy + s * 0.92f, cx - s * 0.85f, cy + s * 0.05f, cx, cy - s * 0.95f)
                    close()
                }
                iconPaint.color = Color.parseColor("#35647D")
                canvas.drawPath(path, iconPaint)
            }
            BubbleSymbol.MIC -> {
                iconPaint.color = Color.parseColor("#A94D6A")
                rect.set(cx - s * 0.38f, cy - s * 0.88f, cx + s * 0.38f, cy + s * 0.22f)
                canvas.drawRoundRect(rect, s * 0.38f, s * 0.38f, iconPaint)
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.16f
                rect.set(cx - s * 0.62f, cy - s * 0.22f, cx + s * 0.62f, cy + s * 0.56f)
                canvas.drawArc(rect, 0f, 180f, false, iconPaint)
                canvas.drawLine(cx, cy + s * 0.56f, cx, cy + s * 0.92f, iconPaint)
                canvas.drawLine(cx - s * 0.34f, cy + s * 0.92f, cx + s * 0.34f, cy + s * 0.92f, iconPaint)
            }
            BubbleSymbol.HEART -> {
                iconPaint.color = Color.parseColor("#C75B7A")
                val path = android.graphics.Path().apply {
                    moveTo(cx, cy + s * 0.82f)
                    cubicTo(cx - s * 1.15f, cy + s * 0.12f, cx - s * 0.85f, cy - s * 0.92f, cx, cy - s * 0.32f)
                    cubicTo(cx + s * 0.85f, cy - s * 0.92f, cx + s * 1.15f, cy + s * 0.12f, cx, cy + s * 0.82f)
                    close()
                }
                canvas.drawPath(path, iconPaint)
            }
            BubbleSymbol.STAR -> {
                iconPaint.color = Color.parseColor("#E89F3C")
                val path = android.graphics.Path()
                val outer = s * 0.92f
                val inner = s * 0.40f
                for (i in 0 until 10) {
                    val angle = Math.toRadians((i * 36.0) - 90.0)
                    val radius = if (i % 2 == 0) outer else inner
                    val px = cx + (radius * cos(angle)).toFloat()
                    val py = cy + (radius * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                canvas.drawPath(path, iconPaint)
            }
            BubbleSymbol.MOON -> {
                iconPaint.color = Color.parseColor("#5D4B8A")
                val path = android.graphics.Path().apply {
                    addCircle(cx, cy, s * 0.78f, android.graphics.Path.Direction.CW)
                }
                val cutout = android.graphics.Path().apply {
                    addCircle(cx + s * 0.34f, cy - s * 0.24f, s * 0.64f, android.graphics.Path.Direction.CW)
                }
                path.op(cutout, android.graphics.Path.Op.DIFFERENCE)
                canvas.drawPath(path, iconPaint)
            }
            BubbleSymbol.BELL -> {
                iconPaint.color = Color.parseColor("#8E5516")
                val path = android.graphics.Path().apply {
                    moveTo(cx, cy - s * 0.85f)
                    cubicTo(cx + s * 0.65f, cy - s * 0.65f, cx + s * 0.65f, cy + s * 0.25f, cx + s * 0.82f, cy + s * 0.52f)
                    lineTo(cx - s * 0.82f, cy + s * 0.52f)
                    cubicTo(cx - s * 0.65f, cy + s * 0.25f, cx - s * 0.65f, cy - s * 0.65f, cx, cy - s * 0.85f)
                    close()
                }
                canvas.drawPath(path, iconPaint)
                canvas.drawCircle(cx, cy + s * 0.72f, s * 0.20f, iconPaint)
            }
            BubbleSymbol.HOME -> {
                iconPaint.color = Color.parseColor("#4E6B22")
                val path = android.graphics.Path().apply {
                    moveTo(cx, cy - s * 0.82f)
                    lineTo(cx + s * 0.85f, cy - s * 0.05f)
                    lineTo(cx + s * 0.6f, cy - s * 0.05f)
                    lineTo(cx + s * 0.6f, cy + s * 0.78f)
                    lineTo(cx - s * 0.6f, cy + s * 0.78f)
                    lineTo(cx - s * 0.6f, cy - s * 0.05f)
                    lineTo(cx - s * 0.85f, cy - s * 0.05f)
                    close()
                }
                canvas.drawPath(path, iconPaint)
            }
            BubbleSymbol.CLOSE -> {
                iconPaint.color = Color.parseColor("#423A33")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.22f
                canvas.drawLine(cx - s * 0.52f, cy - s * 0.52f, cx + s * 0.52f, cy + s * 0.52f, iconPaint)
                canvas.drawLine(cx + s * 0.52f, cy - s * 0.52f, cx - s * 0.52f, cy + s * 0.52f, iconPaint)
            }
            BubbleSymbol.TIMER -> {
                iconPaint.color = Color.parseColor("#4E6B22")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.18f
                canvas.drawCircle(cx, cy + s * 0.08f, s * 0.68f, iconPaint)
                canvas.drawLine(cx - s * 0.28f, cy - s * 0.80f, cx + s * 0.28f, cy - s * 0.80f, iconPaint)
                canvas.drawLine(cx, cy + s * 0.08f, cx, cy - s * 0.30f, iconPaint)
                canvas.drawLine(cx, cy + s * 0.08f, cx + s * 0.30f, cy + s * 0.22f, iconPaint)
            }
            BubbleSymbol.CHECKLIST -> {
                iconPaint.color = Color.parseColor("#3E623C")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.18f
                canvas.drawLine(cx - s * 0.65f, cy - s * 0.42f, cx - s * 0.42f, cy - s * 0.20f, iconPaint)
                canvas.drawLine(cx - s * 0.42f, cy - s * 0.20f, cx - s * 0.16f, cy - s * 0.56f, iconPaint)
                canvas.drawLine(cx + s * 0.06f, cy - s * 0.38f, cx + s * 0.68f, cy - s * 0.38f, iconPaint)
                canvas.drawLine(cx - s * 0.62f, cy + s * 0.12f, cx + s * 0.68f, cy + s * 0.12f, iconPaint)
                canvas.drawLine(cx - s * 0.62f, cy + s * 0.56f, cx + s * 0.68f, cy + s * 0.56f, iconPaint)
            }
            BubbleSymbol.BREATHE -> {
                iconPaint.color = Color.parseColor("#2E6674")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.18f
                canvas.drawLine(cx - s * 0.72f, cy - s * 0.32f, cx + s * 0.52f, cy - s * 0.32f, iconPaint)
                canvas.drawLine(cx - s * 0.72f, cy + s * 0.10f, cx + s * 0.72f, cy + s * 0.10f, iconPaint)
                canvas.drawLine(cx - s * 0.52f, cy + s * 0.52f, cx + s * 0.34f, cy + s * 0.52f, iconPaint)
            }
            BubbleSymbol.CALC -> {
                iconPaint.color = Color.parseColor("#7E5320")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.17f
                canvas.drawLine(cx - s * 0.66f, cy - s * 0.36f, cx - s * 0.18f, cy - s * 0.36f, iconPaint)
                canvas.drawLine(cx - s * 0.42f, cy - s * 0.60f, cx - s * 0.42f, cy - s * 0.12f, iconPaint)
                canvas.drawLine(cx + s * 0.18f, cy - s * 0.36f, cx + s * 0.66f, cy - s * 0.36f, iconPaint)
                canvas.drawLine(cx - s * 0.66f, cy + s * 0.24f, cx + s * 0.66f, cy + s * 0.24f, iconPaint)
                canvas.drawLine(cx - s * 0.66f, cy + s * 0.56f, cx + s * 0.66f, cy + s * 0.56f, iconPaint)
            }
            BubbleSymbol.UNITS -> {
                iconPaint.color = Color.parseColor("#54457A")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.18f
                canvas.drawLine(cx - s * 0.68f, cy - s * 0.28f, cx + s * 0.62f, cy - s * 0.28f, iconPaint)
                canvas.drawLine(cx + s * 0.32f, cy - s * 0.56f, cx + s * 0.64f, cy - s * 0.28f, iconPaint)
                canvas.drawLine(cx + s * 0.68f, cy + s * 0.30f, cx - s * 0.62f, cy + s * 0.30f, iconPaint)
                canvas.drawLine(cx - s * 0.32f, cy + s * 0.58f, cx - s * 0.64f, cy + s * 0.30f, iconPaint)
            }
            BubbleSymbol.ADD -> {
                iconPaint.color = Color.parseColor("#4E6B22")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.22f
                canvas.drawLine(cx - s * 0.60f, cy, cx + s * 0.60f, cy, iconPaint)
                canvas.drawLine(cx, cy - s * 0.60f, cx, cy + s * 0.60f, iconPaint)
            }
            BubbleSymbol.SOUNDS -> {
                iconPaint.color = Color.parseColor("#2E6E7E")
                iconPaint.style = Paint.Style.STROKE
                iconPaint.strokeWidth = s * 0.19f
                canvas.drawLine(cx - s * 0.56f, cy - s * 0.22f, cx - s * 0.56f, cy + s * 0.22f, iconPaint)
                canvas.drawLine(cx - s * 0.20f, cy - s * 0.58f, cx - s * 0.20f, cy + s * 0.58f, iconPaint)
                canvas.drawLine(cx + s * 0.20f, cy - s * 0.36f, cx + s * 0.20f, cy + s * 0.36f, iconPaint)
                canvas.drawLine(cx + s * 0.56f, cy - s * 0.62f, cx + s * 0.56f, cy + s * 0.62f, iconPaint)
            }
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    private fun darken(color: Int, factor: Float): Int =
        Color.rgb(
            (Color.red(color) * factor).toInt().coerceIn(0, 255),
            (Color.green(color) * factor).toInt().coerceIn(0, 255),
            (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        )
}
