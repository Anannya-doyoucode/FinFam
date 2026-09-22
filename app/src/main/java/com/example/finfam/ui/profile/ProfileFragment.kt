package com.example.finfam.ui.profile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.DialogChangePasswordBinding
import com.example.finfam.databinding.DialogEditProfileBinding
import com.example.finfam.databinding.FragmentProfileBinding
import com.example.finfam.ui.LoginActivity
import com.example.finfam.utils.SessionManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var userId: Long = -1L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())
        userId = sessionManager.getUserId()

        loadUserProfile()
        setupListeners()
    }

    private fun loadUserProfile() {
        if (userId <= 0) return

        val user = dbHelper.getUserById(userId)
        val name = user?.fullName ?: sessionManager.getUserName()
        val email = user?.email ?: sessionManager.getUserEmail()

        binding.tvProfileName.text = name
        binding.tvProfileEmail.text = email

        val initial = if (name.isNotBlank()) name.first().uppercase() else "U"
        binding.tvProfileInitial.text = initial
    }

    private fun setupListeners() {
        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        binding.btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.btnLogout.setOnClickListener {
            performLogout()
        }
    }

    private fun showEditProfileDialog() {
        val user = dbHelper.getUserById(userId) ?: return
        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)

        dialogBinding.etEditName.setText(user.fullName)
        dialogBinding.etEditEmail.setText(user.email)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancelEditProfile.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSaveEditProfile.setOnClickListener {
            val name = dialogBinding.etEditName.text?.toString()?.trim() ?: ""
            val email = dialogBinding.etEditEmail.text?.toString()?.trim() ?: ""

            if (name.isEmpty()) {
                dialogBinding.tvEditProfileError.visibility = View.VISIBLE
                dialogBinding.tvEditProfileError.text = "Please enter your full name."
                return@setOnClickListener
            }

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                dialogBinding.tvEditProfileError.visibility = View.VISIBLE
                dialogBinding.tvEditProfileError.text = "Please enter a valid email address."
                return@setOnClickListener
            }

            // If changing email, ensure uniqueness
            val existing = dbHelper.getUserByEmail(email)
            if (existing != null && existing.id != userId) {
                dialogBinding.tvEditProfileError.visibility = View.VISIBLE
                dialogBinding.tvEditProfileError.text = "This email is already in use by another account."
                return@setOnClickListener
            }

            // Update in SQLite
            val success = dbHelper.updateUserProfile(userId, name, email)
            if (success) {
                sessionManager.updateUserDetails(name, email)
                loadUserProfile()
                Toast.makeText(requireContext(), "Profile updated successfully.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                dialogBinding.tvEditProfileError.visibility = View.VISIBLE
                dialogBinding.tvEditProfileError.text = "Failed to update profile in database."
            }
        }

        dialog.show()
    }

    private fun showChangePasswordDialog() {
        val user = dbHelper.getUserById(userId) ?: return
        val dialogBinding = DialogChangePasswordBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancelChangePassword.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSaveChangePassword.setOnClickListener {
            val oldPassword = dialogBinding.etOldPassword.text?.toString() ?: ""
            val newPassword = dialogBinding.etNewPassword.text?.toString() ?: ""
            val confirmNewPassword = dialogBinding.etConfirmNewPassword.text?.toString() ?: ""

            if (oldPassword != user.password) {
                dialogBinding.tvChangePasswordError.visibility = View.VISIBLE
                dialogBinding.tvChangePasswordError.text = "Incorrect current password."
                return@setOnClickListener
            }

            if (newPassword.length < 4) {
                dialogBinding.tvChangePasswordError.visibility = View.VISIBLE
                dialogBinding.tvChangePasswordError.text = "New password must be at least 4 characters."
                return@setOnClickListener
            }

            if (newPassword != confirmNewPassword) {
                dialogBinding.tvChangePasswordError.visibility = View.VISIBLE
                dialogBinding.tvChangePasswordError.text = "New passwords do not match."
                return@setOnClickListener
            }

            // Update in SQLite
            val success = dbHelper.updateUserPassword(userId, newPassword)
            if (success) {
                Toast.makeText(requireContext(), "Password changed successfully.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                dialogBinding.tvChangePasswordError.visibility = View.VISIBLE
                dialogBinding.tvChangePasswordError.text = "Failed to update password."
            }
        }

        dialog.show()
    }

    private fun performLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Log Out") { _, _ ->
                // Clear session
                sessionManager.logout()

                // Navigate to LoginActivity with cleared task backstack
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                activity?.finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
