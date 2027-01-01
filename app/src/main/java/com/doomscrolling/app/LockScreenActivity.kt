package com.doomscrolling.app

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Full-screen overlay shown when a locked app is opened
 */
class LockScreenActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock_screen)
        
        val lockedPackage = intent.getStringExtra("locked_package") ?: "this app"
        
        findViewById<TextView>(R.id.tv_locked_app).text = "Accès bloqué : $lockedPackage"
        
        findViewById<Button>(R.id.btn_unlock).setOnClickListener {
            // Return to home screen
            val homeIntent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                addCategory(android.content.Intent.CATEGORY_HOME)
                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(homeIntent)
            finish()
        }
        
        findViewById<Button>(R.id.btn_dismiss).setOnClickListener {
            finish()
        }
    }
    
    override fun onBackPressed() {
        // Prevent back button from bypassing lock
        val homeIntent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_HOME)
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
    }
}
