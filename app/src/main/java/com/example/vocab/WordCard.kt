package com.example.vocab

import com.google.gson.annotations.SerializedName

data class WordCard(
    @SerializedName("pronunciation")
    val pronunciation: String,

    @SerializedName("definition")
    val definition: String,

    @SerializedName("synonyms")
    val synonyms: String,

    @SerializedName("exampleSentence1")
    val exampleSentence1: String,

    @SerializedName("exampleSentence2")
    val exampleSentence2: String
)