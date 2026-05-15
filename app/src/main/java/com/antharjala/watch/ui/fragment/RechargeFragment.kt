package com.antharjala.watch.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.antharjala.watch.databinding.FragmentRechargeBinding
import com.antharjala.watch.ui.adapter.RechargeMethodsAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RechargeFragment : Fragment() {

    private lateinit var binding: FragmentRechargeBinding
    private lateinit var adapter: RechargeMethodsAdapter

    private val methods = listOf(
        RechargeMethodItem("Recharge Pit", "Sandy", "Capture rooftop runoff and channel to percolation pit."),
        RechargeMethodItem("Percolation Tank", "Clay", "Store monsoon water and allow slow infiltration."),
        RechargeMethodItem("Check Dam", "Rocky", "Reduce runoff speed and improve seepage in streambeds."),
        RechargeMethodItem("Contour Trenching", "Loamy", "Retain rainwater and improve soil moisture across slopes."),
        RechargeMethodItem("Injection Well", "Sandy", "Inject filtered surface water into deep aquifer layers.")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRechargeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RechargeMethodsAdapter()
        binding.rvMethods.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@RechargeFragment.adapter
        }

        adapter.submitList(methods)

        binding.etSearch.setOnQueryTextListener(object : android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val filtered = if (newText.isNullOrEmpty()) {
                    methods
                } else {
                    methods.filter {
                        it.title.contains(newText, ignoreCase = true) ||
                                it.detail.contains(newText, ignoreCase = true)
                    }
                }
                adapter.submitList(filtered)
                return true
            }
        })
    }
}

data class RechargeMethodItem(
    val title: String,
    val soilType: String,
    val detail: String
)
