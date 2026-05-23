package com.jrockgym.app.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.jrockgym.app.databinding.FragmentSettingsBinding
import com.jrockgym.app.util.SessionManager
import com.jrockgym.app.worker.SyncWorker

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val session = SessionManager(requireContext())

        binding.tvCurrentUser.text = "Login sebagai: ${session.currentUserFullName} (${session.currentUserRole})"
        binding.etSpreadsheetId.setText(session.sheetsSpreadsheetId)

        binding.btnSaveSpreadsheet.setOnClickListener {
            val id = binding.etSpreadsheetId.text?.toString()?.trim() ?: ""
            session.sheetsSpreadsheetId = id
            Snackbar.make(binding.root, "ID Spreadsheet disimpan", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnSyncNow.setOnClickListener {
            SyncWorker.scheduleImmediate(requireContext())
            Snackbar.make(binding.root, "Sinkronisasi dijadwalkan...", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            session.logout()
            findNavController().navigate(com.jrockgym.app.R.id.loginFragment)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
