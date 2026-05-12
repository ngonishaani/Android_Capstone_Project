package com.example.capstone.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trivia")
data class TriviaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val question: String,
    val category: String,
    val difficulty: String,
    val correct_answer: String,
    val type: String,
    val incorrect_answers: String
)
