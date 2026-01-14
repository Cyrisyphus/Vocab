package com.example.vocab

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WordListAdapter(
    private var wordList: List<CardEntity>,
    private val onItemClicked: (CardEntity, Boolean) -> Unit // Boolean indicates if in delete mode
) : RecyclerView.Adapter<WordListAdapter.WordViewHolder>(), Filterable {

    private var wordListFiltered: List<CardEntity> = wordList
    // --- NEW: Properties for managing delete mode ---
    var isInDeleteMode = false
    val selectedItems = mutableSetOf<CardEntity>()

    class WordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val wordTextView: TextView = view.findViewById(R.id.wordTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val card = wordListFiltered[position]
        holder.wordTextView.text = card.word

        // --- NEW: Update the item's appearance based on if it's selected ---
        holder.itemView.isActivated = selectedItems.contains(card)

        // --- NEW: The click listener now handles both modes ---
        holder.itemView.setOnClickListener {
            onItemClicked(card, isInDeleteMode)
        }
    }

    // --- NEW: A function to toggle an item's selection state ---
    fun toggleSelection(card: CardEntity) {
        if (selectedItems.contains(card)) {
            selectedItems.remove(card)
        } else {
            selectedItems.add(card)
        }
        notifyDataSetChanged() // Refresh the list to show the change in selection
    }

    // --- NEW: A function to clear all selections ---
    fun clearSelections() {
        selectedItems.clear()
        notifyDataSetChanged()
    }


    override fun getItemCount(): Int {
        return wordListFiltered.size
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charString = constraint?.toString() ?: ""
                wordListFiltered = if (charString.isEmpty() || isInDeleteMode) { // Disable filter in delete mode
                    wordList
                } else {
                    val filteredList = ArrayList<CardEntity>()
                    wordList
                        .filter { it.word.contains(charString, true) }
                        .forEach { filteredList.add(it) }
                    filteredList
                }
                return FilterResults().apply { values = wordListFiltered }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                wordListFiltered = if (results?.values == null)
                    ArrayList()
                else
                    results.values as ArrayList<CardEntity>
                notifyDataSetChanged()
            }
        }
    }
}