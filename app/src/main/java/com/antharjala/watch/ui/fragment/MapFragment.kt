package com.antharjala.watch.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.antharjala.watch.R
import com.antharjala.watch.databinding.FragmentMapBinding
import com.antharjala.watch.domain.service.HeatmapManager
import com.antharjala.watch.ui.viewmodel.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MapFragment : Fragment(), OnMapReadyCallback {

    private lateinit var binding: FragmentMapBinding
    private val viewModel: MapViewModel by viewModels()
    private var googleMap: GoogleMap? = null
    
    @Inject
    lateinit var heatmapManager: HeatmapManager

    private val defaultLocation = LatLng(13.0827, 80.2707) // Bangalore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        // Observe entries and update map with heatmap
        viewModel.allEntries.observe(viewLifecycleOwner) { entries ->
            googleMap?.let { map ->
                map.clear()
                
                if (entries.isEmpty()) {
                    Snackbar.make(
                        binding.root,
                        "No borewell data yet. Log some entries first!",
                        Snackbar.LENGTH_SHORT
                    ).show()
                    return@let
                }

                // Add color-coded markers for each borewell
                for (entry in entries) {
                    val markerColor = when (entry.status) {
                        "Safe Zone" -> BitmapDescriptorFactory.HUE_GREEN
                        "Medium Zone" -> BitmapDescriptorFactory.HUE_YELLOW
                        "Critical Zone" -> BitmapDescriptorFactory.HUE_RED
                        else -> BitmapDescriptorFactory.HUE_BLUE
                    }

                    val marker = MarkerOptions()
                        .position(LatLng(entry.latitude, entry.longitude))
                        .title("${entry.soilType} - ${entry.status}")
                        .snippet(buildMarkerSnippet(entry))
                        .icon(BitmapDescriptorFactory.defaultMarker(markerColor))

                    map.addMarker(marker)
                }

                // Update heatmap overlay with water stress visualization
                heatmapManager.updateHeatmap(map, entries)

                // Center map on data cluster
                val centerLocation = if (entries.isNotEmpty()) {
                    LatLng(entries.first().latitude, entries.first().longitude)
                } else {
                    defaultLocation
                }
                
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(centerLocation, 11f)
                )
                
                // Show legend
                updateLegend()
            }
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f))
        map.uiSettings.isZoomControlsEnabled = true
        map.setOnMarkerClickListener { marker ->
            marker.showInfoWindow()
            true
        }
    }

    private fun buildMarkerSnippet(entry: com.antharjala.watch.data.model.BorewellEntry): String {
        return "Depth: ${entry.depth.toInt()}ft\nYield: ${entry.yield.toInt()}L/h\n${entry.alert}"
    }

    private fun updateLegend() {
        // Show legend info if available in binding
        if (::binding.isInitialized) {
            // Add legend display logic here
        }
    }
}
