package com.doomscrolling.app.services

import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.IBinder
import com.doomscrolling.app.modes.ModeManager
import com.google.android.gms.location.*

/**
 * Service that monitors GPS location and activates focus mode
 * when the device enters/exits a defined geofence
 */
class FocusGeofenceService : Service() {
    private lateinit var modeManager: ModeManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var geofenceClient: GeofencingClient? = null
    private var currentGeofenceRequest: GeofencingRequest? = null
    private var isInsideGeofence = false
    
    override fun onCreate() {
        super.onCreate()
        modeManager = ModeManager(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        geofenceClient = LocationServices.getGeofencingClient(this)
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (modeManager.currentMode == com.doomscrolling.app.models.AppMode.FOCUS_GPS) {
            startMonitoring()
        }
        return START_STICKY
    }
    
    private fun startMonitoring() {
        val config = modeManager.getFocusGpsConfig() ?: return
        
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY, 30000
        ).build()
        
        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                checkGeofence(location, config)
            }
        }
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                android.os.Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            // Location permission not granted
            stopSelf()
        }
    }
    
    private fun checkGeofence(location: Location, config: com.doomscrolling.app.models.FocusGpsConfig) {
        val results = FloatArray(1)
        Location.distanceBetween(
            location.latitude, location.longitude,
            config.latitude, config.longitude,
            results
        )
        
        val distance = results[0]
        val wasInside = isInsideGeofence
        isInsideGeofence = distance <= config.radiusMeters
        
        if (isInsideGeofence && !wasInside) {
            // Entered geofence - activate focus mode
            activateFocusMode(config)
        } else if (!isInsideGeofence && wasInside) {
            // Exited geofence - deactivate focus mode  
            deactivateFocusMode()
        }
    }
    
    private fun activateFocusMode(config: com.doomscrolling.app.models.FocusGpsConfig) {
        // Send broadcast to AppLockService to lock apps
        val intent = Intent("com.doomscrolling.app.action.ACTIVATE_FOCUS").apply {
            putExtra("lockedPackages", config.lockedPackages.toTypedArray())
        }
        sendBroadcast(intent)
    }
    
    private fun deactivateFocusMode() {
        val intent = Intent("com.doomscrolling.app.action.DEACTIVATE_FOCUS")
        sendBroadcast(intent)
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(
            object : LocationCallback() {}
        )
    }
}
