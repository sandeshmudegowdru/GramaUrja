package com.gramaurja.app.ui.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.gramaurja.app.GramaUrjaApplication
import com.gramaurja.app.R
import com.gramaurja.app.databinding.FragmentSplashBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class SplashFragment : Fragment() {
    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SplashViewModel by viewModels {
        (requireActivity().application as GramaUrjaApplication).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.destinations
            .onEach { destination ->
                when (destination) {
                    SplashDestination.Login ->
                        findNavController().navigate(
                            R.id.action_splash_to_login,
                        )
                    SplashDestination.Main ->
                        findNavController().navigate(
                            R.id.action_splash_to_main,
                        )
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.startRouting()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
