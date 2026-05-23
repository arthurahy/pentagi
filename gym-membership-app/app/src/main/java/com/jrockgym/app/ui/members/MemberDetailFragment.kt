package com.jrockgym.app.ui.members

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jrockgym.app.databinding.FragmentMemberDetailBinding
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.data.repository.MemberRepository
import com.jrockgym.app.data.repository.CheckInRepository
import com.jrockgym.app.ui.checkin.CheckInHistoryAdapter
import com.jrockgym.app.util.*
import kotlinx.coroutines.launch

class MemberDetailFragment : Fragment() {
    private var _binding: FragmentMemberDetailBinding? = null
    private val binding get() = _binding!!
    private val args: MemberDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMemberDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = GymDatabase.getDatabase(requireContext())
        val memberRepo = MemberRepository(db.memberDao())
        val checkInRepo = CheckInRepository(db.checkInDao())
        val adapter = CheckInHistoryAdapter()
        binding.rvHistory.adapter = adapter
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())

        lifecycleScope.launch {
            val member = memberRepo.getMemberById(args.memberId) ?: return@launch
            with(binding) {
                tvMemberName.text = member.fullName
                tvMemberCode.text = member.memberCode
                tvPhone.text = member.phoneNumber
                tvEmail.text = member.email.ifBlank { "-" }
                tvAddress.text = member.address.ifBlank { "-" }
                tvGender.text = if (member.gender == "L") "Laki-laki" else "Perempuan"
                tvDob.text = DateUtils.formatDate(member.dateOfBirth)
                tvMembershipType.text = MembershipType.getDisplayName(member.membershipType)
                tvRegistrationDate.text = DateUtils.formatDate(member.registrationDate)
                tvStartDate.text = DateUtils.formatDate(member.membershipStartDate)
                tvEndDate.text = if (member.membershipEndDate == 0L) "Per Datang" else DateUtils.formatDate(member.membershipEndDate)
                tvRegistrationFee.text = CurrencyUtils.format(member.registrationFee)
                tvMembershipFee.text = CurrencyUtils.format(member.membershipFee)
                tvStatus.text = if (member.isActive) "Aktif" else "Tidak Aktif"
                tvNotes.text = member.notes.ifBlank { "-" }

                val daysLeft = if (member.membershipEndDate > 0) DateUtils.daysUntil(member.membershipEndDate) else -1L
                when {
                    member.membershipType == MembershipType.PER_VISIT -> {
                        tvExpiryStatus.text = "Per Datang"
                        tvExpiryStatus.setTextColor(resources.getColor(com.jrockgym.app.R.color.accent_yellow, null))
                    }
                    daysLeft < 0 -> {
                        tvExpiryStatus.text = "KADALUARSA"
                        tvExpiryStatus.setTextColor(resources.getColor(com.jrockgym.app.R.color.danger_red, null))
                    }
                    daysLeft <= 7 -> {
                        tvExpiryStatus.text = "Berakhir $daysLeft hari lagi"
                        tvExpiryStatus.setTextColor(resources.getColor(com.jrockgym.app.R.color.warning_orange, null))
                    }
                    else -> {
                        tvExpiryStatus.text = "Aktif ($daysLeft hari lagi)"
                        tvExpiryStatus.setTextColor(resources.getColor(com.jrockgym.app.R.color.success_green, null))
                    }
                }

                val checkIns = checkInRepo.getMemberCheckIns(member.id)
                adapter.submitList(checkIns)
                tvVisitCount.text = "Total kunjungan: ${checkIns.size}"

                btnEdit.setOnClickListener {
                    val action = MemberDetailFragmentDirections.actionMemberDetailFragmentToAddEditMemberFragment(member.id)
                    findNavController().navigate(action)
                }

                btnDeactivate.setOnClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Nonaktifkan Member")
                        .setMessage("Nonaktifkan ${member.fullName}?")
                        .setPositiveButton("Ya") { _, _ ->
                            lifecycleScope.launch {
                                memberRepo.deactivateMember(member.id)
                                findNavController().navigateUp()
                            }
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }

                btnBack.setOnClickListener { findNavController().navigateUp() }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
