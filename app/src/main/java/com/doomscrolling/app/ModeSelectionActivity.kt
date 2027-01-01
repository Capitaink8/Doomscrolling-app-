package com.doomscrolling.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.doomscrolling.app.models.AppMode
import com.doomscrolling.app.models.AppLockConfig
import com.doomscrolling.app.models.FocusGpsConfig
import com.doomscrolling.app.models.ScheduleConfig
import com.doomscrolling.app.modes.ModeManager

/**
 * Activity for selecting and configuring operating modes
 */
class ModeSelectionActivity : AppCompatActivity() {
    private lateinit var modeManager: ModeManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mode_selection)
        
        modeManager = ModeManager(this)
        setupUI()
    }
    
    private fun setupUI() {
        val rgModes = findViewById<RadioGroup>(R.id.rg_modes)
        val btnConfigure = findViewById<Button>(R.id.btn_configure)
        val btnActivate = findViewById<Button>(R.id.btn_activate)
        
        // Set current selection
        when (modeManager.currentMode) {
            AppMode.APP_LOCK -> rgModes.check(R.id.rb_app_lock)
            AppMode.FOCUS_GPS -> rgModes.check(R.id.rb_focus_gps)
            AppMode.SCHEDULE -> rgModes.check(R.id.rb_schedule)
            AppMode.DISABLED -> rgModes.check(R.id.rb_disabled)
        }
        
        btnConfigure.setOnClickListener {
            val selectedId = rgModes.checkedRadioButtonId
            val mode = when (selectedId) {
                R.id.rb_app_lock -> AppMode.APP_LOCK
                R.id.rb_focus_gps -> AppMode.FOCUS_GPS
                R.id.rb_schedule -> AppMode.SCHEDULE
                R.id.rb_disabled -> AppMode.DISABLED
                else -> AppMode.DISABLED
            }
            
            configureMode(mode)
        }
        
        btnActivate.setOnClickListener {
            val selectedId = rgModes.checkedRadioButtonId
            val mode = when (selectedId) {
                R.id.rb_app_lock -> AppMode.APP_LOCK
                R.id.rb_focus_gps -> AppMode.FOCUS_GPS
                R.id.rb_schedule -> AppMode.SCHEDULE
                R.id.rb_disabled -> AppMode.DISABLED
                else -> AppMode.DISABLED
            }
            
            if (mode == AppMode.DISABLED) {
                modeManager.disable()
                Toast.makeText(this, "Mode désactivé", Toast.LENGTH_SHORT).show()
            } else {
                // Use default configuration - user should configure first
                Toast.makeText(
                    this, 
                    "Configurez d'abord le mode", 
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun configureMode(mode: AppMode) {
        when (mode) {
            AppMode.APP_LOCK -> {
                // For demo: lock Instagram and TikTok
                val config = AppLockConfig(
                    lockedPackages = listOf(
                        "com.instagram.android",
                        "com.zhiliaoapp.musically"
                    )
                )
                modeManager.setAppLockConfig(config)
                Toast.makeText(this, "Mode verrouillage configuré", Toast.LENGTH_SHORT).show()
            }
            AppMode.FOCUS_GPS -> {
                // Default: Paris center, 100m radius
                val config = FocusGpsConfig(
                    latitude = 48.8566,
                    longitude = 2.3522,
                    radiusMeters = 100f,
                    lockedPackages = listOf("com.instagram.android")
                )
                modeManager.setFocusGpsConfig(config)
                Toast.makeText(this, "Mode focus GPS configuré", Toast.LENGTH_SHORT).show()
            }
            AppMode.SCHEDULE -> {
                // Default: 22h-6h every day
                val config = ScheduleConfig(
                    startHour = 22,
                    startMinute = 0,
                    endHour = 6,
                    endMinute = 0,
                    daysOfWeek = listOf(1, 2, 3, 4, 5, 6, 7),
                    lockedPackages = listOf(
                        "com.instagram.android",
                        "com.zhiliaoapp.musically"
                    )
                )
                modeManager.setScheduleConfig(config)
                Toast.makeText(this, "Mode planning configuré", Toast.LENGTH_SHORT).show()
            }
            AppMode.DISABLED -> modeManager.disable()
        }
    }
}
