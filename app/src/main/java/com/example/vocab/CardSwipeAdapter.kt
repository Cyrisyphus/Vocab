package com.example.vocab

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class CardSwipeAdapter(
    fragmentActivity: FragmentActivity,
    private val cards: List<CardEntity>,
    // --- NEW: The adapter now needs to know the mode ---
    private val mode: String
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return cards.size
    }

    override fun createFragment(position: Int): Fragment {
        val card = cards[position]
        // --- MODIFIED: We now pass the mode along with the card data ---
        return CardDetailFragment.newInstance(card, mode)
    }
}