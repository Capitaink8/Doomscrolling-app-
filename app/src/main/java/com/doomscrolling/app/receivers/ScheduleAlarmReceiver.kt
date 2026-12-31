package com.doomscrolling.app.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.doomscrolling.app.modes.ModeManager

/**
 * Receiver for schedule-based mode alarms
 * Triggers app locking/unlocking at configured times
 */
class ScheduleAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val modeManager = ModeManager(context)
        
        if (modeManager.currentMode != com.doomscrolling.app.models.AppMode.SCHEDULE) {
            return
        }
        
        val config = modeManager.getScheduleConfig() ?: return
        val action = intent.action
        
        when (action) {
            "com.doomscrolling.app.action.SCHEDULE_START" -> {
                // Activate schedule-based locking
                val lockIntent = Intent("com.doomscrolling.app.action.ACTIVATE_SCHEDULE").apply {
                    putExtra("lockedPackages", config.lockedPackages.toTypedArray())
                }
                context.sendBroadcast(lockIntent)
            }
            "com.doomscrolling.app.action.SCHEDULE_END" -> {
                // Deactivate schedule-based locking
                val unlockIntent = Intent("com.doomscrolling.app.action.DEACTIVATE_SCHEDULE")
                context.sendBroadcast(unlockIntent)
            }
        }
    }
}
