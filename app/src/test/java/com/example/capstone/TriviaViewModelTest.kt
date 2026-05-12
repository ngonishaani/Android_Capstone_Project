package com.example.capstone

import com.example.capstone.mvi.UiState
import com.example.capstone.data.model.triviaItem
import com.example.capstone.data.model.triviaResponse
import com.example.capstone.data.network.ApiService
import com.example.capstone.data.repository.triviaRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

val fakeItems = listOf(
    triviaItem(
        category = "Animals",
        type = "multiple",
        difficulty = "easy",
        question = "What is a dog?",
        correct_answer = "An animal",
        incorrect_answers = listOf("A plant", "A rock", "A car")
    ),
    triviaItem(
        category = "Animals",
        type = "multiple",
        difficulty = "medium",
        question = "What is a cat?",
        correct_answer = "A feline",
        incorrect_answers = listOf("A canine", "A reptile", "A fish")
    )
)

class FakeApiService : ApiService {
    override suspend fun getTrivia(): triviaResponse {
        return triviaResponse(response_code = 0, results = fakeItems)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TriviaViewModelTest {

    private lateinit var viewModel: triviaViewModel
    private lateinit var repo: triviaRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repo = mockk()
        coEvery { repo.refreshHomeScreen() } returns fakeItems
        viewModel = triviaViewModel(repo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun refreshHomeScreen_setsItemsToWhatApiReturns() = runTest {
        coEvery { repo.refreshHomeScreen() } returns fakeItems

        viewModel.refreshHomeScreen()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(fakeItems, state.trivia)
        assertEquals(UiState.Success(fakeItems), state.uiState)
    }

    @Test
    fun refreshHomeScreen_setsLoadingStateFirst() = runTest {
        coEvery { repo.refreshHomeScreen() } returns fakeItems

        viewModel.refreshHomeScreen()

        assertEquals(UiState.Loading, viewModel.state.value.uiState)
    }

    @Test
    fun refreshHomeScreen_setsErrorStateOnException() = runTest {
        coEvery { repo.refreshHomeScreen() } throws Exception("Network error")

        viewModel.refreshHomeScreen()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(UiState.Error("Network error"), state.uiState)
    }

    @Test
    fun refreshHomeScreen_setsEmptyStateWhenApiReturnsEmptyList() = runTest {
        coEvery { repo.refreshHomeScreen() } returns emptyList()

        viewModel.refreshHomeScreen()
        advanceUntilIdle()

        assertEquals(UiState.Empty, viewModel.state.value.uiState)
    }

    @Test
    fun selectTrivia_updatesSelectedTriviaInState() = runTest {
        advanceUntilIdle()

        val item = fakeItems[0]
        viewModel.selectTrivia(item)

        assertEquals(item, viewModel.state.value.selectedTrivia)
    }

    @Test
    fun refreshDetailsScreen_updatesSelectedTrivia() = runTest {
        advanceUntilIdle()

        val item = fakeItems[0]
        coEvery { repo.refreshDetailsScreen(item) } returns item
        viewModel.selectTrivia(item)
        viewModel.refreshDetailsScreen()
        advanceUntilIdle()

        assertEquals(item, viewModel.state.value.selectedTrivia)
    }

    @Test
    fun refreshDetailsScreen_doesNothingWhenNoItemSelected() = runTest {
        advanceUntilIdle()

        viewModel.refreshDetailsScreen()
        advanceUntilIdle()

        assertNull(viewModel.state.value.selectedTrivia)
    }
}
