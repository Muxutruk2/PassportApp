package com.dam.passportapp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dam.passportapp.databinding.ListaPaisesBinding
import com.dam.passportapp.model.FilterRegion

class ListaPaises : AppCompatActivity() {
    private lateinit var binding: ListaPaisesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ListaPaisesBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initListeners()
    }

    private fun initListeners() {
        val chipGroup = binding.cgRegiones

        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val selectedRegion: FilterRegion = when (selectedId) {
                R.id.chipTodas -> FilterRegion.Todas
                R.id.chipEuropa -> FilterRegion.Europa
                R.id.chipAsia -> FilterRegion.Asia
                R.id.chipAfrica -> FilterRegion.Africa
                R.id.chipAmerica -> FilterRegion.America
                R.id.chipPolar -> FilterRegion.Polar
                else -> FilterRegion.Todas
            }

            Log.d("PASSPORTAPP", "Region: $selectedRegion")
        }

    }
}