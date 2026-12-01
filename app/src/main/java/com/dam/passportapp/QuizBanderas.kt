package com.dam.passportapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.lifecycleScope
import androidx.transition.Visibility
import com.bumptech.glide.Glide
import com.dam.passportapp.databinding.ActivityQuizBanderasBinding
import com.dam.passportapp.datastore.PreferenceKeys
import com.dam.passportapp.datastore.dataStore
import com.dam.passportapp.model.QuizCountry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class QuizQuestion(
    val correctCountry: QuizCountry,
    val options: List<QuizCountry>
)


class QuizBanderas : AppCompatActivity() {
    companion object {
        private const val  NUM_QUESTIONS = 10
    }

    private lateinit var questions: List<QuizQuestion>
    private lateinit var quizCountries: List<QuizCountry>
    private lateinit var binding: ActivityQuizBanderasBinding;

    private var questionCount = 0
    private var correct = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityQuizBanderasBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initUI()
        initNavigation()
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

        binding.tvSettings.setOnClickListener { startActivity(Intent(this, Ajustes::class.java)) }
    }

    private fun initUI() {
        updateInfoText()

        lifecycleScope.launch {
            try {
                quizCountries = RetrofitClient.apiService.getQuizCountries()

                generateQuiz()
            } catch (e: Exception) {
                Toast.makeText(this@QuizBanderas, "API Error: ${e.message}", Toast.LENGTH_LONG)
                    .show()
                Log.e("PASSPORTAPP", e.toString())
                e.printStackTrace()
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    fun generateQuiz() {
        questionCount = 0
        correct = 0
        updateInfoText()
        val correctas = quizCountries.filter { it.name != "Israel" }.shuffled().take(NUM_QUESTIONS)

        questions = correctas.map { correct ->
            val wrongAnswers = quizCountries
                .filter { it.alpha2code != correct.alpha2code && it.name != "Israel" }
                .shuffled()
                .take(3)

            QuizQuestion(
                correctCountry = correct,
                options = (wrongAnswers + correct).shuffled()
            )
        }

        showQuestion(questions.first())
    }

    private fun showQuestion(question: QuizQuestion) {
        binding.buttonPlayAgain.visibility = View.GONE
        binding.buttonNext.isEnabled = false

        Glide.with(binding.root)
            .load(question.correctCountry.flags.png)
            .error(R.drawable.no_image)
            .into(binding.ivQuestionImage)

        val buttons = listOf(
            binding.buttonChoice1,
            binding.buttonChoice2,
            binding.buttonChoice3,
            binding.buttonChoice4
        )

        buttons.forEachIndexed { index, button ->
            val countryOption = question.options[index]

            button.isEnabled = true
            button.setBackgroundColor(getColor(R.color.background_screen))
            button.setTextColor(getColor(R.color.text_primary))
            button.text = countryOption.name

            button.setOnClickListener {
                checkAnswer(
                    selectedButton = button,
                    selectedCountry = countryOption,
                    question = question,
                    allButtons = buttons
                )
            }
        }
    }


    private fun checkAnswer(
        selectedButton: Button,
        selectedCountry: QuizCountry,
        question: QuizQuestion,
        allButtons: List<Button>
    ) {
        allButtons.forEach { it.isEnabled = false }

        val greenColor = getColor(R.color.result_green) to getColor(R.color.result_green_bg)
        val redColor = getColor(R.color.result_red) to getColor(R.color.result_red_bg)

        val correctIndex =
            question.options.indexOfFirst { it.alpha2code == question.correctCountry.alpha2code }
        if (correctIndex != -1) {
            allButtons[correctIndex].setTextColor(greenColor.first)
            allButtons[correctIndex].setBackgroundColor(greenColor.second)
        }

        if (selectedCountry.alpha2code == question.correctCountry.alpha2code) {
            correct++
        } else {
            selectedButton.setTextColor(redColor.first)
            selectedButton.setBackgroundColor(redColor.second)
        }

        questionCount++
        updateInfoText()

        if (questionCount < questions.size) {
            binding.buttonNext.isEnabled = true

            lifecycleScope.launch {
                val currentRecord = dataStore.data.first()[PreferenceKeys.BEST_QUIZ_SCORE] ?: 0;
                if (correct > currentRecord) {
                    dataStore.edit {
                        it[PreferenceKeys.BEST_QUIZ_SCORE] = correct
                    }
                    Toast.makeText(
                        this@QuizBanderas,
                        getString(R.string.quiz_new_record, correct),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            lifecycleScope.launch {
                kotlinx.coroutines.delay(1500L.milliseconds)

                binding.buttonPlayAgain.visibility = View.VISIBLE

                Toast.makeText(
                    this@QuizBanderas,
                    getString(R.string.quiz_finished_message, correct, questions.size),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    private fun initListeners() {
        binding.buttonNext.setOnClickListener {
            showQuestion(questions[questionCount])
        }
        binding.buttonPlayAgain.setOnClickListener {
            generateQuiz()
        }
    }

    private fun updateInfoText() {
        binding.tvQuestionCount.text =
            getString(R.string.question_out_of, questionCount, NUM_QUESTIONS)
        binding.tvScore.text = getString(R.string.quiz_correct_count, correct)
    }


}