package com.antharjala.watch.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.antharjala.watch.R
import com.antharjala.watch.databinding.FragmentHomeBinding
import com.antharjala.watch.ui.viewmodel.HomeViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private val viewModel: HomeViewModel by viewModels()
    private val soilTypes = listOf("Sandy", "Clay", "Loamy", "Rocky", "Black Soil", "Red Soil", "Laterite")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup soil type dropdown
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, soilTypes)
        binding.spinnerSoilType.setAdapter(adapter)

        // Submit with validation
        binding.btnSubmit.setOnClickListener {
            if (validateForm()) {
                submitEntry()
            }
        }

        // Observe status
        viewModel.latestStatus.observe(viewLifecycleOwner) { status ->
            if (status != null) {
                binding.statusCard.visibility = View.VISIBLE
                binding.txtStatus.text = status.zone
                binding.txtStatusMessage.text = status.message
                binding.statusCard.setBackgroundColor(getStatusColor(status.zone))
                binding.statusCard.alpha = 0f
                binding.statusCard.animate().alpha(1f).setDuration(500).start()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.btnSubmit.isEnabled = !isLoading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true

        val depth = binding.etDepth.text.toString().trim()
        if (depth.isEmpty()) {
            binding.etDepth.error = "Depth required"
            isValid = false
        } else {
            val depthValue = depth.toDoubleOrNull()
            if (depthValue == null || depthValue < 1 || depthValue > 500) {
                binding.etDepth.error = "Valid range: 1-500 feet"
                isValid = false
            }
        }

        val yield = binding.etYield.text.toString().trim()
        if (yield.isEmpty()) {
            binding.etYield.error = "Yield required"
            isValid = false
        } else {
            val yieldValue = yield.toDoubleOrNull()
            if (yieldValue == null || yieldValue < 1 || yieldValue > 400) {
                binding.etYield.error = "Valid range: 1-400 L/h"
                isValid = false
            }
        }

        return isValid
    }

    private fun submitEntry() {
        val depth = binding.etDepth.text.toString().toDouble()
        val yield = binding.etYield.text.toString().toDouble()
        val soilType = binding.spinnerSoilType.selectedItem?.toString() ?: "Sandy"
        
        // Default Bangalore location
        val lat = 13.0827
        val lng = 80.2707

        viewModel.submitBorewellEntry(depth, yield, soilType, lat, lng)
        clearForm()
    }

    private fun clearForm() {
        binding.etDepth.text.clear()
        binding.etYield.text.clear()
    }

    private fun getStatusColor(zone: String): Int {
        return when (zone) {
            "Safe Zone" -> resources.getColor(R.color.zone_safe, null)
            "Medium Zone" -> resources.getColor(R.color.zone_medium, null)
            "Critical Zone" -> resources.getColor(R.color.zone_critical, null)
            else -> resources.getColor(R.color.zone_safe, null)
        }
    }
}
