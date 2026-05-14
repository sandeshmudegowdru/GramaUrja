package com.gramaurja.app.ui.profile

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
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
import com.gramaurja.app.data.model.UserProfile
import com.gramaurja.app.databinding.FragmentProfileBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        (requireActivity().application as GramaUrjaApplication).viewModelFactory
    }

    private var latestProfile: UserProfile? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding.switchVoice.setOnCheckedChangeListener(null)
        binding.switchVoice.isChecked = viewModel.preferences.voiceAlertsEnabled
        binding.switchVoice.setOnCheckedChangeListener { _, checked ->
            viewModel.refreshVoicePreference(checked)
        }

        binding.buttonOpenLocaleSettings.setOnClickListener {
            openLocaleSettings()
        }

        binding.buttonAdmin.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_admin)
        }

        binding.buttonSave.setOnClickListener {
            val baseline = latestProfile ?: return@setOnClickListener
            binding.progress.isVisible = true
            val zoneInput = binding.inputZone.text?.toString().orEmpty().trim()
            viewModel.saveProfile(
                name = binding.inputName.text?.toString().orEmpty(),
                phone = binding.inputPhone.text?.toString().orEmpty(),
                village = binding.inputVillage.text?.toString().orEmpty(),
                zoneId = zoneInput,
                zoneName = zoneInput.ifBlank { baseline.zoneName },
                isAdmin = baseline.admin,
            )
        }

        binding.buttonLogout.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(R.id.action_profile_to_login)
        }

        viewModel.events
            .onEach { event ->
                binding.progress.isVisible = false
                when (event) {
                    ProfileEvent.Saved ->
                        Snackbar.make(binding.root, R.string.save_profile, Snackbar.LENGTH_SHORT).show()
                    is ProfileEvent.Error ->
                        Snackbar.make(binding.root, event.message, Snackbar.LENGTH_LONG).show()
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profile.collect { profile ->
                    latestProfile = profile
                    if (profile == null) {
                        return@collect
                    }

                    if (binding.inputName.text?.toString() != profile.name) {
                        binding.inputName.setText(profile.name)
                    }
                    if (binding.inputPhone.text?.toString() != profile.phone) {
                        binding.inputPhone.setText(profile.phone)
                    }
                    if (binding.inputVillage.text?.toString() != profile.village) {
                        binding.inputVillage.setText(profile.village)
                    }
                    if (binding.inputZone.text?.toString() != profile.zoneId) {
                        binding.inputZone.setText(profile.zoneId)
                    }

                    binding.buttonAdmin.isVisible = profile.admin
                }
            }
        }
    }

    private fun openLocaleSettings() {
        val intent =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                    data = "package:${requireContext().packageName}".toUri()
                }
            } else {
                Intent(Settings.ACTION_LOCALE_SETTINGS)
            }

        runCatching {
            startActivity(intent)
        }.onFailure {
            Snackbar.make(binding.root, R.string.error_generic, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
