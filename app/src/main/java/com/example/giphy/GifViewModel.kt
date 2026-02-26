package com.example.giphy

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class GifViewModel(
    private val api: GiphyApi = RetrofitInstance.api
) : ViewModel() {

    var gifs by mutableStateOf<List<GifDto>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var offset = 0
    private var currentQuery = "cats"

    fun search(query: String) {
        currentQuery = query
        offset = 0
        fetch(reset = true)
    }

    fun loadMore() {
        fetch(reset = false)
    }

    private fun fetch(reset: Boolean) {
        viewModelScope.launch {
            loading = true
            try {
                val response = api.searchGifs(
                    query = currentQuery,
                    limit = 20,
                    offset = offset
                )

                if (reset) {
                    gifs = response.data
                } else {
                    gifs = gifs + response.data
                }

                offset += 20
                errorMessage = null
            } catch (e: Exception) {
                errorMessage = e.message
            }
            loading = false
        }
    }
}