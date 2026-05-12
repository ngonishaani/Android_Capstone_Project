package com.example.capstone.data.repository

import com.example.capstone.data.local.TriviaDao
import com.example.capstone.data.local.TriviaEntity
import com.example.capstone.data.model.triviaItem
import com.example.capstone.data.network.ApiService

class triviaRepository(
    private val api: ApiService,
    private val dao: TriviaDao
) {

    suspend fun refreshHomeScreen(): List<triviaItem> {
        val localData = dao.getAllTrivia()

        if (localData.isNotEmpty()) {
            return localData.map {
                triviaItem(
                    question = it.question,
                    category = it.category,
                    difficulty = it.difficulty,
                    correct_answer = it.correct_answer,
                    type = it.type,
                    incorrect_answers = it.incorrect_answers.split(",")
                )
            }
        }

        val response = api.getTrivia()
        val results = response.results ?: emptyList()

        dao.deleteAll()
        dao.insertAll(
            results.map {
                TriviaEntity(
                    question = it.question ?: "",
                    category = it.category ?: "",
                    difficulty = it.difficulty ?: "",
                    correct_answer = it.correct_answer ?: "",
                    type = it.type ?: "",
                    incorrect_answers = it.incorrect_answers?.joinToString(",") ?: ""
                )
            }
        )

        return dao.getAllTrivia().map {
            triviaItem(
                question = it.question,
                category = it.category,
                difficulty = it.difficulty,
                correct_answer = it.correct_answer,
                type = it.type,
                incorrect_answers = it.incorrect_answers.split(",")
            )
        }
    }

    suspend fun refreshDetailsScreen(selectedItem: triviaItem): triviaItem {
        return selectedItem
    }
}