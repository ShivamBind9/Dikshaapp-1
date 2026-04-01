package com.diksha.prep

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.diksha.prep.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navController = findNavController(R.id.nav_host_fragment)
        binding.bottomNav.setupWithNavController(navController)

        // Hide bottom nav on detail screen
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNav.visibility = if (destination.id == R.id.detailFragment) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }

        // Backfill all missing records from install date to today
        performBackfill()
    }

    private fun performBackfill() {
        val app = application as DikshaApplication
        lifecycleScope.launch {
            val prefs = getSharedPreferences(DikshaApplication.PREFS_NAME, Context.MODE_PRIVATE)
            val installDate = prefs.getString(DikshaApplication.KEY_INSTALL_DATE, LocalDate.now().toString())!!
            app.repository.backfillFromDate(installDate)
        }
    }
}
