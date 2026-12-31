package com.doomscrolling.app.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Represents a programmable NFC tag with an associated mode
 */
@Entity(tableName = "nfc_tags")
data class NfcTag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tagId: String, // NFC tag identifier
    val name: String,
    val mode: AppMode,
    val configJson: String, // JSON configuration for the mode
    val createdAt: Date = Date()
)

/**
 * Different operating modes for the app
 */
enum class AppMode {
    APP_LOCK,      // Lock/unlock selected applications
    FOCUS_GPS,     // Focus mode triggered by GPS location
    SCHEDULE,      // Time-based mode (e.g., evening wind-down)
    DISABLED       // No active mode
}

/**
 * Configuration for app lock mode
 */
data class AppLockConfig(
    val lockedPackages: List<String>,
    val unlockOnNfcScan: Boolean = true
)

/**
 * Configuration for GPS focus mode
 */
data class FocusGpsConfig(
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Float,
    val lockedPackages: List<String>
)

/**
 * Configuration for schedule-based mode
 */
data class ScheduleConfig(
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysOfWeek: List<Int>, // 1=Monday ... 7=Sunday
    val lockedPackages: List<String>
)
