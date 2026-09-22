package com.example.finfam.ui.family

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finfam.R
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.DialogAddFamilyMemberBinding
import com.example.finfam.databinding.DialogCreateFamilyBinding
import com.example.finfam.databinding.FragmentFamilyBinding
import com.example.finfam.model.FamilyGroup
import com.example.finfam.model.FamilyMember
import com.example.finfam.ui.adapters.FamilyMemberAdapter
import com.example.finfam.utils.SessionManager

class FamilyFragment : Fragment() {

    private var _binding: FragmentFamilyBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var userId: Long = -1L

    private var currentGroup: FamilyGroup? = null
    private lateinit var memberAdapter: FamilyMemberAdapter

    private val roles = arrayOf("Parent", "Child", "Sibling", "Other")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFamilyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())
        userId = sessionManager.getUserId()

        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadFamilyData()
    }

    private fun setupRecyclerView() {
        memberAdapter = FamilyMemberAdapter(emptyList()) { member ->
            confirmDeleteMember(member)
        }
        binding.rvFamilyMembers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = memberAdapter
        }
    }

    private fun setupListeners() {
        binding.btnCreateFamily.setOnClickListener {
            showCreateFamilyDialog()
        }

        binding.btnAddMemberHeader.setOnClickListener {
            showAddMemberDialog()
        }
    }

    // Retrieve family group and member list from SQLite
    private fun loadFamilyData() {
        if (userId <= 0) return

        currentGroup = dbHelper.getFamilyGroup(userId)
        val group = currentGroup

        if (group == null) {
            // No family group created yet
            binding.cardNoFamilyGroup.visibility = View.VISIBLE
            binding.layoutFamilyContent.visibility = View.GONE
        } else {
            // Family group exists
            binding.cardNoFamilyGroup.visibility = View.GONE
            binding.layoutFamilyContent.visibility = View.VISIBLE
            binding.tvFamilyGroupName.text = group.groupName

            val members = dbHelper.getFamilyMembers(group.id)
            binding.tvMemberCount.text = "${members.size} Member${if (members.size != 1) "s" else ""}"

            if (members.isEmpty()) {
                binding.layoutEmptyMembers.visibility = View.VISIBLE
                binding.rvFamilyMembers.visibility = View.GONE
            } else {
                binding.layoutEmptyMembers.visibility = View.GONE
                binding.rvFamilyMembers.visibility = View.VISIBLE
                memberAdapter.updateList(members)
            }
        }
    }

    private fun showCreateFamilyDialog() {
        val dialogBinding = DialogCreateFamilyBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancelCreateFamily.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnConfirmCreateFamily.setOnClickListener {
            val name = dialogBinding.etFamilyName.text?.toString()?.trim() ?: ""
            if (name.isEmpty()) {
                dialogBinding.tvFamilyNameError.visibility = View.VISIBLE
                dialogBinding.tvFamilyNameError.text = "Please enter a family group name."
                return@setOnClickListener
            }

            // Save family group to SQLite
            val group = FamilyGroup(ownerUserId = userId, groupName = name)
            val groupId = dbHelper.createFamilyGroup(group)

            if (groupId > 0) {
                // Also add current user automatically as Parent/Admin
                val selfMember = FamilyMember(
                    groupId = groupId,
                    name = sessionManager.getUserName(),
                    email = sessionManager.getUserEmail(),
                    role = "Parent"
                )
                dbHelper.addFamilyMember(selfMember)

                Toast.makeText(requireContext(), "Family group created.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                loadFamilyData()
            } else {
                dialogBinding.tvFamilyNameError.visibility = View.VISIBLE
                dialogBinding.tvFamilyNameError.text = "Failed to create group in database."
            }
        }

        dialog.show()
    }

    private fun showAddMemberDialog() {
        val group = currentGroup ?: return
        val dialogBinding = DialogAddFamilyMemberBinding.inflate(layoutInflater)

        // Setup roles spinner
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, roles)
        dialogBinding.spinnerRole.adapter = spinnerAdapter

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancelAddMember.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnConfirmAddMember.setOnClickListener {
            val name = dialogBinding.etMemberName.text?.toString()?.trim() ?: ""
            val email = dialogBinding.etMemberEmail.text?.toString()?.trim()
            val role = dialogBinding.spinnerRole.selectedItem?.toString() ?: "Other"

            if (name.isEmpty()) {
                dialogBinding.tvAddMemberError.visibility = View.VISIBLE
                dialogBinding.tvAddMemberError.text = "Please enter member name."
                return@setOnClickListener
            }

            // Save member into SQLite
            val member = FamilyMember(
                groupId = group.id,
                name = name,
                email = if (email.isNullOrEmpty()) null else email,
                role = role
            )

            val memberId = dbHelper.addFamilyMember(member)
            if (memberId > 0) {
                Toast.makeText(requireContext(), "Family member added.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                loadFamilyData()
            } else {
                dialogBinding.tvAddMemberError.visibility = View.VISIBLE
                dialogBinding.tvAddMemberError.text = "Failed to add member to database."
            }
        }

        dialog.show()
    }

    private fun confirmDeleteMember(member: FamilyMember) {
        AlertDialog.Builder(requireContext())
            .setTitle("Remove Member")
            .setMessage("Are you sure you want to remove '${member.name}' from the family group?")
            .setPositiveButton("Remove") { _, _ ->
                val success = dbHelper.deleteFamilyMember(member.id)
                if (success) {
                    Toast.makeText(requireContext(), "Member removed.", Toast.LENGTH_SHORT).show()
                    loadFamilyData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
