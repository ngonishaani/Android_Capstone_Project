package com.example.capstone

import com.example.capstone.mvi.TriviaAction
import com.example.capstone.mvi.TriviaState
import com.example.capstone.mvi.UiState
import com.example.capstone.data.model.triviaItem
import com.example.capstone.mvi.triviaReducer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TriviaReducerTest {

    private val initialState = TriviaState()

    private val item = triviaItem(
        category = "Animals",
        type = "multiple",
        difficulty = "easy",
        question = "What is a dog?",
        correct_answer = "An animal",
        incorrect_answers = listOf("A plant", "A rock", "A car")
    )

    private val items = listOf(item)

    @Test
    fun fetchItems_setsLoadingState() {
        val result = triviaReducer(initialState, TriviaAction.FetchItems)

        assertEquals(UiState.Loading, result.uiState)
        assertNull(result.error)
    }

    @Test
    fun fetchItemsSuccess_setsSuccessStateWithItems() {
        val result = triviaReducer(initialState, TriviaAction.FetchItemsSuccess(items))

        assertEquals(UiState.Success(items), result.uiState)
        assertEquals(items, result.trivia)
        assertNull(result.error)
    }

    @Test
    fun fetchItemsSuccess_setsEmptyStateWhenListIsEmpty() {
        val result = triviaReducer(initialState, TriviaAction.FetchItemsSuccess(emptyList()))

        assertEquals(UiState.Empty, result.uiState)
        assertEquals(emptyList<triviaItem>(), result.trivia)
    }

    @Test
    fun fetchItemsError_setsErrorState() {
        val result = triviaReducer(initialState, TriviaAction.FetchItemsError("Network error"))

        assertEquals(UiState.Error("Network error"), result.uiState)
        assertEquals("Network error", result.error?.message)
    }

    @Test
    fun updateSelectedItem_setsSelectedTrivia() {
        val result = triviaReducer(initialState, TriviaAction.UpdateSelectedItem(item))

        assertEquals(item, result.selectedTrivia)
    }

    @Test
    fun updateSelectedItem_clearsSelectedTriviaWhenNull() {
        val stateWithItem = initialState.copy(selectedTrivia = item)
        val result = triviaReducer(stateWithItem, TriviaAction.UpdateSelectedItem(null))

        assertNull(result.selectedTrivia)
    }
}
