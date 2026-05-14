package com.gramaurja.app.ui.dashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.gramaurja.app.GramaUrjaApplication
import com.gramaurja.app.R
import com.gramaurja.app.databinding.FragmentAnalyticsBinding
import kotlinx.coroutines.launch

class AnalyticsFragment : Fragment() {
    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AnalyticsViewModel by viewModels {
        (requireActivity().application as GramaUrjaApplication).viewModelFactory
    }

    private val percentFormatter =
        object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String =
                "${(value * 100f).toInt()}%"
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        styleChart()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.weeklySeries.collect { points ->
                    renderChart(points)
                }
            }
        }
    }

    private fun styleChart() {
        binding.chartOnRatio.description.isEnabled = false
        binding.chartOnRatio.legend.isEnabled = false
        binding.chartOnRatio.setTouchEnabled(true)
        binding.chartOnRatio.setScaleEnabled(false)
        binding.chartOnRatio.axisRight.isEnabled = false

        binding.chartOnRatio.axisLeft.axisMinimum = 0f
        binding.chartOnRatio.axisLeft.axisMaximum = 1f
        binding.chartOnRatio.axisLeft.setLabelCount(5, true)
        binding.chartOnRatio.axisLeft.valueFormatter = percentFormatter

        binding.chartOnRatio.xAxis.position = XAxis.XAxisPosition.BOTTOM
        binding.chartOnRatio.xAxis.setDrawGridLines(false)
        binding.chartOnRatio.xAxis.granularity = 1f
    }

    private fun renderChart(points: List<AnalyticsPoint>) {
        if (points.isEmpty()) {
            binding.chartOnRatio.clear()
            binding.chartOnRatio.invalidate()
            return
        }

        val entries =
            points.mapIndexed { index, point ->
                Entry(index.toFloat(), point.onRatio)
            }

        val labelColor = ContextCompat.getColor(requireContext(), R.color.md_theme_primary)
        val dataSet =
            LineDataSet(entries, getString(R.string.analytics_title)).apply {
                color = labelColor
                setCircleColor(labelColor)
                lineWidth = 3f
                circleRadius = 4f
                valueTextSize = 10f
                valueTextColor = labelColor
                setDrawFilled(true)
                fillColor =
                    Color.argb(
                        80,
                        Color.red(labelColor),
                        Color.green(labelColor),
                        Color.blue(labelColor),
                    )
                mode = LineDataSet.Mode.CUBIC_BEZIER
                valueFormatter = percentFormatter
            }

        binding.chartOnRatio.xAxis.valueFormatter =
            IndexAxisValueFormatter(points.map { it.label })
        binding.chartOnRatio.data = LineData(dataSet)
        binding.chartOnRatio.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
