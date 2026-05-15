package com.antharjala.watch.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.antharjala.watch.databinding.ItemRechargeMethodBinding
import com.antharjala.watch.ui.fragment.RechargeMethodItem

class RechargeMethodsAdapter :
    ListAdapter<RechargeMethodItem, RechargeMethodsAdapter.MethodViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MethodViewHolder {
        return MethodViewHolder(
            ItemRechargeMethodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: MethodViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MethodViewHolder(private val binding: ItemRechargeMethodBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RechargeMethodItem) {
            binding.apply {
                txtMethodTitle.text = item.title
                txtSoilType.text = "Soil: ${item.soilType}"
                txtMethodDetail.text = item.detail
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<RechargeMethodItem>() {
        override fun areItemsTheSame(oldItem: RechargeMethodItem, newItem: RechargeMethodItem) =
            oldItem.title == newItem.title

        override fun areContentsTheSame(oldItem: RechargeMethodItem, newItem: RechargeMethodItem) =
            oldItem == newItem
    }
}
