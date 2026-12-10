package com.example.ringapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ScheduleFragment : Fragment() {

    private lateinit var repository: CronogramRepository
    private lateinit var adapter: CronogramAdapter
    private lateinit var tvSubtitle: TextView
    private lateinit var banner: View
    private lateinit var tvBanner: TextView
    private lateinit var tvEmpty: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_schedule, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = CronogramRepository(requireContext())
        tvSubtitle = view.findViewById(R.id.tvSubtitulo)
        banner = view.findViewById(R.id.banner)
        tvBanner = view.findViewById(R.id.tvBanner)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        adapter = CronogramAdapter(
            onToggle = { item, checked ->
                repository.save(item.copy(active = checked))
                ScheduleEngine.sync(requireContext())
                load()
            },
            onEdit = { item ->
                findNavController().navigate(
                    R.id.setCronogramFragment,
                    bundleOf(setCronogram.ARG_ID to item.id)
                )
            },
            onDelete = { item -> confirmDelete(item) }
        )
        view.findViewById<RecyclerView>(R.id.rvSchedules).adapter = adapter

        view.findViewById<View>(R.id.fabAdd).setOnClickListener {
            findNavController().navigate(R.id.setCronogramFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        val list = repository.getAll()
        adapter.submitList(list)

        tvEmpty.isVisible = list.isEmpty()

        val activeCount = list.count { it.active }
        tvSubtitle.text = if (activeCount == 1) "1 activo" else "$activeCount activos"

        val end = silenceEndNow(list)
        banner.isVisible = end != null
        if (end != null) tvBanner.text = "Silencio activo hasta las ${formatTime(end)}"
    }

    private fun confirmDelete(item: Cronogram) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar cronograma")
            .setMessage("¿Eliminar \"${item.name}\"? Esta acción no se puede deshacer.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                repository.delete(item.id)
                ScheduleEngine.sync(requireContext())
                load()
            }
            .show()
    }
}