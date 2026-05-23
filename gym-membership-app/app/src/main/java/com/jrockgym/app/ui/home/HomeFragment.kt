package com.jrockgym.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.jrockgym.app.R
import com.jrockgym.app.databinding.FragmentHomeBinding
import com.jrockgym.app.ui.checkin.CheckInHistoryAdapter

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: CheckInHistoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CheckInHistoryAdapter()
        binding.rvRecentCheckIns.adapter = adapter

        viewModel.activeMemberCount.observe(viewLifecycleOwner) {
            binding.tvActiveMemberCount.text = it?.toString() ?: "0"
        }
        viewModel.todayVisitorCount.observe(viewLifecycleOwner) {
            binding.tvTodayVisitors.text = it?.toString() ?: "0"
        }
        viewModel.currentlyInsideCount.observe(viewLifecycleOwner) {
            binding.tvInsideCount.text = it?.toString() ?: "0"
        }
        viewModel.recentCheckIns.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }

        binding.btnCheckIn.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_checkInFragment)
        }
        binding.btnMembers.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_membersFragment)
        }
        binding.btnFaceRecog.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_faceRecognitionFragment)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
