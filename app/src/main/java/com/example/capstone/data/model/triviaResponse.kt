package com.example.capstone.data.model

data class triviaResponse(
    val response_code: Int,
    val results: List<triviaItem>
)