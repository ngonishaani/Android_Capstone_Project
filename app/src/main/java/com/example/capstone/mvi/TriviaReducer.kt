package com.example.capstone.mvi

fun triviaReducer(state: TriviaState, action: TriviaAction): TriviaState {
    return when (action) {
        is TriviaAction.FetchItems -> {
            state.copy(uiState = UiState.Loading, error = null)
        }
        is TriviaAction.FetchItemsSuccess -> {
            state.copy(
                uiState = if (action.trivia.isEmpty()) UiState.Empty else UiState.Success(action.trivia),
                trivia = action.trivia,
                error = null
            )
        }
        is TriviaAction.FetchItemsError -> {
            state.copy(
                uiState = UiState.Error(action.error),
                error = Exception(action.error)
            )
        }
        is TriviaAction.UpdateSelectedItem -> {
            state.copy(selectedTrivia = action.item, selectedAnswer = null, answerRevealed = false)
        }
        is TriviaAction.SelectAnswer -> {
            state.copy(selectedAnswer = action.answer, answerRevealed = true)
        }
        is TriviaAction.ResetAnswer -> {
            state.copy(selectedAnswer = null, answerRevealed = false)
        }
        is TriviaAction.UpdateSearchQuery -> {
            state.copy(searchQuery = action.query)
        }
        is TriviaAction.UpdateSortOrder -> {
            state.copy(sortOrder = action.order)
        }
        is TriviaAction.UpdateDifficultyFilter -> {
            state.copy(difficultyFilter = action.difficulty)
        }
        is TriviaAction.ToggleFavorite -> {
            val key = action.item.question ?: return state
            val updated = if (key in state.favorites) state.favorites - key else state.favorites + key
            state.copy(favorites = updated)
        }
    }
}