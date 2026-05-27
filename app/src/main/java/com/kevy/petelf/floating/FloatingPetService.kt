package com.kevy.petelf.floating

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.kevy.petelf.MainActivity
import com.kevy.petelf.R
import com.kevy.petelf.app.PetElfApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FloatingPetService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var windowManager: WindowManager
    private var rootView: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null
    private val appContainer get() = (application as PetElfApplication).appContainer

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        showFloatingPet()
        return START_STICKY
    }

    override fun onDestroy() {
        rootView?.let { windowManager.removeView(it) }
        rootView = null
        scope.cancel()
        super.onDestroy()
    }

    private fun showFloatingPet() {
        if (rootView != null) return
        val pet = TextView(this).apply {
            text = "绒耳团"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.text_primary))
            setBackgroundColor(getColor(R.color.leaf_light_green))
            setPadding(16, 16, 16, 16)
        }
        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = android.view.View.GONE
            addView(menuButton("喂食") { scope.launch { appContainer.feedPetUseCase(com.kevy.petelf.data.seed.SeedData.BASIC_FOOD_ITEM_ID, System.currentTimeMillis()) } })
            addView(menuButton("互动") { scope.launch { appContainer.interactWithPetUseCase(System.currentTimeMillis()) } })
            addView(menuButton("江湖") { scope.launch { appContainer.startJourneyUseCase(System.currentTimeMillis()) } })
            addView(menuButton("主页") {
                startActivity(
                    Intent(this@FloatingPetService, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                )
            })
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(pet, LinearLayout.LayoutParams(160, 120))
            addView(menu, LinearLayout.LayoutParams(180, -2))
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 80
            y = 240
        }
        params = lp
        rootView = root
        installDrag(root, menu)
        windowManager.addView(root, lp)
        scope.launch {
            appContainer.observeDisplayPetUseCase().collect {
                pet.text = it?.displayName ?: "PetElf"
            }
        }
    }

    private fun menuButton(text: String, action: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            textSize = 12f
            setOnClickListener { action() }
        }

    private fun installDrag(root: LinearLayout, menu: LinearLayout) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false
        root.setOnTouchListener { _, event ->
            val lp = params ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = lp.x
                    initialY = lp.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (kotlin.math.abs(dx) > 6 || kotlin.math.abs(dy) > 6) moved = true
                    lp.x = initialX + dx
                    lp.y = initialY + dy
                    windowManager.updateViewLayout(root, lp)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        menu.visibility = if (menu.visibility == android.view.View.VISIBLE) {
                            android.view.View.GONE
                        } else {
                            android.view.View.VISIBLE
                        }
                    }
                    scope.launch { appContainer.floatingPreferenceRepository.saveFloatingPosition(lp.x, lp.y) }
                    true
                }
                else -> false
            }
        }
    }
}
