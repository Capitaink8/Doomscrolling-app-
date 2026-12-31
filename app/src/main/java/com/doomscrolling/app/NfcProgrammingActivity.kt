package com.doomscrolling.app

import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.doomscrolling.app.models.AppMode
import com.doomscrolling.app.models.NfcTag
import com.doomscrolling.app.nfc.NfcManager

/**
 * Activity for programming NFC tags with mode configurations
 */
class NfcProgrammingActivity : AppCompatActivity() {
    private lateinit var nfcManager: NfcManager
    private var selectedMode: AppMode = AppMode.APP_LOCK
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nfc_programming)
        
        nfcManager = NfcManager(this)
        setupUI()
    }
    
    private fun setupUI() {
        val etTagName = findViewById<EditText>(R.id.et_tag_name)
        val rgMode = findViewById<RadioGroup>(R.id.rg_mode)
        val btnWrite = findViewById<Button>(R.id.btn_write_tag)
        
        rgMode.setOnCheckedChangeListener { _, checkedId ->
            selectedMode = when (checkedId) {
                R.id.rb_app_lock -> AppMode.APP_LOCK
                R.id.rb_focus_gps -> AppMode.FOCUS_GPS
                R.id.rb_schedule -> AppMode.SCHEDULE
                else -> AppMode.APP_LOCK
            }
        }
        
        btnWrite.setOnClickListener {
            val tagName = etTagName.text.toString()
            if (tagName.isBlank()) {
                Toast.makeText(this, "Entrez un nom pour le tag", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            Toast.makeText(
                this, 
                "Approchez votre tag NFC de l'arrière du téléphone...",
                Toast.LENGTH_LONG
            ).show()
            
            // The actual writing happens in onNewIntent when tag is detected
        }
    }
    
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        
        if (NfcAdapter.ACTION_TAG_DISCOVERED == intent.action || 
            NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action) {
            val tag: Tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)!!
            
            val etTagName = findViewById<EditText>(R.id.et_tag_name)
            val tagName = etTagName.text.toString()
            
            if (tagName.isBlank()) {
                Toast.makeText(this, "Entrez d'abord un nom", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Generate default config based on mode
            val configJson = when (selectedMode) {
                AppMode.APP_LOCK -> """{"lockedPackages":["com.instagram.android","com.zhiliaoapp.musically"],"unlockOnNfcScan":true}"""
                AppMode.FOCUS_GPS -> """{"latitude":48.8566,"longitude":2.3522,"radiusMeters":100.0,"lockedPackages":["com.instagram.android"]}"""
                AppMode.SCHEDULE -> """{"startHour":22,"startMinute":0,"endHour":6,"endMinute":0,"daysOfWeek":[1,2,3,4,5,6,7],"lockedPackages":["com.instagram.android","com.zhiliaoapp.musically"]}"""
                AppMode.DISABLED -> "{}"
            }
            
            val nfcTag = NfcTag(
                tagId = tag.id.joinToString("") { "%02x".format(it) },
                name = tagName,
                mode = selectedMode,
                configJson = configJson
            )
            
            if (nfcManager.writeTag(tag, nfcTag)) {
                Toast.makeText(this, "Tag programmé avec succès !", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Erreur lors de l'écriture du tag", Toast.LENGTH_LONG).show()
            }
        }
    }
}
