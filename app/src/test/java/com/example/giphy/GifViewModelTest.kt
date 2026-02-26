package com.example.giphy

import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GifViewModelTest {

    private val api: GiphyApi = mockk()
    private lateinit var viewModel: GifViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        viewModel = GifViewModel(api)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search updates gifs list`() = runTest {

        val fakeResponse = GiphyResponse(
            data = listOf(
                GifDto("1", "Test", ImagesDto(
                    FixedWidthDto("url"),
                    OriginalDto("url")
                ))
            )
        )

        coEvery { api.searchGifs(query = any(), limit = any(), offset = any()) } returns fakeResponse

        viewModel.search("cats")

        advanceUntilIdle() // advance coroutines

        assertEquals(1, viewModel.gifs.size)
        assertEquals("1", viewModel.gifs.first().id)
    }
    @Test
    fun `loadMore appends gifs`() = runTest {
        val firstPage = GiphyResponse(
            data = listOf(GifDto("1", "A", ImagesDto(FixedWidthDto("url1"), OriginalDto("url1"))))
        )
        val secondPage = GiphyResponse(
            data = listOf(GifDto("2", "B", ImagesDto(FixedWidthDto("url2"), OriginalDto("url2"))))
        )

        coEvery { api.searchGifs(query = "cats", limit = 20, offset = 0) } returns firstPage
        coEvery { api.searchGifs(query = "cats", limit = 20, offset = 20) } returns secondPage

        viewModel.search("cats")
        advanceUntilIdle()

        viewModel.loadMore()
        advanceUntilIdle()

        assertEquals(2, viewModel.gifs.size)
        assertEquals("1", viewModel.gifs[0].id)
        assertEquals("2", viewModel.gifs[1].id)
    }
    @Test
    fun `search sets errorMessage on failure`() = runTest {
        coEvery { api.searchGifs(query = any(), limit = any(), offset = any()) } throws Exception("Network error")

        viewModel.search("cats")
        advanceUntilIdle()

        assertEquals("Network error", viewModel.errorMessage)
        assertTrue(viewModel.gifs.isEmpty())
    }
}