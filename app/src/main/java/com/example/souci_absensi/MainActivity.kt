package com.example.souci_absensi

import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.souci_absensi.view.HistoryFragment
import com.example.souci_absensi.view.HomeFragment
import com.example.souci_absensi.view.ProfileFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                scrim = getColor(R.color.blue)
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = getColor(R.color.white),
                darkScrim = getColor(R.color.white)
            )
        )
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        supportFragmentManager.addOnBackStackChangedListener {
            val currentFragment =
                supportFragmentManager.findFragmentById(R.id.frame_container)

            bottomNavigationView.visibility = when (currentFragment) {
                is HomeFragment,
                is HistoryFragment,
                is ProfileFragment -> View.VISIBLE
                else -> View.GONE
            }
        }

        // SET STATUS BAR BIRU
//        window.statusBarColor = getColor(R.color.blue)
//        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
        }

        bottomNavigationView.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.bottom_home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.bottom_history -> {
                    replaceFragment(HistoryFragment())
                    true
                }
                R.id.bottom_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        supportFragmentManager.findFragmentById(R.id.frame_container)?.let {
            bottomNavigationView.visibility = when (it) {
                is HomeFragment,
                is HistoryFragment,
                is ProfileFragment -> View.VISIBLE
                else -> View.GONE
            }
        }
    }


    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_container, fragment)
            .commit()
    }


    fun navigateTo(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_container, fragment)
            .addToBackStack(null)
            .commit()
    }


}
