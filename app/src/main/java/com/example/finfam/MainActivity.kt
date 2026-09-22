package com.example.finfam

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.finfam.databinding.ActivityMainBinding
import com.example.finfam.ui.LoginActivity
import com.example.finfam.ui.family.FamilyFragment
import com.example.finfam.ui.home.HomeFragment
import com.example.finfam.ui.profile.ProfileFragment
import com.example.finfam.ui.savings.SavingsFragment
import com.example.finfam.ui.transactions.TransactionsFragment
import com.example.finfam.utils.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    private val homeFragment = HomeFragment()
    private val transactionsFragment = TransactionsFragment()
    private val savingsFragment = SavingsFragment()
    private val familyFragment = FamilyFragment()
    private val profileFragment = ProfileFragment()

    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Ensure user is authenticated
        if (!sessionManager.isLoggedIn()) {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        setupNavigation(savedInstanceState)
        setupBackPressHandler()
    }

    private fun setupNavigation(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, homeFragment, "HOME")
                .commit()
            activeFragment = homeFragment
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val targetFragment: Fragment = when (item.itemId) {
                R.id.menu_home -> homeFragment
                R.id.menu_transactions -> transactionsFragment
                R.id.menu_savings -> savingsFragment
                R.id.menu_family -> familyFragment
                R.id.menu_profile -> profileFragment
                else -> homeFragment
            }
            switchFragment(targetFragment)
            true
        }
    }

    private fun switchFragment(targetFragment: Fragment) {
        if (targetFragment == activeFragment) return

        val transaction = supportFragmentManager.beginTransaction()

        if (!targetFragment.isAdded) {
            transaction.add(R.id.fragment_container, targetFragment)
        }

        transaction.hide(activeFragment).show(targetFragment).commit()
        activeFragment = targetFragment
    }

    fun navigateToTab(menuItemId: Int) {
        binding.bottomNavigation.selectedItemId = menuItemId
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (activeFragment != homeFragment) {
                    navigateToTab(R.id.menu_home)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }
}