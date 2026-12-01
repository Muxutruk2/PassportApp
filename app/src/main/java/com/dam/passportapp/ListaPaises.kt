package com.dam.passportapp

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.SearchView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.dam.passportapp.adapter.CountryAdapter
import com.dam.passportapp.database.AppDatabase
import com.dam.passportapp.database.VisitedCountryDao
import com.dam.passportapp.database.toEntity
import com.dam.passportapp.datastore.dataStore
import com.dam.passportapp.model.Country
import com.dam.passportapp.model.FilterRegion
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.GridLayoutManager
import com.dam.passportapp.datastore.PreferenceKeys
import com.dam.passportapp.datastore.dataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import com.dam.passportapp.databinding.ActivityListaPaisesBinding

class ListaPaises : AppCompatActivity() {
    private lateinit var binding: ActivityListaPaisesBinding
    private lateinit var adapter: CountryAdapter
    var countryList: List<Country> = emptyList()
    var selectedRegion: FilterRegion = FilterRegion.Todas

    private var noResultsJob: Job? = null
    private var currentToast: Toast? = null

    private lateinit var visitedDao: VisitedCountryDao

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityListaPaisesBinding.inflate(layoutInflater)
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
        initBookmarks()
        initColumns()
    }

    private fun initNavigation() {
        binding.tvPassport.setOnClickListener {
            startActivity(Intent(this, MiPasaporte::class.java))
        }

        binding.tvQuiz.setOnClickListener { startActivity(Intent(this, QuizBanderas::class.java)) }

        binding.tvSettings.setOnClickListener { startActivity(Intent(this, Ajustes::class.java)) }
    }

    private fun initBookmarks() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                visitedDao.getVisitedCodes().collect { codes ->
                    adapter.updateBookmarks(codes.toSet())
                }
            }
        }
    }

    private fun initUI() {
        adapter =
                CountryAdapter(
                        onCountryBookmarked = ::onCountryBookmarked,
                        onCountryClicked = ::onCountryClicked
                )

        binding.rvCountries.layoutManager = GridLayoutManager(this, PreferenceKeys.DEFAULT_COLUMNS)
        binding.rvCountries.adapter = adapter
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                countryList = RetrofitClient.apiService.getCountries()
                adapter.updateCountries(countryList)
            } catch (e: Exception) {
                Toast.makeText(this@ListaPaises, "API Error: ${e.message}", Toast.LENGTH_LONG)
                        .show()
                Log.d("PASSPORTAPP", e.toString())
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun initColumns() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data
                    .map { it[PreferenceKeys.COLUMNS] ?: PreferenceKeys.DEFAULT_COLUMNS }
                    .distinctUntilChanged()
                    .collect { columns ->
                        (binding.rvCountries.layoutManager as GridLayoutManager).spanCount = columns
                    }
            }
        }
    }

    private fun onCountryBookmarked(country: Country, isBookmarked: Boolean) {
        lifecycleScope.launch {
            if (isBookmarked) {
                visitedDao.delete(country.toEntity())
            } else {
                visitedDao.insert(country.toEntity())
            }
        }

        Log.d("PASSPORTAPP", "Toggled: ${country.name}")
    }

    private fun onCountryClicked(alphaCode: String) {
        val intent = Intent(this, DetallePais::class.java)
        intent.putExtra(DetallePais.EXTRA_CODE, alphaCode)
        startActivity(intent)
    }



    private fun initListeners() {
        val chipGroup = binding.cgRegiones
        val search = binding.svSearch

        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            selectedRegion =
                    when (selectedId) {
                        R.id.chipTodas -> FilterRegion.Todas
                        R.id.chipEuropa -> FilterRegion.Europa
                        R.id.chipAsia -> FilterRegion.Asia
                        R.id.chipAfrica -> FilterRegion.Africa
                        R.id.chipAmerica -> FilterRegion.America
                        R.id.chipPolar -> FilterRegion.Polar
                        else -> FilterRegion.Todas
                    }

            Log.d("PASSPORTAPP", "Region: $selectedRegion")

            filterCountries(search.query?.toString().orEmpty(), immediateToast = true)
        }

        search.setOnQueryTextListener(
                object : SearchView.OnQueryTextListener {
                    override fun onQueryTextChange(p0: String?): Boolean {
                        filterCountries(p0.orEmpty(), immediateToast = false)
                        return true
                    }

                    override fun onQueryTextSubmit(p0: String?): Boolean {
                        filterCountries(p0.orEmpty(), immediateToast = true)
                        search.clearFocus()
                        return true
                    }
                }
        )
    }

    fun filterCountries(query: String, immediateToast: Boolean = false) {
        val filteredList = countryList.filter { c -> countryMatches(c, query) }
        adapter.updateCountries(filteredList)

        noResultsJob?.cancel()

        if (filteredList.isEmpty()) {
            noResultsJob =
                    lifecycleScope.launch {
                        if (!immediateToast) {
                            delay(500L.milliseconds)
                        }
                        showNoResultsToast()
                    }
        }
    }

    private fun showNoResultsToast() {
        currentToast?.cancel()
        currentToast = Toast.makeText(this, "No countries found", Toast.LENGTH_SHORT)
        currentToast?.show()
    }

    fun countryMatches(c: Country, query: String): Boolean {
        val query = query.toString().trim()
        val region = c.region.trim()
        val name = c.name.trim()
        val stringMatches =
                query.isBlank() ||
                        region.contains(query, ignoreCase = true) ||
                        name.contains(query, ignoreCase = true)
        val regionMatches = selectedRegion.matches(c)
        return stringMatches && regionMatches && c.name != "Israel"
    }
}
