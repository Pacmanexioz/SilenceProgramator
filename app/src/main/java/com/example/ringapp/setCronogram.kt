package com.example.ringapp

import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.util.Locale

class setCronogram : Fragment() {
      // = = = = = = = = = //
     // Private variables //
    // = = = = = = = = = //

    private lateinit var etName: EditText
    private lateinit var weekDays: WeekDaysView
    private lateinit var chipWorkDays: TextView
    private lateinit var chipAllDays: TextView
    private lateinit var tvStartTime: TextView
    private lateinit var tvEndTime: TextView
    private lateinit var tvSummary: TextView
    private lateinit var switchActive: SwitchCompat
    private  var startMinutes = 0 * 60
    private var endMinutes = 12 * 60

    private var editingId = NEW_ID

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_set_cronogram, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etName = view.findViewById(R.id.etName)
        weekDays = view.findViewById(R.id.weekDays)
        chipWorkDays = view.findViewById(R.id.chipWorkdays)
        chipAllDays = view.findViewById(R.id.chipAll)
        tvStartTime = view.findViewById(R.id.tvStartTime)
        tvEndTime = view.findViewById(R.id.tvEndTime)
        tvSummary = view.findViewById(R.id.tvSummary)
        switchActive = view.findViewById(R.id.switchActive)

        val id = arguments?.getLong(ARG_ID, NEW_ID) ?: NEW_ID
        val existing = if (id != NEW_ID) {
            CronogramRepository(requireContext()).getAll().firstOrNull { it.id == id }
        } else null

        if (existing != null) {
            editingId = existing.id
            etName.setText(existing.name)
            weekDays.selectedDays = existing.days
            startMinutes = existing.startMinutes
            endMinutes = existing.endMinutes
            switchActive.isChecked = existing.active
            view.findViewById<TextView>(R.id.tvFormTitle).text = "Editar cronograma"
        } else {
            weekDays.selectedDays = WORKDAYS
        }
        weekDays.onDaysChanged = { refresh() }

        chipWorkDays.setOnClickListener {
            weekDays.selectedDays = WORKDAYS; refresh()
        }
        chipAllDays.setOnClickListener {
            weekDays.selectedDays = ALL_DAYS; refresh()
        }
        tvStartTime.setOnClickListener {
            pickTime("Silencio desde", startMinutes) {startMinutes = it; refresh() }
        }
        tvEndTime.setOnClickListener {
            pickTime("Hasta", endMinutes) {endMinutes = it; refresh()}
        }


        view.findViewById<View>(R.id.btnClose).setOnClickListener {
            goBack()
        }
        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            goBack()
        }
        view.findViewById<View>(R.id.btnSave).setOnClickListener {
            save()
        }
        refresh()
    }
      // = = = = = = = = = //
     // Private Functions //
    // = = = = = = = = = //
    private fun save(){
        val name = etName.text.toString().trim()
        val days = weekDays.selectedDays
        if (name.isEmpty()){
            etName.error = "Escribe un nombre"
            return
        }
        if (days.isEmpty()){
            Toast.makeText(context, "Elige al menos un día", Toast.LENGTH_SHORT).show()
            return
        }
        if (startMinutes == endMinutes){
            Toast.makeText(context, "La hora de inicio no puede ser igual a la hora de finalización", Toast.LENGTH_SHORT).show()
            return
        }
        CronogramRepository(requireContext()).save(
            Cronogram (
                id = if (editingId == NEW_ID) System.currentTimeMillis() else editingId,
                name = name,
                days = days,
                startMinutes = startMinutes,
                endMinutes = endMinutes,
                active = switchActive.isChecked
            )
        )
          ScheduleEngine.sync(requireContext())

          val nm = requireContext().getSystemService(NotificationManager::class.java)
          if (!nm.isNotificationPolicyAccessGranted) {
              Toast.makeText(context, "Activa el acceso a No molestar para que RingApp pueda silenciar el teléfono", Toast.LENGTH_SHORT).show()
              startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
          }
        goBack()
    }
    private fun pickTime(
        title: String,
        currentMinutes: Int,
        onPicked: (Int) -> Unit
        ){
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .setHour(currentMinutes / 60)
            .setMinute(currentMinutes % 60)
            .setTitleText(title)
            .build()
        picker.addOnPositiveButtonClickListener {
            onPicked(picker.hour * 60 + picker.minute)
        }
        picker.show(childFragmentManager, "timerPicker")
    }
    private fun refresh(){
        val days = weekDays.selectedDays
        chipWorkDays.isSelected = days == WORKDAYS
        chipAllDays.isSelected = days == ALL_DAYS
        tvStartTime.text = formatTime(startMinutes)
        tvEndTime.text = formatTime(endMinutes)
        tvSummary.text = buildSummary(days)
    }
    private fun buildSummary(days: Set<Int>): String {
        if (days.isEmpty()) return "Elige al menos un día para programar el silencio."
        if (startMinutes == endMinutes) return "La hora de inicio y la de fin no pueden ser iguales."

        val range = "de ${formatTime(startMinutes)} a ${formatTime(endMinutes)}" +
                if (endMinutes < startMinutes) " del día siguiente" else ""

        return "${daysPhrase(days)}, $range el teléfono estará en silencio. " +
                "Fuera de ese horario vuelve a modo normal."
    }
    private fun daysPhrase(days: Set<Int>): String = when(days){
        ALL_DAYS -> "Todos los días"
        WORKDAYS -> "De lunes a viernes"
        else -> {
            val names = days.sorted().map { DAY_NAMES[it - 1] }
            val list = if (names.size == 1) names[0]
            else names.dropLast(1).joinToString(", ") + " y " + names.last()
            "Los $list"
        }
    }
    private fun goBack() {
        findNavController().navigateUp()
    }
    companion object {
        private val WORKDAYS = setOf(1, 2, 3, 4, 5)
        private val ALL_DAYS = (1..7).toSet()
        private val DAY_NAMES = listOf(
            "lunes", "martes", "miércoles", "jueves", "viernes", "sábados", "domingos"
        )
        const val ARG_ID = "cronogramId"
        private const val NEW_ID = -1L
        }
}
