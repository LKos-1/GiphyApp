package com.example.giphy

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            val viewModel: GifViewModel = viewModel()

            val gifs by viewModel::gifs
            val loading by viewModel::loading
            val errorMessage by viewModel::errorMessage

            var searchQuery by remember { mutableStateOf("") }
            val coroutineScope = rememberCoroutineScope()
            var searchJob by remember { mutableStateOf<Job?>(null) }

            val gridState = rememberLazyGridState()

            val configuration = LocalConfiguration.current
            val gridColumns =
                if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 3 else 2

            Column(modifier = Modifier.fillMaxSize()) {

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { newQuery ->
                        searchQuery = newQuery
                        searchJob?.cancel()

                        searchJob = coroutineScope.launch {
                            delay(500)
                            if (searchQuery.isNotBlank()) {
                                viewModel.search(searchQuery)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    placeholder = { Text("Search GIFs...") }
                )

                if (loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                errorMessage?.let {
                    Text(
                        text = "Error: $it",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(gridColumns),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(gifs) { gif ->
                        AsyncImage(
                            model = gif.images.fixedWidth.url,
                            contentDescription = gif.title,
                            modifier = Modifier
                                .height(150.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val intent = Intent(
                                        this@MainActivity,
                                        DetailActivity::class.java
                                    )
                                    intent.putExtra("GIF_URL", gif.images.original.url)
                                    startActivity(intent)
                                }
                        )
                    }
                }
            }

            LaunchedEffect(gridState) {
                snapshotFlow {
                    gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                }.collect { lastVisibleIndex ->

                    if (
                        lastVisibleIndex != null &&
                        lastVisibleIndex >= gifs.lastIndex - 2 &&
                        !loading
                    ) {
                        viewModel.loadMore()
                    }
                }
            }

            LaunchedEffect(Unit) {
                viewModel.search(searchQuery)
            }
        }
    }
}
