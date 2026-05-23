package com.jrockgym.app.ui.checkin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.jrockgym.app.R
import com.jrockgym.app.data.database.entity.CheckIn
import com.jrockgym.app.databinding.FragmentCheckInBinding

class CheckInFragment : Fragment() {
    private var _binding: FragmentCheckInBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CheckInViewModel by viewModels()
    private lateinit var adapter: CheckInHistoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCheckInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CheckInHistoryAdapter(
            onCheckOut = { checkIn -> viewModel.checkOut(checkIn) }
        )
        binding.rvCheckIns.adapter = adapter

        viewModel.currentlyCheckedIn.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvInsideCount.text = "${list.size} orang di dalam gym"
        }

        viewModel.todayVisitorCount.observe(viewLifecycleOwner) {
            binding.tvTodayCount.text = "Total hari ini: ${it ?: 0}"
        }

        viewModel.searchResult.observe(viewLifecycleOwner) { member ->
            if (member != null) {
                binding.tvFoundMember.text = "Ditemukan: ${member.fullName} (${member.memberCode})"
                binding.tvFoundMember.visibility = View.VISIBLE
                binding.btnConfirmCheckIn.visibility = View.VISIBLE
                binding.btnConfirmCheckIn.setOnClickListener {
                    viewModel.checkIn(member)
                    binding.etSearch.setText("")
                    binding.tvFoundMember.visibility = View.GONE
                    binding.btnConfirmCheckIn.visibility = View.GONE
                }
            } else {
                binding.tvFoundMember.text = "Member tidak ditemukan"
                binding.tvFoundMember.visibility = View.VISIBLE
                binding.btnConfirmCheckIn.visibility = View.GONE
            }
        }

        viewModel.checkInResult.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                viewModel.clearResult()
            }
        }

        binding.btnSearch.setOnClickListener {
            val q = binding.etSearch.text?.toString()?.trim() ?: ""
            if (q.isNotBlank()) viewModel.searchMember(q)
        }

        binding.btnFaceCheckIn.setOnClickListener {
            findNavController().navigate(R.id.action_checkInFragment_to_faceRecognitionFragment)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
