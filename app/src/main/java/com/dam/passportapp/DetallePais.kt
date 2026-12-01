package com.dam.passportapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.dam.passportapp.database.AppDatabase
import com.dam.passportapp.database.VisitedCountryDao
import com.dam.passportapp.database.toEntity
import com.dam.passportapp.databinding.ActivityDetallePaisBinding
import com.dam.passportapp.model.CountryDetail
import kotlinx.coroutines.launch
import java.text.NumberFormat

class DetallePais : AppCompatActivity() {

    companion object {
        const val EXTRA_CODE = "COUNTRY_CODE"
    }
    private lateinit var binding: ActivityDetallePaisBinding
    private lateinit var visitedDao: VisitedCountryDao
    private lateinit var countryDetail: CountryDetail
    private var isBookmarked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityDetallePaisBinding.inflate(layoutInflater)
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
        initListeners()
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

        binding.tvQuiz.setOnClickListener { startActivity(Intent(this, QuizBanderas::class.java)) }

        binding.tvSettings.setOnClickListener { startActivity(Intent(this, Ajustes::class.java)) }
    }


    private fun initListeners() {
        binding.buttonPlan.setOnClickListener {
            val intent = Intent(this, PlanificadorViaje::class.java)
            intent.putExtra(PlanificadorViaje.EXTRA_COUNTRY_NAME, countryDetail.name)
            intent.putExtra(PlanificadorViaje.EXTRA_COUNTRY_REGION, countryDetail.region)
            startActivity(intent)
        }
    }

    private fun initUI() {
        val code = intent.getStringExtra(EXTRA_CODE)

        if (code == null) {
            Log.d("PASSPORTAPP", "DetallePais: No code")
            return
        }

        lifecycleScope.launch {
            try {
                countryDetail = RetrofitClient.apiService.getCountry(code)
                showData(countryDetail)
                initFavorite(countryDetail)
            } catch (e: Exception) {
                Toast.makeText(this@DetallePais, "API Error: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("PASSPORTAPP", e.toString())
                e.printStackTrace()
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    fun initFavorite(countryDetail: CountryDetail) {
        lifecycleScope.launch {
            isBookmarked = visitedDao.getVisited(countryDetail.alpha2code) != null
            updateBookmarkIcon()
            binding.fabBookmark.isVisible = true
        }
        binding.fabBookmark.setOnClickListener {
            lifecycleScope.launch {
                if (isBookmarked) {
                    visitedDao.delete(countryDetail.toEntity())
                } else {
                    visitedDao.insert(countryDetail.toEntity())
                }
                isBookmarked = !isBookmarked
                updateBookmarkIcon()
            }
        }
    }

    private fun updateBookmarkIcon() {
        if (isBookmarked) {
            binding.fabBookmark.setImageResource(R.drawable.bookmark_active)
            binding.fabBookmark.contentDescription =
                getString(R.string.bookmark_remove)
        } else {
            binding.fabBookmark.setImageResource(R.drawable.bookmark_inactive)
            binding.fabBookmark.contentDescription = getString(R.string.bookmark_add)
        }
    }

    fun showData(c: CountryDetail) {
        val numberFormat = NumberFormat.getNumberInstance().apply {
            maximumFractionDigits = 2
        }

        val formattedNumber = numberFormat.format(c.area)

        Glide.with(binding.root).load(c.flags.png).error(R.drawable.no_image).into(binding.imgFlag)
        binding.tvCountry.text = c.name
        binding.tvNativeName.text = c.nativeName
        binding.tvCapital.text = c.capital
        binding.tvRegion.text = c.region
        binding.tvSubregion.text = c.subregion
        binding.tvPopulation.text = getString(R.string.population, c.population)
        binding.tvArea.text = getString(R.string.area, formattedNumber)
        binding.tvLanguages.text = c.languages.joinToString { l -> l.name }
        binding.tvCurrencies.text = c.currencies?.joinToString { c -> "${c.name} (${c.symbol})" } ?: "No tiene monedas"
    }


}
