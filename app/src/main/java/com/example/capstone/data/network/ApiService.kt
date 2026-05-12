package com.example.capstone.data.network

import com.example.capstone.data.model.triviaResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET




interface ApiService {
    @GET(value = "api.php?amount=10&category=27")
    suspend fun getTrivia(): triviaResponse

}

val service: ApiService = Retrofit.Builder()
    .baseUrl("https://opentdb.com/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()
    .create(ApiService::class.java)




