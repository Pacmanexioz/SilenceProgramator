 package com.example.ringapp

import android.app.NotificationManager
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val btnOn = findViewById<Button>(R.id.on)
        val btnOff = findViewById<Button>(R.id.off)

        btnOn.setOnClickListener {
            toggleMode(AudioManager.RINGER_MODE_SILENT);
        };
        btnOff.setOnClickListener {
            toggleMode(AudioManager.RINGER_MODE_NORMAL);
        };
    }
    private fun toggleMode(mode: Int){
        val notificationManager = getSystemService(NotificationManager::class.java);
        if(!notificationManager.isNotificationPolicyAccessGranted){
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            startActivity(intent);
            return
        }
        else{
            val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager;
            audioManager.ringerMode = mode
        }
    }
}