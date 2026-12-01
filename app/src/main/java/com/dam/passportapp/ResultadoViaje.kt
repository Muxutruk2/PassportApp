package com.dam.passportapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dam.passportapp.databinding.ActivityResultadoViajeBinding
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class ResultadoViaje : AppCompatActivity() {

    companion object {
        const val EXTRA_COUNTRY_NAME = "COUNTRY_NAME"
        const val EXTRA_REGION = "REGION"
        const val EXTRA_MULTIPLIER = "MULTIPLIER"
        const val EXTRA_DAYS = "DAYS"
        const val EXTRA_TRAVELERS = "TRAVELERS"
        const val EXTRA_STYLE_NAME = "STYLE_NAME"
        const val EXTRA_STYLE_PRICE = "STYLE_PRICE"
        const val EXTRA_INSURANCE = "INSURANCE"
        const val EXTRA_TOTAL = "TOTAL"

        private const val LIMIT_CHEAP = 1000.0
        private const val LIMIT_MODERATE = 3000.0
    }

    private class Category(val label: Int, val background: Int, val stroke: Int)

    private lateinit var binding: ActivityResultadoViajeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityResultadoViajeBinding.inflate(layoutInflater)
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
        initNavigation()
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
        binding.btnRecalculate.setOnClickListener { finish() }
    }

    private fun initUI() {
        val total = intent.getDoubleExtra(EXTRA_TOTAL, 0.0)
        val days = intent.getIntExtra(EXTRA_DAYS, 0)
        val travelers = intent.getIntExtra(EXTRA_TRAVELERS, 0)
        val styleName = intent.getStringExtra(EXTRA_STYLE_NAME).orEmpty()
        val stylePrice = intent.getIntExtra(EXTRA_STYLE_PRICE, 0)
        val insurance = intent.getBooleanExtra(EXTRA_INSURANCE, false)
        val region = intent.getStringExtra(EXTRA_REGION).orEmpty()
        val multiplier = intent.getDoubleExtra(EXTRA_MULTIPLIER, 1.0)

        binding.tvTrip.text =
            getString(R.string.trip_to, intent.getStringExtra(EXTRA_COUNTRY_NAME).orEmpty())

        val category = categoryFor(total)
        binding.cardTotal.setCardBackgroundColor(getColor(category.background))
        binding.cardTotal.strokeColor = getColor(category.stroke)
        binding.tvTotal.text = getString(R.string.total_euros, formatTotal(total))
        binding.tvCategory.text = getString(category.label)

        binding.tvDays.text = days.toString()
        binding.tvTravelers.text = travelers.toString()
        binding.tvStyle.text = getString(R.string.style_with_price, styleName, stylePrice)
        binding.tvInsurance.text = if (insurance) {
            getString(R.string.insurance_yes, PlanificadorViaje.PRICE_INSURANCE)
        } else {
            getString(R.string.insurance_no)
        }
        binding.tvRegion.text = getString(
            R.string.region_with_multiplier, region, PlanificadorViaje.formatMultiplier(multiplier)
        )
    }

    private fun categoryFor(total: Double): Category = when {
        total <= LIMIT_CHEAP -> Category(
            R.string.category_cheap, R.color.result_green_bg, R.color.result_green
        )
        total <= LIMIT_MODERATE -> Category(
            R.string.category_moderate, R.color.result_orange_bg, R.color.result_orange
        )
        else -> Category(
            R.string.category_big, R.color.result_red_bg, R.color.result_red
        )
    }

    // "2.100" (thousands separator "." as in Spanish), no decimals unless needed
    private fun formatTotal(total: Double): String {
        val symbols = DecimalFormatSymbols(Locale.forLanguageTag("es-ES"))
        return DecimalFormat("#,##0.##", symbols).format(total)
    }
}