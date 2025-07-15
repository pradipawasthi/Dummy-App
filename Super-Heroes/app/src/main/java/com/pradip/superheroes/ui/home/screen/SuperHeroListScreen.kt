package com.pradip.superheroes.ui.home.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pradip.superheroes.ui.common.EmptyListState
import com.pradip.superheroes.ui.common.EmptySearchState
import com.pradip.superheroes.ui.common.ErrorState
import com.pradip.superheroes.ui.common.LoadingState
import com.pradip.superheroes.ui.home.SuperHeroListViewModel
import com.pradip.superheroes.ui.theme.RedDark

@Composable
fun SuperHeroListScreen(
    viewModel: SuperHeroListViewModel = hiltViewModel(),
    onNavigateToDetails: (Int) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(RedDark)
                    .fillMaxWidth()
                    .padding(WindowInsets.statusBars.asPaddingValues())
                    .padding(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.width(8.dp))

                    SearchBar(
                        query = searchQuery,
                        onQueryChange = viewModel::updateSearchQuery,
                        onClearQuery = { viewModel.updateSearchQuery("") },
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Text("Cancel", color = Color.White)
                    }
                }
            }
        }
    ) { paddingValues ->

        when {
            uiState.isLoading -> {
                LoadingState(searchQuery, Modifier.padding(paddingValues))
            }

            uiState.error != null -> {
                ErrorState(
                    uiState.error ?: "Unknown Error",
                    viewModel::refresh,
                    Modifier.padding(paddingValues)
                )
            }

            uiState.superheroes.isEmpty() && searchQuery.isNotEmpty() -> {
                EmptySearchState(searchQuery, Modifier.padding(paddingValues))
            }

            uiState.superheroes.isEmpty() -> {
                EmptyListState(viewModel::refresh, Modifier.padding(paddingValues))
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .consumeWindowInsets(paddingValues),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.superheroes, key = { it.id }) { superhero ->
                        SuperHeroListItem(
                            superhero = superhero,
                            onClick = { onNavigateToDetails(superhero.id) }
                        )
                    }
                }
            }
        }
    }
}







