package com.example.ringapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class SilenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ScheduleEngine.sync(context)
    }
}