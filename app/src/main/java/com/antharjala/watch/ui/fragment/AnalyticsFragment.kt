package com.antharjala.watch.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.antharjala.watch.databinding.FragmentAnalyticsBinding
import com.antharjala.watch.ui.viewmodel.AnalyticsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AnalyticsFragment : Fragment() {

    private lateinit var binding: FragmentAnalyticsBinding
    private val viewModel: AnalyticsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.analyticsData.observe(viewLifecycleOwner) { data ->
            binding.apply {
                txtTotalEntries.text = "${data.totalEntries}"
                txtSafeZones.text = "${data.safeZones}"
                txtMediumZones.text = "${data.mediumZones}"
                txtCriticalZones.text = "${data.criticalZones}"
                
                val safePercent = if (data.totalEntries > 0) {
                    (data.safeZones * 100) / data.totalEntries
                } else 0
                txtSafePercent.text = "$safePercent%"
                
                val criticalPercent = if (data.totalEntries > 0) {
                    (data.criticalZones * 100) / data.totalEntries
                } else 0
                txtCriticalPercent.text = "$criticalPercent%"
            }
        }

        binding.btnRefresh.setOnClickListener {
            viewModel.loadAnalytics()
        }
    }
}
