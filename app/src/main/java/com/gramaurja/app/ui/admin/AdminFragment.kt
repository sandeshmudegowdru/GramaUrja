package com.gramaurja.app.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.gramaurja.app.GramaUrjaApplication
import com.gramaurja.app.R
import com.gramaurja.app.data.local.entity.PowerHistoryEntity
import com.gramaurja.app.databinding.FragmentAdminBinding
import com.gramaurja.app.ui.history.HistoryAdapter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class AdminFragment : Fragment() {
    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by viewModels {
        (requireActivity().application as GramaUrjaApplication).viewModelFactory
    }

    private val adapter =
        HistoryAdapter { entry ->
            confirmDelete(entry)
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerAdminHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerAdminHistory.adapter = adapter

        binding.buttonAddZone.setOnClickListener {
            binding.progress.visibility = View.VISIBLE
            viewModel.addZone(
                zoneId = binding.inputZoneId.text?.toString().orEmpty(),
                displayName = binding.inputZoneName.text?.toString().orEmpty(),
            )
        }

        viewModel.events
            .onEach { event ->
                binding.progress.visibility = View.GONE
                when (event) {
                    AdminEvent.ZoneAdded ->
                        Snackbar.make(binding.root, R.string.admin_add_zone, Snackbar.LENGTH_SHORT).show()
                    AdminEvent.EntryDeleted ->
                        Snackbar.make(binding.root, R.string.delete_entry, Snackbar.LENGTH_SHORT).show()
                    is AdminEvent.Error ->
                        Snackbar.make(binding.root, event.message, Snackbar.LENGTH_LONG).show()
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.summary.collect { summary ->
                        if (summary != null) {
                            binding.textReportSummary.text =
                                getString(
                                    R.string.admin_report_summary,
                                    summary.zoneCount,
                                    summary.historyEntryCount,
                                )
                        }
                    }
                }
                launch {
                    viewModel.recentEntries.collect { rows ->
                        adapter.submitList(rows)
                    }
                }
            }
        }
    }

    private fun confirmDelete(entry: PowerHistoryEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_entry)
            .setMessage(entry.updatedBy + " • " + entry.zoneId)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.delete_entry) { _, _ ->
                binding.progress.visibility = View.VISIBLE
                viewModel.deleteEntry(entry)
            }.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
