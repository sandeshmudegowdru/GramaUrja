package com.gramaurja.app.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.gramaurja.app.GramaUrjaApplication
import com.gramaurja.app.R
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.data.model.PowerStatus
import com.gramaurja.app.data.model.UserProfile
import com.gramaurja.app.databinding.FragmentDashboardBinding
import com.gramaurja.app.ui.MainActivity
import com.gramaurja.app.util.ConnectivityProbe
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels {
        (requireActivity().application as GramaUrjaApplication).viewModelFactory
    }

    private val timeFormatter =
        SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())

    private var lastRenderedStatus: PowerState? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            Snackbar.make(binding.root, R.string.loading, Snackbar.LENGTH_SHORT).show()
        }

        binding.buttonPowerOn.setOnClickListener {
            viewModel.submitPower(PowerState.ON)
        }
        binding.buttonPowerOff.setOnClickListener {
            viewModel.submitPower(PowerState.OFF)
        }

        binding.buttonOpenTimer.setOnClickListener {
            (activity as MainActivity).selectBottomNavigation(R.id.pumpTimerFragment)
        }
        binding.buttonOpenHistory.setOnClickListener {
            (activity as MainActivity).selectBottomNavigation(R.id.historyFragment)
        }
        binding.buttonAnalytics.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_analytics)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.power.collect { status ->
                        renderPower(status)
                    }
                }
                launch {
                    viewModel.profile.collect { profile ->
                        renderProfileHints(profile)
                    }
                }
                launch {
                    viewModel.busy.collect { busy ->
                        binding.progress.isVisible = busy
                    }
                }
                launch {
                    viewModel.errors.collect { message ->
                        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.offlineBanner.isVisible = !ConnectivityProbe.isOnline(requireContext())
    }

    private fun renderProfileHints(profile: UserProfile?) {
        if (profile?.zoneId.isNullOrBlank()) {
            binding.textZone.text = getString(R.string.zone_hint)
        }
    }

    private fun renderPower(status: PowerStatus?) {
        if (status == null) {
            binding.textStatusLabel.text = getString(R.string.power_unknown)
            binding.statusIndicator.setBackgroundResource(R.drawable.shape_status_unknown)
            binding.textLastUpdated.text = getString(R.string.last_updated) + ": —"
            binding.textUpdatedBy.text = getString(R.string.updated_by) + ": —"
            return
        }

        val zoneLabel =
            status.zoneDisplayName?.takeIf { it.isNotBlank() }
                ?: status.zoneId.ifBlank { getString(R.string.power_unknown) }
        binding.textZone.text = "${getString(R.string.zone_label)}: $zoneLabel"

        when (status.status) {
            PowerState.ON -> {
                binding.textStatusLabel.text = getString(R.string.power_on)
                binding.statusIndicator.setBackgroundResource(R.drawable.shape_status_on)
            }
            PowerState.OFF -> {
                binding.textStatusLabel.text = getString(R.string.power_off)
                binding.statusIndicator.setBackgroundResource(R.drawable.shape_status_off)
            }
            PowerState.UNKNOWN -> {
                binding.textStatusLabel.text = getString(R.string.power_unknown)
                binding.statusIndicator.setBackgroundResource(R.drawable.shape_status_unknown)
            }
        }

        if (status.timestampMillis > 0L) {
            binding.textLastUpdated.text =
                "${getString(R.string.last_updated)}: ${timeFormatter.format(Date(status.timestampMillis))}"
        } else {
            binding.textLastUpdated.text = "${getString(R.string.last_updated)}: —"
        }

        binding.textUpdatedBy.text =
            "${getString(R.string.updated_by)}: ${status.updatedBy.ifBlank { "—" }}"

        if (lastRenderedStatus != null && lastRenderedStatus != status.status) {
            binding.statusIndicator.animate().scaleX(1.12f).scaleY(1.12f).setDuration(220).withEndAction {
                binding.statusIndicator.animate().scaleX(1f).scaleY(1f).setDuration(220).start()
            }.start()
        }
        lastRenderedStatus = status.status
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
