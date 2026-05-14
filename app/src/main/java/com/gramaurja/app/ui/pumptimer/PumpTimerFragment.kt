package com.gramaurja.app.ui.pumptimer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.gramaurja.app.GramaUrjaApplication
import com.gramaurja.app.R
import com.gramaurja.app.databinding.FragmentPumpTimerBinding
import com.gramaurja.app.util.PumpCalculator
import kotlinx.coroutines.launch

class PumpTimerFragment : Fragment() {
    private var _binding: FragmentPumpTimerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PumpTimerViewModel by viewModels {
        (requireActivity().application as GramaUrjaApplication).viewModelFactory
    }

    private val crops = PumpCalculator.Crop.values()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPumpTimerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        val labels =
            crops.map { crop ->
                when (crop) {
                    PumpCalculator.Crop.Paddy -> getString(R.string.crop_paddy)
                    PumpCalculator.Crop.SUGARCANE -> getString(R.string.crop_sugarcane)
                    PumpCalculator.Crop.COCONUT -> getString(R.string.crop_coconut)
                    PumpCalculator.Crop.TOMATO -> getString(R.string.crop_tomato)
                }
            }

        binding.spinnerCrop.adapter =
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                labels,
            )

        binding.buttonCalculate.setOnClickListener {
            val acres =
                binding.inputAcres.text
                    ?.toString()
                    ?.toDoubleOrNull()
            val hp =
                binding.inputHp.text
                    ?.toString()
                    ?.toDoubleOrNull()

            if (acres == null || hp == null) {
                Snackbar.make(binding.root, R.string.error_generic, Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val crop = crops[binding.spinnerCrop.selectedItemPosition]
            viewModel.calculate(crop, acres, hp)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recommendedMinutes.collect { minutes ->
                    binding.textResult.text =
                        if (minutes == null) {
                            "—"
                        } else {
                            getString(R.string.minutes_format, minutes)
                        }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
