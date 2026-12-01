package com.dam.passportapp

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dam.passportapp.database.AppDatabase
import com.dam.passportapp.database.VisitedCountryDao
import com.dam.passportapp.databinding.ActivityAjustesBinding
import com.dam.passportapp.datastore.PreferenceKeys
import com.dam.passportapp.datastore.dataStore
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class Ajustes : AppCompatActivity() {
    private lateinit var binding: ActivityAjustesBinding
    private lateinit var visitedDao: VisitedCountryDao

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityAjustesBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        visitedDao = AppDatabase.getDatabase(this).visitedCountryDao()

        initNavigation()
        initUI()
        initCounters()
    }

    private fun initNavigation() {
        binding.tvHome.setOnClickListener {
            val intent = Intent(this, ListaPaises::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }
        binding.tvPassport.setOnClickListener {
            startActivity(Intent(this, MiPasaporte::class.java))
        }
    }

    // Read the saved settings once, place the controls, and only then attach the listeners
    // so that placing the controls does not save the values again.
    private fun initUI() {
        lifecycleScope.launch {
            val prefs = dataStore.data.first()
            binding.swDarkMode.isChecked =
                prefs[PreferenceKeys.DARK_MODE] ?: PreferenceKeys.DEFAULT_DARK_MODE
            binding.slColumns.value =
                (prefs[PreferenceKeys.COLUMNS] ?: PreferenceKeys.DEFAULT_COLUMNS)
                    .coerceIn(1, 2).toFloat()

            initListeners()
        }
    }

    private fun initListeners() {
        binding.swDarkMode.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                // First save, then apply (applying recreates the activity)
                dataStore.edit { it[PreferenceKeys.DARK_MODE] = isChecked }
                AppCompatDelegate.setDefaultNightMode(
                    if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                    else AppCompatDelegate.MODE_NIGHT_NO
                )
            }
        }

        binding.slColumns.addOnChangeListener { _, value, _ ->
            lifecycleScope.launch {
                dataStore.edit { it[PreferenceKeys.COLUMNS] = value.toInt() }
            }
        }

        binding.btnClearRecord.setOnClickListener {
            showConfirmDialog(getString(R.string.confirm_clear_record)) { clearRecord() }
        }

        binding.btnClearPassport.setOnClickListener {
            showConfirmDialog(getString(R.string.confirm_clear_passport)) { clearPassport() }
        }
    }

    // Counters are always up to date: both come from a Flow
    private fun initCounters() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    dataStore.data
                        .map { it[PreferenceKeys.BEST_QUIZ_SCORE] ?: PreferenceKeys.DEFAULT_BEST_QUIZ_SCORE }
                        .distinctUntilChanged()
                        .collect { binding.tvBestScore.text = getString(R.string.best_score, it) }
                }
                launch {
                    visitedDao.getVisitedCodes().collect { codes ->
                        binding.tvVisitedCount.text = getString(R.string.visited_count, codes.size)
                    }
                }
            }
        }
    }

    private fun clearRecord() {
        lifecycleScope.launch {
            dataStore.edit { it[PreferenceKeys.BEST_QUIZ_SCORE] = 0 }
            Toast.makeText(this@Ajustes, R.string.record_cleared, Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearPassport() {
        lifecycleScope.launch {
            visitedDao.deleteAll()
            Toast.makeText(this@Ajustes, R.string.passport_cleared, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showConfirmDialog(message: String, onConfirm: () -> Unit) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_confirm)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        dialog.findViewById<TextView>(R.id.tvConfirmMessage).text = message
        dialog.findViewById<View>(R.id.btnCancel).setOnClickListener { dialog.dismiss() }
        dialog.findViewById<View>(R.id.btnAccept).setOnClickListener {
            onConfirm()
            dialog.dismiss()
        }

        dialog.show()
    }
}
