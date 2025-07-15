package com.pradip.superheroes.ui.home.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.pradip.domain.model.SuperHero
import com.pradip.superheroes.R
import com.pradip.superheroes.ui.theme.RedDark

@Composable
fun SuperHeroListItem(
    superhero: SuperHero,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Image
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(superhero.images.sm)
                    .crossfade(true)
                    .placeholder(R.drawable.placeholder_avatar)
                    .error(R.drawable.placeholder_avatar)
                    .build(),
                contentDescription = superhero.name,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = superhero.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = RedDark
                )

                if (superhero.biography.fullName.isNotBlank() &&
                    superhero.biography.fullName != superhero.name
                ) {
                    Text(
                        text = superhero.biography.fullName,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // line separator
        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
    }
}