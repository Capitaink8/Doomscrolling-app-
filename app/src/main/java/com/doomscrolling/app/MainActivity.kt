package com.doomscrolling.app

import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.doomscrolling.app.database.AppDatabase
import com.doomscrolling.app.models.AppMode
import com.doomscrolling.app.models.NfcTag
import com.doomscrolling.app.nfc.NfcManager
import com.doomscrolling.app.modes.ModeManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {
    private lateinit var nfcManager: NfcManager
    private lateinit var modeManager: ModeManager
    private lateinit var database: AppDatabase
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        nfcManager = NfcManager(this)
        modeManager = ModeManager(this)
        database = AppDatabase.getInstance(this)
        
        setupUI()
        checkNfcStatus()
    }
    
    private fun setupUI() {
        // Mode status
        val tvModeStatus = findViewById<TextView>(R.id.tv_mode_status)
        tvModeStatus.text = "Mode actuel : ${modeManager.currentMode}"
        
        // NFC status
        val tvNfcStatus = findViewById<TextView>(R.id.tv_nfc_status)
        tvNfcStatus.text = if (nfcManager.isNfcAvailable) {
            if (nfcManager.isNfcEnabled) "NFC : Activé" else "NFC : Désactivé"
        } else {
            "NFC : Non disponible"
        }
        
        // Buttons
        findViewById<Button>(R.id.btn_program_nfc).setOnClickListener {
            startActivity(Intent(this, NfcProgrammingActivity::class.java))
        }
        
        findViewById<Button>(R.id.btn_select_mode).setOnClickListener {
            startActivity(Intent(this, ModeSelectionActivity::class.java))
        }
        
        findViewById<Button>(R.id.btn_enable_nfc).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
        }
        
        findViewById<Button>(R.id.btn_disable_mode).setOnClickListener {
            modeManager.disable()
            tvModeStatus.text = "Mode actuel : DISABLED"
            Toast.makeText(this, "Mode désactivé", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun checkNfcStatus() {
        if (!nfcManager.isNfcAvailable) {
            Toast.makeText(this, "NFC non supporté sur cet appareil", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onResume() {
        super.onResume()
        nfcManager.enableForegroundDispatch()
        
        // Update UI
        findViewById<TextView>(R.id.tv_mode_status).text = 
            "Mode actuel : ${modeManager.currentMode}"
    }
    
    override fun onPause() {
        super.onPause()
        nfcManager.disableForegroundDispatch()
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        
        if (NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action) {
            val tag: Tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)!!
            val nfcTag = nfcManager.readTag(tag)
            
            if (nfcTag != null) {
                lifecycleScope.launch {
                    // Apply the mode from the NFC tag
                    applyNfcTagMode(nfcTag)
                }
            }
        }
    }
    
    private suspend fun applyNfcTagMode(nfcTag: NfcTag) {
        when (nfcTag.mode) {
            AppMode.APP_LOCK -> {
                val config = org.json.JSONObject(nfcTag.configJson)
                val lockedPackages = config.getJSONArray("lockedPackages").let { arr ->
                    List(arr.length()) { arr.getString(it) }
                }
                modeManager.setAppLockConfig(
                    com.doomscrolling.app.models.AppLockConfig(lockedPackages)
                )
            }
            AppMode.FOCUS_GPS -> {
                val config = org.json.JSONObject(nfcTag.configJson)
                modeManager.setFocusGpsConfig(
                    com.doomscrolling.app.models.FocusGpsConfig(
                        latitude = config.getDouble("latitude"),
                        longitude = config.getDouble("longitude"),
                        radiusMeters = config.getDouble("radiusMeters").toFloat(),
                        lockedPackages = config.getJSONArray("lockedPackages").let { arr ->
                            List(arr.length()) { arr.getString(it) }
                        }
                    )
                )
                startService(Intent(this, com.doomscrolling.app.services.FocusGeofenceService::class.java))
            }
            AppMode.SCHEDULE -> {
                val config = org.json.JSONObject(nfcTag.configJson)
                modeManager.setScheduleConfig(
                    com.doomscrolling.app.models.ScheduleConfig(
                        startHour = config.getInt("startHour"),
                        startMinute = config.getInt("startMinute"),
                        endHour = config.getInt("endHour"),
                        endMinute = config.getInt("endMinute"),
                        daysOfWeek = config.getJSONArray("daysOfWeek").let { arr ->
                            List(arr.length()) { arr.getInt(it) }
                        },
                        lockedPackages = config.getJSONArray("lockedPackages").let { arr ->
                            List(arr.length()) { arr.getString(it) }
                        }
                    )
                )
            }
            AppMode.DISABLED -> modeManager.disable()
        }
        
        runOnUiThread {
            Toast.makeText(
                this, 
                "Mode activé : ${nfcTag.mode} - ${nfcTag.name}", 
                Toast.LENGTH_LONG
            ).show()
            findViewById<TextView>(R.id.tv_mode_status).text = 
                "Mode actuel : ${modeManager.currentMode}"
        }
    }
}
