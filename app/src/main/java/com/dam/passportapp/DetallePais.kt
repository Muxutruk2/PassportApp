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
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.dam.passportapp.databinding.ActivityDetallePaisBinding
import com.dam.passportapp.model.CountryDetail
import kotlinx.coroutines.launch
import java.text.NumberFormat

class DetallePais : AppCompatActivity() {

    companion object {
        const val EXTRA_CODE = "COUNTRY_CODE";
    }
    private lateinit var binding: ActivityDetallePaisBinding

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

        initUI()
        initListeners()
    }

    private fun initListeners() {

    }

    private fun initUI() {
        val code = intent.getStringExtra(EXTRA_CODE)

        if (code == null) {
            Log.d("PASSPORTAPP", "DetallePais: No code")
        }

        lifecycleScope.launch {
            try {
                if (code != null) {
                    var countryDetail = RetrofitClient.apiService.getCountry(code)
                    showData(countryDetail)
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetallePais, "API Error: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("PASSPORTAPP", e.toString())
                e.printStackTrace()
            }
            binding.progressBar.visibility = View.GONE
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
        binding.tvCurrencies.text = c.currencies.joinToString { c -> "${c.name} (${c.symbol})" }
    }


}