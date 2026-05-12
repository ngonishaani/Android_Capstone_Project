package com.example.capstone.data.model

data class triviaItem(
    val category: String?,
    val type: String?,
    val difficulty: String?,
    val question: String?,
    val correct_answer: String?,
    val incorrect_answers: List<String>?
)