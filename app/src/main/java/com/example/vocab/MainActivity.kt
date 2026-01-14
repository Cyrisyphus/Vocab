package com.example.vocab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var wordEditText: EditText
    private lateinit var loadingProgressBar: ProgressBar
    private lateinit var goButton: Button
    private lateinit var reviewButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        wordEditText = findViewById(R.id.wordEditText)
        goButton = findViewById(R.id.goButton)
        reviewButton = findViewById(R.id.reviewButton)
        loadingProgressBar = findViewById(R.id.loadingProgressBar)

        goButton.setOnClickListener {
            val word = wordEditText.text.toString().trim()
            if (word.isNotEmpty()) {
                checkSpellingAndProceed(word)
            } else {
                Toast.makeText(this, "Please enter a word", Toast.LENGTH_SHORT).show()
            }
        }

        reviewButton.setOnClickListener {
            val intent = Intent(this, ReviewActivity::class.java)
            startActivity(intent)
        }
    }

    // --- THIS IS THE MODIFIED FUNCTION ---
    override fun onResume() {
        super.onResume()
        wordEditText.setText("")

        // This posts a delayed action to the view's message queue.
        // It ensures the view is fully ready before we try to show the keyboard.
        wordEditText.postDelayed({
            wordEditText.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(wordEditText, InputMethodManager.SHOW_IMPLICIT)
        }, 100) // A small 100 millisecond delay
    }

    private fun checkSpellingAndProceed(word: String) {
        loadingProgressBar.visibility = View.VISIBLE
        goButton.isEnabled = false

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.datamuse.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(SpellCheckService::class.java)
        val call = service.checkSpelling(word)

        call.enqueue(object : Callback<List<SpellCheckResponse>> {
            override fun onResponse(call: Call<List<SpellCheckResponse>>, response: Response<List<SpellCheckResponse>>) {
                loadingProgressBar.visibility = View.GONE
                goButton.isEnabled = true

                val suggestions = response.body()
                if (!suggestions.isNullOrEmpty() && suggestions[0].word.equals(word, ignoreCase = true)) {
                    startCardActivity(word)
                } else {
                    val suggestionWords = suggestions?.map { it.word }?.toTypedArray() ?: emptyArray()
                    showSuggestionsDialog(suggestionWords)
                }
            }

            override fun onFailure(call: Call<List<SpellCheckResponse>>, t: Throwable) {
                loadingProgressBar.visibility = View.GONE
                goButton.isEnabled = true
                Toast.makeText(this@MainActivity, "Spell check failed: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun showSuggestionsDialog(suggestions: Array<String>) {
        if (suggestions.isEmpty()) {
            Toast.makeText(this, "Incorrect spelling, and no suggestions found.", Toast.LENGTH_LONG).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Did you mean...?")
            .setItems(suggestions) { _, which ->
                val correctedWord = suggestions[which]
                startCardActivity(correctedWord)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun startCardActivity(word: String) {
        val intent = Intent(this, CardActivity::class.java).apply {
            putExtra(CardActivity.EXTRA_WORD, word)
            putExtra(CardActivity.EXTRA_MODE, CardActivity.MODE_GENERATE)
        }
        startActivity(intent)
    }
}