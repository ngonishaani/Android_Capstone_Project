package com.example.capstone.mvi

import com.example.capstone.data.model.triviaItem

data class TriviaState(
    val uiState: UiState = UiState.Loading,
    val selectedTrivia: triviaItem? = null,
    val trivia: List<triviaItem>? = null,
    val error: Exception? = null,

    val selectedAnswer: String? = null,
    val answerRevealed: Boolean = false,

    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.DEFAULT,
    val difficultyFilter: String? = null,

    val favorites: Set<String> = emptySet()
) {
    val filteredTrivia: List<triviaItem>
        get() {
            var list = trivia ?: return emptyList()
            if (searchQuery.isNotBlank()) {
                list = list.filter {
                    it.question?.contains(searchQuery, ignoreCase = true) == true ||
                            it.category?.contains(searchQuery, ignoreCase = true) == true
                }
            }
            if (difficultyFilter != null) {
                list = list.filter {
                    it.difficulty?.lowercase() == difficultyFilter.lowercase()
                }
            }
            list = when (sortOrder) {
                SortOrder.DEFAULT         -> list
                SortOrder.DIFFICULTY_ASC  -> list.sortedBy { difficultyRank(it.difficulty) }
                SortOrder.DIFFICULTY_DESC -> list.sortedByDescending { difficultyRank(it.difficulty) }
                SortOrder.CATEGORY        -> list.sortedBy { it.category }
            }
            return list
        }

    private fun difficultyRank(difficulty: String?) = when (difficulty?.lowercase()) {
        "easy"   -> 0
        "medium" -> 1
        "hard"   -> 2
        else     -> 3
    }
}