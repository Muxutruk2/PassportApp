package com.dam.passportapp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.dam.passportapp.adapter.CountryAdapter
import com.dam.passportapp.databinding.ListaPaisesBinding
import com.dam.passportapp.model.FilterRegion
import kotlinx.coroutines.launch

class ListaPaises : AppCompatActivity() {
    private lateinit var binding: ListaPaisesBinding
    private lateinit var adapter: CountryAdapter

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

        initUI()
        initListeners()
    }

    private fun initUI() {
        adapter = CountryAdapter {pos, code -> onCountryBookmarked(pos, code)}
        binding.rvCountries.layoutManager = LinearLayoutManager(this)
        binding.rvCountries.adapter = adapter

        lifecycleScope.launch {
            try {
                val countryList = RetrofitClient.apiService.getCountries()
                adapter.updateCountries(countryList)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun onCountryBookmarked(position: Int, alphaCode: String) {
        adapter.toggleBookmark(position, alphaCode)
        Log.d("PASSPORTAPP", "Toggled: $alphaCode at position $position")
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