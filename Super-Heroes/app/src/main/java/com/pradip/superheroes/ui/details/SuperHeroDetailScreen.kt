package com.pradip.superheroes.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.pradip.domain.model.SuperHero
import com.pradip.superheroes.R
import com.pradip.superheroes.ui.theme.RedDark


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperHeroDetailScreen(
    superheroId: Int,
    navigateUp: () -> Unit,
    viewModel: SuperHeroDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(superheroId) {
        viewModel.loadSuperHero(superheroId)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top Bar
        TopAppBar(
            title = {
                Text(
                    text = uiState.superhero?.name ?: "Loading...",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            navigationIcon = {
                IconButton(onClick = { navigateUp() }) {
                    Icon(
                        Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Red,
                titleContentColor = Color.Red
            )
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RedDark)
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Error: ${uiState.error}",
                            color = Color.Red,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.retry(superheroId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RedDark
                            )
                        ) {
                            Text("Retry", color = Color.White)
                        }
                    }
                }
            }

            uiState.superhero != null -> {
                SuperHeroDetailContent(uiState.superhero!!)
            }
        }
    }
}

@Composable
fun SuperHeroDetailContent(superhero: SuperHero) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(superhero.images.lg)
                        .crossfade(true)
                        .placeholder(com.pradip.superheroes.R.drawable.placeholder_avatar)
                        .error(R.drawable.placeholder_avatar)
                        .build(),
                    contentDescription = superhero.name,
                    modifier = Modifier
                        .size(200.dp)
                        .shadow(elevation = 4.dp, shape = CircleShape, clip = false)
                        .background(Color.White, CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = superhero.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                if (superhero.biography.fullName.isNotBlank() &&
                    superhero.biography.fullName != superhero.name
                ) {
                    Text(
                        text = superhero.biography.fullName,
                        fontSize = 18.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            // Biography Section
            DetailSection(
                title = "Biography",
                content = {
                    DetailRow("Publisher", superhero.biography.publisher ?: "")
                    DetailRow("First Appearance", superhero.biography.firstAppearance)
                    DetailRow(
                        "Alignment",
                        superhero.biography.alignment.replaceFirstChar { it.uppercase() })
                    if (superhero.biography.placeOfBirth != "-") {
                        DetailRow("Place of Birth", superhero.biography.placeOfBirth)
                    }
                }
            )
        }

        item {
            // Appearance Section
            DetailSection(
                title = "Appearance",
                content = {
                    DetailRow("Gender", superhero.appearance.gender)
                    DetailRow("Race", superhero.appearance.race ?: "")
                    if (superhero.appearance.height.isNotEmpty()) {
                        DetailRow("Height", superhero.appearance.height.joinToString(" / "))
                    }
                    if (superhero.appearance.weight.isNotEmpty()) {
                        DetailRow("Weight", superhero.appearance.weight.joinToString(" / "))
                    }
                    DetailRow("Eye Color", superhero.appearance.eyeColor)
                    DetailRow("Hair Color", superhero.appearance.hairColor)
                }
            )
        }

        item {
            // Power Stats Section
            DetailSection(
                title = "Power Stats",
                content = {
                    PowerStatBar("Intelligence", superhero.powerStats.intelligence)
                    PowerStatBar("Strength", superhero.powerStats.strength)
                    PowerStatBar("Speed", superhero.powerStats.speed)
                    PowerStatBar("Durability", superhero.powerStats.durability)
                    PowerStatBar("Power", superhero.powerStats.power)
                    PowerStatBar("Combat", superhero.powerStats.combat)
                }
            )
        }
    }
}