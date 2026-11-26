package com.example.ringapp

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Context.AUDIO_SERVICE
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */


class HomeFragment : Fragment(R.layout.fragment_home) {
    private lateinit var icon: ImageView
    private val ringerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateIcon()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        icon = view.findViewById(R.id.icon)

        view.findViewById<Button>(R.id.on).setOnClickListener {
            toggleMode(AudioManager.RINGER_MODE_SILENT);
        }
        view.findViewById<Button>(R.id.off).setOnClickListener {
            toggleMode(AudioManager.RINGER_MODE_NORMAL);
        }
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            requireContext(),
            ringerReceiver,
            IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        updateIcon()
    }

    override fun onStop() {
        super.onStop()
        requireContext().unregisterReceiver(ringerReceiver)
    }

    private fun updateIcon(){
        val audioManager = requireContext().getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val response = if (audioManager.ringerMode == AudioManager.RINGER_MODE_NORMAL){
            R.drawable.baseline_notifications_active_24
        }
        else{
            R.drawable.baseline_notifications_off_24
        }
        icon.setImageResource(response)
    }
    private fun toggleMode(mode: Int){
        val context = requireContext()
        val notificationManager = context.getSystemService(NotificationManager::class.java);

        if(!notificationManager.isNotificationPolicyAccessGranted){
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            startActivity(intent);
            return
        }
        else{
            val audioManager = context.getSystemService(AUDIO_SERVICE) as AudioManager;
            audioManager.ringerMode = mode
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}