package com.example.vocab

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface SpellCheckService {
    // This defines a GET request to the 'words' endpoint of the API
    // The query parameter 'sp' will be the word we want to check
    @GET("words")
    fun checkSpelling(@Query("sp") word: String): Call<List<SpellCheckResponse>>
}