package com.example.vocab

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class ReviewActivity : AppCompatActivity() {

    private lateinit var wordsRecyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var wordListAdapter: WordListAdapter
    private lateinit var selectButton: Button
    private lateinit var deleteButton: Button
    private var isInDeleteMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        // --- THIS IS THE NEW LINE ---
        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_arrow_back_large)

        wordsRecyclerView = findViewById(R.id.wordsRecyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        selectButton = findViewById(R.id.selectButton)
        deleteButton = findViewById(R.id.deleteButton)

        loadSavedCards()
        setupButtons()
    }

    private fun loadSavedCards(onFinished: () -> Unit = {}) {
        lifecycleScope.launch {
            val database = AppDatabase.getInstance(applicationContext)
            val savedCards = database.cardDao().getAllCards()

            runOnUiThread {
                wordListAdapter = WordListAdapter(savedCards) { clickedCard, isDeleteMode ->
                    if (isDeleteMode) {
                        wordListAdapter.toggleSelection(clickedCard)
                        updateDeleteUi()
                    } else {
                        val intent = Intent(this@ReviewActivity, CardActivity::class.java).apply {
                            val clickedIndex = savedCards.indexOf(clickedCard)
                            putExtra("EXTRA_WORD_LIST", ArrayList(savedCards))
                            putExtra("EXTRA_WORD_INDEX", clickedIndex)
                            putExtra(CardActivity.EXTRA_MODE, CardActivity.MODE_VIEW)
                        }
                        startActivity(intent)
                    }
                }
                wordsRecyclerView.adapter = wordListAdapter
                wordsRecyclerView.layoutManager = LinearLayoutManager(this@ReviewActivity)
                setupSearch()
                onFinished()
            }
        }
    }

    private fun setupButtons() {
        selectButton.setOnClickListener {
            isInDeleteMode = !isInDeleteMode
            wordListAdapter.isInDeleteMode = isInDeleteMode
            if (!isInDeleteMode) {
                wordListAdapter.clearSelections()
            }
            updateDeleteUi()
        }

        deleteButton.setOnClickListener {
            val itemsToDelete = wordListAdapter.selectedItems.toList()
            if (itemsToDelete.isNotEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle("Delete Words")
                    .setMessage("Are you sure you want to delete ${itemsToDelete.size} selected word(s)?")
                    .setPositiveButton("Delete") { _, _ ->
                        performDelete(itemsToDelete)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun performDelete(itemsToDelete: List<CardEntity>) {
        lifecycleScope.launch {
            val database = AppDatabase.getInstance(applicationContext)
            val wordsToDelete = itemsToDelete.map { it.word }
            database.cardDao().deleteCards(wordsToDelete)
            runOnUiThread {
                isInDeleteMode = false
                wordListAdapter.isInDeleteMode = false
                loadSavedCards {
                    updateDeleteUi()
                }
            }
        }
    }

    private fun updateDeleteUi() {
        if (isInDeleteMode) {
            selectButton.text = "Cancel"
            searchEditText.visibility = View.GONE
            deleteButton.visibility = View.VISIBLE
            deleteButton.isEnabled = wordListAdapter.selectedItems.isNotEmpty()
        } else {
            selectButton.text = "Select Words to Delete"
            searchEditText.visibility = View.VISIBLE
            deleteButton.visibility = View.GONE
        }
    }

    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                wordListAdapter.filter.filter(s)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}