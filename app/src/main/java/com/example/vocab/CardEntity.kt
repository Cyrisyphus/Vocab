package com.example.vocab

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "saved_cards")
data class CardEntity(
    @PrimaryKey
    val word: String,
    val pronunciation: String,
    val definition: String,
    val synonyms: String,
    val exampleSentence1: String,
    val exampleSentence2: String
) : Serializable // Add this one part to the end