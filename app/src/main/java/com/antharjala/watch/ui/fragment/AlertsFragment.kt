package com.antharjala.watch.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.antharjala.watch.R
import com.antharjala.watch.databinding.FragmentAlertsBinding
import com.antharjala.watch.ui.adapter.AlertsAdapter
import com.antharjala.watch.ui.viewmodel.AlertsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AlertsFragment : Fragment() {

    private lateinit var binding: FragmentAlertsBinding
    private val viewModel: AlertsViewModel by viewModels()
    private lateinit var adapter: AlertsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAlertsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AlertsAdapter()
        binding.rvAlerts.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@AlertsFragment.adapter
        }

        viewModel.alerts.observe(viewLifecycleOwner) { alerts ->
            if (alerts.isEmpty()) {
                binding.rvAlerts.visibility = View.GONE
                binding.emptyState.visibility = View.VISIBLE
            } else {
                binding.rvAlerts.visibility = View.VISIBLE
                binding.emptyState.visibility = View.GONE
                adapter.submitList(alerts)
            }
        }
    }
}
