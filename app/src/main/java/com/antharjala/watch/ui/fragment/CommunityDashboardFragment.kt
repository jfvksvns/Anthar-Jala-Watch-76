package com.antharjala.watch.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.antharjala.watch.R
import com.antharjala.watch.databinding.FragmentCommunityDashboardBinding
import com.antharjala.watch.domain.service.AdvancedAiInsightEngine
import com.antharjala.watch.domain.service.HeatmapManager
import com.antharjala.watch.ui.viewmodel.CommunityDashboardViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CommunityDashboardFragment : Fragment() {

    private lateinit var binding: FragmentCommunityDashboardBinding
    private val viewModel: CommunityDashboardViewModel by viewModels()
    
    @Inject
    lateinit var insightEngine: AdvancedAiInsightEngine
    
    @Inject
    lateinit var heatmapManager: HeatmapManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCommunityDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe dashboard data
        viewModel.dashboardData.observe(viewLifecycleOwner) { data ->
            updateDashboard(data)
        }

        // Refresh button
        binding.btnRefresh.setOnClickListener {
            viewModel.loadDashboardData()
        }
    }

    private fun updateDashboard(data: CommunityDashboardViewModel.DashboardData) {
        // Summary cards
        binding.apply {
            // Total monitored borewells
            txtTotalBorewells.text = "${data.totalBorewells}"
            
            // Average depth
            txtAvgDepth.text = "${data.avgDepth.toInt()} ft"
            txtDepthTrend.text = if (data.depthTrend > 0) "↑ Rising" else "↓ Falling"
            txtDepthTrend.setTextColor(
                if (data.depthTrend > 0) 
                    resources.getColor(R.color.zone_critical, null)
                else 
                    resources.getColor(R.color.zone_safe, null)
            )
            
            // Average yield
            txtAvgYield.text = "${data.avgYield.toInt()} L/h"
            
            // Water stress level
            val stressLevel = when {
                data.stressPercentage < 30 -> "Safe"
                data.stressPercentage < 60 -> "Moderate"
                else -> "Critical"
            }
            txtStressLevel.text = stressLevel
            txtStressPercentage.text = "${data.stressPercentage.toInt()}%"
            
            stressProgressBar.progress = data.stressPercentage.toInt()
            stressProgressBar.progressDrawable.setTint(
                when {
                    data.stressPercentage < 30 -> resources.getColor(R.color.zone_safe, null)
                    data.stressPercentage < 60 -> resources.getColor(R.color.zone_medium, null)
                    else -> resources.getColor(R.color.zone_critical, null)
                }
            )
            
            // Sustainability score
            txtSustainabilityScore.text = "${data.sustainabilityScore}/100"
            val advice = insightEngine.generateAdvice(data.sustainabilityScore)
            txtAdvice.text = advice
            
            // Status breakdown
            txtSafeZones.text = "${data.safeZones}"
            txtMediumZones.text = "${data.mediumZones}"
            txtCriticalZones.text = "${data.criticalZones}"
            
            // Seasonal recommendation
            txtSeasonalRecommendation.text = data.seasonalRecommendation
        }
    }
}
