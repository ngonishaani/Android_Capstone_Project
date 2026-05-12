package com.example.capstone

import com.example.capstone.data.local.TriviaDao
import com.example.capstone.data.local.TriviaEntity
import com.example.capstone.data.model.triviaItem
import com.example.capstone.data.model.triviaResponse
import com.example.capstone.data.network.ApiService
import com.example.capstone.data.repository.triviaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TriviaRepositoryTest {

    private lateinit var repo: triviaRepository
    private lateinit var api: ApiService
    private lateinit var dao: TriviaDao

    private val fakeEntity = TriviaEntity(
        question = "What is a dog?",
        category = "Animals",
        difficulty = "easy",
        correct_answer = "An animal",
        type = "multiple",
        incorrect_answers = "A plant,A rock,A car"
    )

    private val fakeItem = triviaItem(
        question = "What is a dog?",
        category = "Animals",
        difficulty = "easy",
        correct_answer = "An animal",
        type = "multiple",
        incorrect_answers = listOf("A plant", "A rock", "A car")
    )

    @Before
    fun setUp() {
        api = mockk()
        dao = mockk()
        repo = triviaRepository(api, dao)
    }

    @Test
    fun refreshHomeScreen_returnsLocalDataWhenCacheIsNotEmpty() = runTest {
        coEvery { dao.getAllTrivia() } returns listOf(fakeEntity)

        val result = repo.refreshHomeScreen()

        assertEquals(listOf(fakeItem), result)
        coVerify(exactly = 0) { api.getTrivia() }
    }

    @Test
    fun refreshHomeScreen_fetchesFromApiWhenCacheIsEmpty() = runTest {
        coEvery { dao.getAllTrivia() } returnsMany listOf(emptyList(), listOf(fakeEntity))
        coEvery { dao.deleteAll() } returns Unit
        coEvery { dao.insertAll(any()) } returns Unit
        coEvery { api.getTrivia() } returns triviaResponse(response_code = 0, results = listOf(fakeItem))

        val result = repo.refreshHomeScreen()

        assertEquals(listOf(fakeItem), result)
        coVerify { api.getTrivia() }
        coVerify { dao.deleteAll() }
        coVerify { dao.insertAll(any()) }
    }

    @Test
    fun refreshDetailsScreen_returnsSameItem() = runTest {
        val result = repo.refreshDetailsScreen(fakeItem)

        assertEquals(fakeItem, result)
    }
}
