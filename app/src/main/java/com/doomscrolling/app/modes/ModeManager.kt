package com.doomscrolling.app.modes

import android.content.Context
import android.content.SharedPreferences
import com.doomscrolling.app.models.AppMode
import com.doomscrolling.app.models.AppLockConfig
import com.doomscrolling.app.models.FocusGpsConfig
import com.doomscrolling.app.models.ScheduleConfig
import org.json.JSONObject

/**
 * Manages the currently active mode and its configuration
 */
class ModeManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "doomscrolling_modes", Context.MODE_PRIVATE
    )
    
    var currentMode: AppMode
        get() = AppMode.valueOf(prefs.getString("current_mode", AppMode.DISABLED.name)!!)
        set(value) {
            prefs.edit().putString("current_mode", value.name).apply()
        }
    
    var currentConfigJson: String
        get() = prefs.getString("current_config", "{}")!!
        set(value) {
            prefs.edit().putString("current_config", value).apply()
        }
    
    fun getAppLockConfig(): AppLockConfig? {
        if (currentMode != AppMode.APP_LOCK) return null
        return try {
            val json = JSONObject(currentConfigJson)
            AppLockConfig(
                lockedPackages = json.getJSONArray("lockedPackages").let { arr ->
                    List(arr.length()) { arr.getString(it) }
                },
                unlockOnNfcScan = json.optBoolean("unlockOnNfcScan", true)
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun setAppLockConfig(config: AppLockConfig) {
        currentMode = AppMode.APP_LOCK
        currentConfigJson = JSONObject().apply {
            put("lockedPackages", config.lockedPackages)
            put("unlockOnNfcScan", config.unlockOnNfcScan)
        }.toString()
    }
    
    fun getFocusGpsConfig(): FocusGpsConfig? {
        if (currentMode != AppMode.FOCUS_GPS) return null
        return try {
            val json = JSONObject(currentConfigJson)
            FocusGpsConfig(
                latitude = json.getDouble("latitude"),
                longitude = json.getDouble("longitude"),
                radiusMeters = json.getDouble("radiusMeters").toFloat(),
                lockedPackages = json.getJSONArray("lockedPackages").let { arr ->
                    List(arr.length()) { arr.getString(it) }
                }
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun setFocusGpsConfig(config: FocusGpsConfig) {
        currentMode = AppMode.FOCUS_GPS
        currentConfigJson = JSONObject().apply {
            put("latitude", config.latitude)
            put("longitude", config.longitude)
            put("radiusMeters", config.radiusMeters)
            put("lockedPackages", config.lockedPackages)
        }.toString()
    }
    
    fun getScheduleConfig(): ScheduleConfig? {
        if (currentMode != AppMode.SCHEDULE) return null
        return try {
            val json = JSONObject(currentConfigJson)
            ScheduleConfig(
                startHour = json.getInt("startHour"),
                startMinute = json.getInt("startMinute"),
                endHour = json.getInt("endHour"),
                endMinute = json.getInt("endMinute"),
                daysOfWeek = json.getJSONArray("daysOfWeek").let { arr ->
                    List(arr.length()) { arr.getInt(it) }
                },
                lockedPackages = json.getJSONArray("lockedPackages").let { arr ->
                    List(arr.length()) { arr.getString(it) }
                }
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun setScheduleConfig(config: ScheduleConfig) {
        currentMode = AppMode.SCHEDULE
        currentConfigJson = JSONObject().apply {
            put("startHour", config.startHour)
            put("startMinute", config.startMinute)
            put("endHour", config.endHour)
            put("endMinute", config.endMinute)
            put("daysOfWeek", config.daysOfWeek)
            put("lockedPackages", config.lockedPackages)
        }.toString()
    }
    
    fun disable() {
        currentMode = AppMode.DISABLED
        currentConfigJson = "{}"
    }
}
