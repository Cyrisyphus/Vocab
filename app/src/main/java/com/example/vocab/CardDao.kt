package com.example.vocab

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CardDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CardEntity)

    @Query("SELECT * FROM saved_cards ORDER BY word ASC")
    suspend fun getAllCards(): List<CardEntity>

    @Query("SELECT * FROM saved_cards WHERE word = :word LIMIT 1")
    suspend fun getCardByWord(word: String): CardEntity?

    // --- NEW DELETE FUNCTION ---
    @Query("DELETE FROM saved_cards WHERE word IN (:words)")
    suspend fun deleteCards(words: List<String>)
}