package com.example.vocab

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.launch

class CardActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var loadingProgressBar: ProgressBar
    private lateinit var saveButton: Button
    private var cardList: ArrayList<CardEntity> = ArrayList()

    companion object {
        const val EXTRA_WORD = "EXTRA_WORD"
        const val EXTRA_MODE = "EXTRA_MODE"
        const val EXTRA_WORD_LIST = "EXTRA_WORD_LIST"
        const val EXTRA_WORD_INDEX = "EXTRA_WORD_INDEX"
        const val MODE_GENERATE = "GENERATE"
        const val MODE_VIEW = "VIEW"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // --- THESE ARE THE MODIFIED LINES ---
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false) // This hides the title text
        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_arrow_back_large) // This sets the new, larger arrow

        viewPager = findViewById(R.id.cardViewPager)
        loadingProgressBar = findViewById(R.id.loadingProgressBar)
        saveButton = findViewById(R.id.saveButton)

        val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_GENERATE

        if (mode == MODE_GENERATE) {
            val word = intent.getStringExtra(EXTRA_WORD)
            if (word != null) {
                setupGenerateMode(word)
            } else {
                Toast.makeText(this, "Error: Word not found.", Toast.LENGTH_LONG).show()
                finish()
            }
        } else { // MODE_VIEW
            cardList = intent.getSerializableExtra(EXTRA_WORD_LIST) as? ArrayList<CardEntity> ?: ArrayList()
            val startIndex = intent.getIntExtra(EXTRA_WORD_INDEX, 0)
            setupViewMode(cardList, startIndex)
        }
    }

    private fun setupGenerateMode(word: String) {
        // We no longer set the title here, as it's hidden
        loadingProgressBar.visibility = View.VISIBLE
        viewPager.visibility = View.GONE
        saveButton.text = "Save Word"
        saveButton.visibility = View.VISIBLE
        saveButton.setOnClickListener { saveCurrentCard() }

        lifecycleScope.launch {
            try {
                val generativeModel = GenerativeModel(modelName = "gemini-flash-latest", apiKey = BuildConfig.GEMINI_API_KEY)
                val prompt = AiPrompts.createCardPrompt(word)
                val response = generativeModel.generateContent(prompt)
                val card = parseJsonToWordCard(response.text, word)

                if (card != null) {
                    cardList = arrayListOf(card)
                    setupViewPager(cardList, 0, MODE_GENERATE)
                    viewPager.visibility = View.VISIBLE
                } else {
                    runOnUiThread { Toast.makeText(this@CardActivity, "Error parsing AI response.", Toast.LENGTH_LONG).show() }
                }
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this@CardActivity, "Error fetching data: ${e.message}", Toast.LENGTH_LONG).show() }
            } finally {
                loadingProgressBar.visibility = View.GONE
            }
        }
    }

    private fun setupViewMode(cards: ArrayList<CardEntity>, startIndex: Int) {
        saveButton.visibility = View.GONE
        setupViewPager(cards, startIndex, MODE_VIEW)
        // We don't need to set the title here either
    }

    private fun saveCurrentCard() {
        val fragmentTag = "f${viewPager.currentItem}"
        val currentFragment = supportFragmentManager.findFragmentByTag(fragmentTag)

        if (currentFragment is CardDetailFragment) {
            val cardToSave = currentFragment.getCurrentCardData()
            lifecycleScope.launch {
                val database = AppDatabase.getInstance(applicationContext)
                database.cardDao().insertCard(cardToSave)
                runOnUiThread {
                    Toast.makeText(this@CardActivity, "Card Saved!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        } else {
            Toast.makeText(this, "Error: Could not find card data to save.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupViewPager(cards: List<CardEntity>, startIndex: Int, mode: String) {
        val pagerAdapter = CardSwipeAdapter(this, cards, mode)
        viewPager.adapter = pagerAdapter
        viewPager.setCurrentItem(startIndex, false)
        // We no longer need the page change callback to update the title
    }

    private fun parseJsonToWordCard(jsonString: String?, word: String): CardEntity? {
        if (jsonString == null) return null
        val jsonStart = jsonString.indexOf('{')
        val jsonEnd = jsonString.lastIndexOf('}')
        if (jsonStart == -1 || jsonEnd == -1) return null
        val extractedJson = jsonString.substring(jsonStart, jsonEnd + 1)
        return try {
            val parsedCard = Gson().fromJson(extractedJson, WordCard::class.java)
            CardEntity(
                word = word,
                pronunciation = parsedCard.pronunciation,
                definition = parsedCard.definition,
                synonyms = parsedCard.synonyms,
                exampleSentence1 = parsedCard.exampleSentence1,
                exampleSentence2 = parsedCard.exampleSentence2
            )
        } catch (e: JsonSyntaxException) {
            null
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}