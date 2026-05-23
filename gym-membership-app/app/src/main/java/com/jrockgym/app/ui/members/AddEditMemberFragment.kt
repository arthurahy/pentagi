package com.jrockgym.app.ui.members

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.jrockgym.app.databinding.FragmentAddEditMemberBinding
import com.jrockgym.app.util.CurrencyUtils
import com.jrockgym.app.util.DateUtils
import com.jrockgym.app.util.MembershipType
import java.util.Calendar

class AddEditMemberFragment : Fragment() {
    private var _binding: FragmentAddEditMemberBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddEditMemberViewModel by viewModels()
    private val args: AddEditMemberFragmentArgs by navArgs()
    private var selectedDob: Long = 0L
    private var selectedStartDate: Long = System.currentTimeMillis()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditMemberBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMembershipSpinner()
        setupDatePickers()

        if (args.memberId > 0) {
            binding.tvTitle.text = "Edit Member"
            viewModel.loadMember(args.memberId)
        } else {
            binding.tvTitle.text = "Tambah Member Baru"
            binding.tvStartDate.text = DateUtils.formatDate(selectedStartDate)
        }

        viewModel.member.observe(viewLifecycleOwner) { member ->
            member ?: return@observe
            binding.etFullName.setText(member.fullName)
            binding.etPhone.setText(member.phoneNumber)
            binding.etEmail.setText(member.email)
            binding.etAddress.setText(member.address)
            binding.etNotes.setText(member.notes)
            binding.rgGender.check(if (member.gender == "L") binding.rbMale.id else binding.rbFemale.id)
            selectedDob = member.dateOfBirth
            selectedStartDate = member.membershipStartDate
            binding.tvDob.text = DateUtils.formatDate(selectedDob)
            binding.tvStartDate.text = DateUtils.formatDate(selectedStartDate)
            val types = MembershipType.all()
            binding.spinnerMembership.setSelection(types.indexOf(member.membershipType).coerceAtLeast(0))
        }

        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            if (result.isSuccess) {
                Snackbar.make(binding.root, "Data berhasil disimpan", Snackbar.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } else {
                Snackbar.make(binding.root, "Gagal: ${result.exceptionOrNull()?.message}", Snackbar.LENGTH_LONG).show()
            }
        }

        binding.btnSave.setOnClickListener { save() }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupMembershipSpinner() {
        val types = MembershipType.all()
        val displayNames = types.map { "${MembershipType.getDisplayName(it)} - ${CurrencyUtils.format(MembershipType.getFee(it))}" }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, displayNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMembership.adapter = adapter
    }

    private fun setupDatePickers() {
        binding.btnPickDob.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                cal.set(y, m, d)
                selectedDob = cal.timeInMillis
                binding.tvDob.text = DateUtils.formatDate(selectedDob)
            }, cal.get(Calendar.YEAR) - 20, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnPickStartDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                cal.set(y, m, d)
                selectedStartDate = cal.timeInMillis
                binding.tvStartDate.text = DateUtils.formatDate(selectedStartDate)
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun save() {
        val fullName = binding.etFullName.text?.toString()?.trim() ?: ""
        val phone = binding.etPhone.text?.toString()?.trim() ?: ""
        if (fullName.isBlank() || phone.isBlank()) {
            Snackbar.make(binding.root, "Nama dan nomor HP wajib diisi", Snackbar.LENGTH_SHORT).show()
            return
        }
        val gender = if (binding.rbMale.isChecked) "L" else "P"
        val types = MembershipType.all()
        val selectedType = types[binding.spinnerMembership.selectedItemPosition]
        val memberId = if (args.memberId > 0) args.memberId else null
        viewModel.saveMember(
            memberId = memberId,
            fullName = fullName,
            phoneNumber = phone,
            email = binding.etEmail.text?.toString()?.trim() ?: "",
            address = binding.etAddress.text?.toString()?.trim() ?: "",
            dateOfBirth = selectedDob,
            gender = gender,
            membershipType = selectedType,
            membershipStartDate = selectedStartDate,
            photoPath = "",
            notes = binding.etNotes.text?.toString()?.trim() ?: ""
        )
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
