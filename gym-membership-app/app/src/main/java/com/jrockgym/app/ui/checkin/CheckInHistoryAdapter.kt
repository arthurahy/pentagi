package com.jrockgym.app.ui.checkin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jrockgym.app.data.database.entity.CheckIn
import com.jrockgym.app.databinding.ItemCheckInBinding
import com.jrockgym.app.util.DateUtils

class CheckInHistoryAdapter(
    private val onCheckOut: ((CheckIn) -> Unit)? = null
) : ListAdapter<CheckIn, CheckInHistoryAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemCheckInBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(checkIn: CheckIn) {
            binding.tvMemberName.text = checkIn.memberName
            binding.tvMemberCode.text = checkIn.memberCode
            binding.tvCheckInTime.text = "Masuk: ${DateUtils.formatTime(checkIn.checkInTime)}"
            if (checkIn.checkOutTime > 0) {
                binding.tvCheckOutTime.text = "Keluar: ${DateUtils.formatTime(checkIn.checkOutTime)}"
                binding.tvDuration.text = DateUtils.formatDuration(checkIn.checkInTime, checkIn.checkOutTime)
                binding.btnCheckOut.visibility = android.view.View.GONE
            } else {
                binding.tvCheckOutTime.text = "Belum check-out"
                binding.tvDuration.text = "Masih di dalam"
                if (onCheckOut != null) {
                    binding.btnCheckOut.visibility = android.view.View.VISIBLE
                    binding.btnCheckOut.setOnClickListener { onCheckOut.invoke(checkIn) }
                } else {
                    binding.btnCheckOut.visibility = android.view.View.GONE
                }
            }
            binding.tvMethod.text = checkIn.method
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemCheckInBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<CheckIn>() {
            override fun areItemsTheSame(a: CheckIn, b: CheckIn) = a.id == b.id
            override fun areContentsTheSame(a: CheckIn, b: CheckIn) = a == b
        }
    }
}
