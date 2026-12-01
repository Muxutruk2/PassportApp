package com.dam.passportapp

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.dam.passportapp.adapter.VisitedCountryAdapter
import com.dam.passportapp.database.AppDatabase
import com.dam.passportapp.database.VisitedCountryDao
import com.dam.passportapp.database.VisitedCountryEntity
import com.dam.passportapp.databinding.ActivityMiPasaporteBinding
import kotlinx.coroutines.launch

class MiPasaporte : AppCompatActivity() {
    private lateinit var binding: ActivityMiPasaporteBinding
    private lateinit var adapter: VisitedCountryAdapter
    private lateinit var visitedDao: VisitedCountryDao

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityMiPasaporteBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        visitedDao = AppDatabase.getDatabase(this).visitedCountryDao()

        initUI()
        initNavigation()
        initListeners()
        initVisited()
    }

    private fun initListeners() {

    }

    private fun initNavigation() {
        binding.tvHome.setOnClickListener {
            val intent = Intent(this, ListaPaises::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }

        binding.tvQuiz.setOnClickListener { startActivity(Intent(this, QuizBanderas::class.java)) }

        binding.tvSettings.setOnClickListener { startActivity(Intent(this, Ajustes::class.java)) }
    }

    private fun initUI() {
        adapter = VisitedCountryAdapter(
            onCountryClicked = ::onCountryClicked,
            onEditNoteClicked = ::showNoteDialog,
            onDeleteClicked = ::onDeleteClicked
        )
        binding.rvVisited.layoutManager = LinearLayoutManager(this)
        binding.rvVisited.adapter = adapter
    }

    private fun initVisited() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                visitedDao.getAllVisited().collect { countries ->
                    adapter.updateCountries(countries)
                    binding.tvResumen.text = resources.getQuantityString(
                        R.plurals.visited_summary, countries.size, countries.size
                    )
                    binding.rvVisited.isVisible = countries.isNotEmpty()
                    binding.tvEmpty.isVisible = countries.isEmpty()
                }
            }
        }
    }

    private fun onCountryClicked(code: String) {
        val intent = Intent(this, DetallePais::class.java)
        intent.putExtra(DetallePais.EXTRA_CODE, code)
        startActivity(intent)
    }

    private fun onDeleteClicked(country: VisitedCountryEntity) {
        lifecycleScope.launch {
            visitedDao.delete(country)
            Toast.makeText(
                this@MiPasaporte,
                getString(R.string.country_removed, country.name),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showNoteDialog(country: VisitedCountryEntity) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_note)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val etNote = dialog.findViewById<EditText>(R.id.etNote)
        val btnSave = dialog.findViewById<android.view.View>(R.id.btnSave)
        val btnCancel = dialog.findViewById<android.view.View>(R.id.btnCancel)

        etNote.setText(country.note)
        etNote.setSelection(etNote.text.length)

        btnSave.setOnClickListener {
            val newNote = etNote.text.toString().trim()
            lifecycleScope.launch {
                visitedDao.update(country.copy(note = newNote))
            }
            dialog.dismiss()
        }
        btnCancel.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
}
