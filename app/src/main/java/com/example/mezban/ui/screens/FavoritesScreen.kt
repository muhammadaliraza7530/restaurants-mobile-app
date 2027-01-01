package com.example.mezban.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mezban.ui.MezbanUiState
import com.example.mezban.ui.components.EmptyStateBox
import com.example.mezban.ui.components.RestaurantCard
import com.example.mezban.ui.theme.MezbanColors

@Composable
fun FavoritesScreen(
    state: MezbanUiState,
    onOpenRestaurant: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val favorites = state.favoriteRestaurants

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(top = 14.dp, bottom = 140.dp),
    ) {
        item {
            Text(
                text = "Favourites",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Places you keep coming back to.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.sp,
                    color = MezbanColors.Sub,
                ),
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        if (favorites.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "No favourites yet",
                    subtitle = "Tap the heart on any restaurant to save it here.",
                )
            }
        } else {
            items(favorites, key = { "fav_${it.id}" }) { r ->
                RestaurantCard(
                    restaurant = r,
                    isFavorite = true,
                    onClick = { onOpenRestaurant(r.id) },
                    onToggleFavorite = { onToggleFavorite(r.id) },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}
