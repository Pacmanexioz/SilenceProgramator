package com.example.ringapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController

class setCronogram : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_set_cronogram, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.btnClose).setOnClickListener {
            findNavController().navigate(R.id.scheduleLayout)
        }
        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            findNavController().navigate(R.id.scheduleLayout)
        }
        view.findViewById<View>(R.id.btnSave).setOnClickListener {
            findNavController().navigate(R.id.scheduleLayout)
        }
    }
}