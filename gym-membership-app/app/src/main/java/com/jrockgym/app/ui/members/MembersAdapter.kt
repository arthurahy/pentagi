package com.jrockgym.app.ui.members

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jrockgym.app.R
import com.jrockgym.app.data.database.entity.Member
import com.jrockgym.app.databinding.ItemMemberBinding
import com.jrockgym.app.util.DateUtils
import com.jrockgym.app.util.MembershipType

class MembersAdapter(
    private val onItemClick: (Member) -> Unit,
    private val onEditClick: (Member) -> Unit
) : ListAdapter<Member, MembersAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemMemberBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(member: Member) {
            binding.tvMemberName.text = member.fullName
            binding.tvMemberCode.text = member.memberCode
            binding.tvMembershipType.text = MembershipType.getDisplayName(member.membershipType)
            binding.tvPhone.text = member.phoneNumber

            val daysLeft = if (member.membershipEndDate > 0)
                DateUtils.daysUntil(member.membershipEndDate) else -1L

            when {
                member.membershipType == MembershipType.PER_VISIT -> {
                    binding.tvExpiry.text = "Per Datang"
                    binding.tvExpiry.setTextColor(ContextCompat.getColor(binding.root.context, R.color.accent_yellow))
                }
                daysLeft < 0 -> {
                    binding.tvExpiry.text = "Kadaluarsa ${DateUtils.formatDate(member.membershipEndDate)}"
                    binding.tvExpiry.setTextColor(ContextCompat.getColor(binding.root.context, R.color.danger_red))
                }
                daysLeft <= 7 -> {
                    binding.tvExpiry.text = "Berakhir $daysLeft hari lagi"
                    binding.tvExpiry.setTextColor(ContextCompat.getColor(binding.root.context, R.color.warning_orange))
                }
                else -> {
                    binding.tvExpiry.text = "s/d ${DateUtils.formatDate(member.membershipEndDate)}"
                    binding.tvExpiry.setTextColor(ContextCompat.getColor(binding.root.context, R.color.success_green))
                }
            }

            val initials = member.fullName.split(" ")
                .take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
            binding.tvInitials.text = initials

            binding.root.setOnClickListener { onItemClick(member) }
            binding.btnEdit.setOnClickListener { onEditClick(member) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<Member>() {
            override fun areItemsTheSame(a: Member, b: Member) = a.id == b.id
            override fun areContentsTheSame(a: Member, b: Member) = a == b
        }
    }
}
