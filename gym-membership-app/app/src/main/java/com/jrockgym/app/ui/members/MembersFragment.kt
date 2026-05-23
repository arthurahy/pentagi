package com.jrockgym.app.ui.members

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.jrockgym.app.R
import com.jrockgym.app.databinding.FragmentMembersBinding
import com.jrockgym.app.data.database.entity.Member

class MembersFragment : Fragment() {
    private var _binding: FragmentMembersBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MembersViewModel by viewModels()
    private lateinit var adapter: MembersAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMembersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MembersAdapter(
            onItemClick = { member ->
                val action = MembersFragmentDirections.actionMembersFragmentToMemberDetailFragment(member.id)
                findNavController().navigate(action)
            },
            onEditClick = { member ->
                val action = MembersFragmentDirections.actionMembersFragmentToAddEditMemberFragment(member.id)
                findNavController().navigate(action)
            }
        )
        binding.rvMembers.adapter = adapter

        viewModel.displayedMembers.observe(viewLifecycleOwner) { members ->
            adapter.submitList(members)
            binding.tvEmpty.visibility = if (members.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?) = true.also { viewModel.search(q ?: "") }
            override fun onQueryTextChange(q: String?) = true.also { viewModel.search(q ?: "") }
        })

        binding.fabAddMember.setOnClickListener {
            findNavController().navigate(R.id.action_membersFragment_to_addEditMemberFragment)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
