package com.example.vocab

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch

class CardDetailFragment : Fragment() {

    private lateinit var card: CardEntity
    private var mode: String = CardActivity.MODE_VIEW

    private lateinit var wordTitleTextView: TextView
    private lateinit var pronunciationTextView: TextView
    private lateinit var definitionTextView: TextView
    private lateinit var synonymsTextView: TextView
    private lateinit var example1TextView: TextView
    private lateinit var example2TextView: TextView
    private lateinit var refreshIcons: List<ImageView>

    // --- NEW: A set to store all unique sentences that have been displayed ---
    private val displayedSentences = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            card = it.getSerializable("CARD_DATA") as CardEntity
            mode = it.getString("CARD_MODE", CardActivity.MODE_VIEW)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_card_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        updateUiWithCard(card)

        if (mode == CardActivity.MODE_GENERATE) {
            setupRefreshListeners()
            refreshIcons.forEach { it.visibility = View.VISIBLE }
        } else {
            refreshIcons.forEach { it.visibility = View.GONE }
        }
    }

    private fun initializeViews(view: View) {
        wordTitleTextView = view.findViewById(R.id.wordTitleTextView)
        pronunciationTextView = view.findViewById(R.id.pronunciationTextView)
        definitionTextView = view.findViewById(R.id.definitionTextView)
        synonymsTextView = view.findViewById(R.id.synonymsTextView)
        example1TextView = view.findViewById(R.id.example1TextView)
        example2TextView = view.findViewById(R.id.example2TextView)
        refreshIcons = listOf(
            view.findViewById(R.id.refreshPronunciation),
            view.findViewById(R.id.refreshDefinition),
            view.findViewById(R.id.refreshSynonyms),
            view.findViewById(R.id.refreshExample1),
            view.findViewById(R.id.refreshExample2)
        )
    }

    // --- MODIFIED: This function now passes the list of existing sentences ---
    private fun setupRefreshListeners() {
        val word = card.word
        refreshIcons[0].setOnClickListener { regenerateField(pronunciationTextView) { AiPrompts.regeneratePronunciationPrompt(word) } }
        refreshIcons[1].setOnClickListener { regenerateField(definitionTextView) { AiPrompts.regenerateDefinitionPrompt(word) } }
        refreshIcons[2].setOnClickListener { regenerateField(synonymsTextView) { AiPrompts.regenerateSynonymsPrompt(word) } }
        // For sentences, we now collect all displayed sentences and pass them to the prompt
        refreshIcons[3].setOnClickListener { regenerateField(example1TextView) { AiPrompts.regenerateExampleSentencePrompt(word, displayedSentences.toList()) } }
        refreshIcons[4].setOnClickListener { regenerateField(example2TextView) { AiPrompts.regenerateExampleSentencePrompt(word, displayedSentences.toList()) } }
    }

    // --- MODIFIED: This function now adds newly generated sentences to our history ---
    private fun regenerateField(textViewToUpdate: TextView, promptFunction: () -> String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val generativeModel = GenerativeModel(
                    modelName = "gemini-flash-latest",
                    apiKey = BuildConfig.GEMINI_API_KEY
                )
                val response = generativeModel.generateContent(promptFunction())
                val newText = response.text?.trim()
                if (newText != null) {
                    // If we are updating a sentence field, add the new sentence to our set
                    if (textViewToUpdate == example1TextView || textViewToUpdate == example2TextView) {
                        displayedSentences.add(newText)
                    }
                    textViewToUpdate.text = newText
                } else {
                    Toast.makeText(requireContext(), "AI returned an empty response.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error regenerating field: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun getCurrentCardData(): CardEntity {
        return CardEntity(
            word = wordTitleTextView.text.toString(),
            pronunciation = pronunciationTextView.text.toString(),
            definition = definitionTextView.text.toString(),
            synonyms = synonymsTextView.text.toString(),
            exampleSentence1 = example1TextView.text.toString(),
            exampleSentence2 = example2TextView.text.toString()
        )
    }

    // --- MODIFIED: This function now initializes our sentence history ---
    private fun updateUiWithCard(card: CardEntity) {
        wordTitleTextView.text = card.word
        pronunciationTextView.text = card.pronunciation
        definitionTextView.text = card.definition
        synonymsTextView.text = card.synonyms
        example1TextView.text = card.exampleSentence1
        example2TextView.text = card.exampleSentence2

        // Add the initial sentences to our history set
        displayedSentences.clear()
        displayedSentences.add(card.exampleSentence1)
        displayedSentences.add(card.exampleSentence2)
    }

    companion object {
        fun newInstance(card: CardEntity, mode: String) =
            CardDetailFragment().apply {
                arguments = Bundle().apply {
                    putSerializable("CARD_DATA", card)
                    putString("CARD_MODE", mode)
                }
            }
    }
}