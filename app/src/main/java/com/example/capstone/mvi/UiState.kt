package com.example.capstone.mvi

import com.example.capstone.data.model.triviaItem

sealed class UiState {

    object Loading : UiState()

    data class Success(
        val data: List<triviaItem>
    ) : UiState()

    data class Error(
        val message: String
    ) : UiState()

    object Empty : UiState()
}