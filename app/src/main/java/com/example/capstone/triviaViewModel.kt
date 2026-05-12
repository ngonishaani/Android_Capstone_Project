package com.example.capstone

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.capstone.data.model.triviaItem
import com.example.capstone.data.repository.triviaRepository
import com.example.capstone.mvi.SortOrder
import com.example.capstone.mvi.TriviaAction
import com.example.capstone.mvi.TriviaState
import com.example.capstone.mvi.triviaReducer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "TriviaAnalytics"

class triviaViewModel(private val repo: triviaRepository) : ViewModel() {

    private val _state = MutableStateFlow(TriviaState())
    val state: StateFlow<TriviaState> = _state.asStateFlow()

    var isLoading by mutableStateOf(false)
        private set

    private fun fireAction(action: TriviaAction) {
        _state.value = triviaReducer(state = _state.value, action)
    }

    fun refreshHomeScreen() {
        fireAction(TriviaAction.FetchItems)
        viewModelScope.launch {
            isLoading = true
            Log.d(TAG, "EVENT: home_screen_refresh_started")
            try {
                val result = repo.refreshHomeScreen()
                fireAction(TriviaAction.FetchItemsSuccess(result))
                Log.d(TAG, "EVENT: home_screen_loaded items=${result.size}")
            } catch (e: Exception) {
                fireAction(TriviaAction.FetchItemsError(e.message ?: "Unknown error"))
                Log.e(TAG, "ERROR: home_screen_load_failed msg=${e.message}")
            }
            isLoading = false
        }
    }

    fun selectTrivia(item: triviaItem) {
        fireAction(TriviaAction.UpdateSelectedItem(item))
        Log.d(TAG, "EVENT: question_selected q=${item.question?.take(40)}")
    }

    fun refreshDetailsScreen() {
        viewModelScope.launch {
            val updatedTrivia = repo.refreshDetailsScreen(
                _state.value.selectedTrivia ?: return@launch
            )
            fireAction(TriviaAction.UpdateSelectedItem(updatedTrivia))
        }
    }

    fun selectAnswer(answer: String) {
        val correct = _state.value.selectedTrivia?.correct_answer
        val isCorrect = answer == correct
        fireAction(TriviaAction.SelectAnswer(answer))
        Log.d(TAG, "EVENT: answer_selected correct=$isCorrect")
    }

    fun resetAnswer() {
        fireAction(TriviaAction.ResetAnswer)
    }

    fun updateSearchQuery(query: String) {
        fireAction(TriviaAction.UpdateSearchQuery(query))
        Log.d(TAG, "EVENT: search_query_changed q=$query")
    }

    fun updateSortOrder(order: SortOrder) {
        fireAction(TriviaAction.UpdateSortOrder(order))
        Log.d(TAG, "EVENT: sort_order_changed order=$order")
    }

    fun updateDifficultyFilter(difficulty: String?) {
        fireAction(TriviaAction.UpdateDifficultyFilter(difficulty))
        Log.d(TAG, "EVENT: difficulty_filter_changed filter=$difficulty")
    }

    fun toggleFavorite(item: triviaItem) {
        val wasFav = item.question in _state.value.favorites
        fireAction(TriviaAction.ToggleFavorite(item))
        Log.d(TAG, "EVENT: favorite_toggled action=${if (wasFav) "removed" else "added"}")
    }

    fun isFavorite(item: triviaItem): Boolean = item.question in _state.value.favorites

    init {
        refreshHomeScreen()
    }
}

class triviaViewModelFactory(private val repo: triviaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(triviaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return triviaViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}