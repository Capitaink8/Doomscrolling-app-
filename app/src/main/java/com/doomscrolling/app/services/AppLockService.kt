package com.doomscrolling.app.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.doomscrolling.app.LockScreenActivity
import com.doomscrolling.app.modes.ModeManager

/**
 * Accessibility service that monitors app usage and locks distracting apps
 * when a restrictive mode is active
 */
class AppLockService : AccessibilityService() {
    private lateinit var modeManager: ModeManager
    private var lastLockedPackage: String? = null
    private var lastLockTime: Long = 0
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        modeManager = ModeManager(this)
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        
        val packageName = event.packageName?.toString() ?: return
        
        // Check if we should lock this app based on current mode
        val shouldLock = when (modeManager.currentMode) {
            com.doomscrolling.app.models.AppMode.APP_LOCK -> {
                modeManager.getAppLockConfig()?.lockedPackages?.contains(packageName) == true
            }
            com.doomscrolling.app.models.AppMode.FOCUS_GPS -> {
                // GPS-based locking is handled by FocusGeofenceService
                false
            }
            com.doomscrolling.app.models.AppMode.SCHEDULE -> {
                modeManager.getScheduleConfig()?.lockedPackages?.contains(packageName) == true &&
                isInScheduleWindow()
            }
            com.doomscrolling.app.models.AppMode.DISABLED -> false
        }
        
        if (shouldLock && shouldShowLockScreen(packageName)) {
            showLockScreen(packageName)
        }
    }
    
    private fun isInScheduleWindow(): Boolean {
        val config = modeManager.getScheduleConfig() ?: return false
        val now = java.util.Calendar.getInstance()
        val currentDay = now.get(java.util.Calendar.DAY_OF_WEEK)
        val currentHour = now.get(java.util.Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(java.util.Calendar.MINUTE)
        
        if (!config.daysOfWeek.contains(currentDay)) return false
        
        val currentTime = currentHour * 60 + currentMinute
        val startTime = config.startHour * 60 + config.startMinute
        val endTime = config.endHour * 60 + config.endMinute
        
        return if (startTime <= endTime) {
            currentTime in startTime..endTime
        } else {
            // Handles overnight schedules (e.g., 22:00 to 06:00)
            currentTime >= startTime || currentTime <= endTime
        }
    }
    
    private fun shouldShowLockScreen(packageName: String): Boolean {
        val now = System.currentTimeMillis()
        // Avoid showing lock screen repeatedly for the same app within 5 seconds
        if (packageName == lastLockedPackage && now - lastLockTime < 5000) {
            return false
        }
        lastLockedPackage = packageName
        lastLockTime = now
        return true
    }
    
    private fun showLockScreen(packageName: String) {
        // Launch the lock screen overlay
        val intent = Intent(this, LockScreenActivity::class.java).apply {
            putExtra("locked_package", packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }
    
    override fun onInterrupt() {
        // Called when the service is interrupted
    }
}
