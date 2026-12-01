package com.dam.passportapp

import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dam.passportapp.databinding.ActivityPlanificadorViajeBinding
import java.util.Locale

class PlanificadorViaje : AppCompatActivity() {

    companion object {
        const val EXTRA_COUNTRY_NAME = "COUNTRY_NAME"
        const val EXTRA_COUNTRY_REGION = "COUNTRY_REGION"

        const val PRICE_BACKPACKER = 50
        const val PRICE_STANDARD = 100
        const val PRICE_LUXURY = 250
        const val PRICE_INSURANCE = 5

        private val SPANISH: Locale = Locale.forLanguageTag("es-ES")

        fun regionMultiplier(region: String): Double = when (region) {
            "Africa" -> 0.8
            "Asia" -> 0.9
            "Americas" -> 1.0
            "Europe" -> 1.2
            "Oceania" -> 1.3
            else -> 1.0
        }

        fun formatMultiplier(multiplier: Double): String =
            String.format(SPANISH, "%.1f", multiplier)
    }

    private lateinit var binding: ActivityPlanificadorViajeBinding
    private var countryName = ""
    private var region = ""
    private var multiplier = 1.0

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityPlanificadorViajeBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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

    private fun initUI() {
        countryName = intent.getStringExtra(EXTRA_COUNTRY_NAME).orEmpty()
        region = intent.getStringExtra(EXTRA_COUNTRY_REGION).orEmpty()
        multiplier = regionMultiplier(region)

        binding.tvTrip.text = getString(R.string.trip_to, countryName)
        binding.tvRegionInfo.text =
            getString(R.string.region_with_multiplier, region, formatMultiplier(multiplier))
        binding.tvDaysValue.text = binding.sbDays.progress.toString()
        binding.tvTravelersValue.text = binding.sbTravelers.progress.toString()
    }

    private fun initListeners() {
        binding.sbDays.onValueChanged { binding.tvDaysValue.text = it.toString() }
        binding.sbTravelers.onValueChanged { binding.tvTravelersValue.text = it.toString() }

        binding.btnCalculate.setOnClickListener { onCalculateClicked() }
    }

    private fun SeekBar.onValueChanged(onChange: (Int) -> Unit) {
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                onChange(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun onCalculateClicked() {
        val days = binding.sbDays.progress
        val travelers = binding.sbTravelers.progress
        val insurance = binding.swInsurance.isChecked

        val (styleNameRes, stylePrice) = when (binding.rgStyle.checkedRadioButtonId) {
            R.id.rbBackpacker -> R.string.style_backpacker_option to PRICE_BACKPACKER
            R.id.rbLuxury -> R.string.style_luxury_option to PRICE_LUXURY
            else -> R.string.style_standard_option to PRICE_STANDARD
        }

        val pricePerPersonDay = stylePrice + if (insurance) PRICE_INSURANCE else 0
        val total = days * travelers * pricePerPersonDay * multiplier

        val intent = Intent(this, ResultadoViaje::class.java)
        intent.putExtra(ResultadoViaje.EXTRA_COUNTRY_NAME, countryName)
        intent.putExtra(ResultadoViaje.EXTRA_REGION, region)
        intent.putExtra(ResultadoViaje.EXTRA_MULTIPLIER, multiplier)
        intent.putExtra(ResultadoViaje.EXTRA_DAYS, days)
        intent.putExtra(ResultadoViaje.EXTRA_TRAVELERS, travelers)
        intent.putExtra(ResultadoViaje.EXTRA_STYLE_NAME, getString(styleNameRes))
        intent.putExtra(ResultadoViaje.EXTRA_STYLE_PRICE, stylePrice)
        intent.putExtra(ResultadoViaje.EXTRA_INSURANCE, insurance)
        intent.putExtra(ResultadoViaje.EXTRA_TOTAL, total)
        startActivity(intent)
    }
}