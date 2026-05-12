package com.example.capstone.mvi

import com.example.capstone.data.model.triviaItem

sealed class TriviaAction {
    data object FetchItems : TriviaAction()
    data class FetchItemsSuccess(val trivia: List<triviaItem>) : TriviaAction()
    data class FetchItemsError(val error: String) : TriviaAction()
    data class UpdateSelectedItem(val item: triviaItem?) : TriviaAction()

    data class SelectAnswer(val answer: String) : TriviaAction()
    data object ResetAnswer : TriviaAction()

    data class UpdateSearchQuery(val query: String) : TriviaAction()
    data class UpdateSortOrder(val order: SortOrder) : TriviaAction()
    data class UpdateDifficultyFilter(val difficulty: String?) : TriviaAction()

    data class ToggleFavorite(val item: triviaItem) : TriviaAction()
}

enum class SortOrder {
    DEFAULT, DIFFICULTY_ASC, DIFFICULTY_DESC, CATEGORY
}