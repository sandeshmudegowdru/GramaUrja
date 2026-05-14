package com.gramaurja.app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.gramaurja.app.GramaUrjaApplication
import com.gramaurja.app.R
import com.gramaurja.app.databinding.FragmentRegisterBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegisterViewModel by viewModels {
        (requireActivity().application as GramaUrjaApplication).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.events
            .onEach { event ->
                binding.progress.visibility = View.GONE
                when (event) {
                    RegisterEvent.Success ->
                        findNavController().navigate(
                            R.id.action_register_to_main,
                        )
                    is RegisterEvent.Error ->
                        Snackbar.make(binding.root, event.message, Snackbar.LENGTH_LONG).show()
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        binding.buttonRegister.setOnClickListener {
            binding.progress.visibility = View.VISIBLE
            viewModel.register(
                name = binding.inputName.text?.toString().orEmpty(),
                phone = binding.inputPhone.text?.toString().orEmpty(),
                village = binding.inputVillage.text?.toString().orEmpty(),
                zoneId = binding.inputZone.text?.toString().orEmpty(),
                email = binding.inputEmail.text?.toString().orEmpty(),
                password = binding.inputPassword.text?.toString().orEmpty(),
            )
        }

        binding.linkLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
