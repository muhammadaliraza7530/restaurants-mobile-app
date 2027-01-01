package com.example.mezban.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mezban.data.Dish
import com.example.mezban.data.Restaurant
import com.example.mezban.data.RestaurantRepository
import com.example.mezban.ui.MezbanUiState
import com.example.mezban.ui.components.DishRow
import com.example.mezban.ui.components.EmptyStateBox
import com.example.mezban.ui.components.MezbanWhiteCard
import com.example.mezban.ui.components.RestaurantCard
import com.example.mezban.ui.components.SectionHeader
import com.example.mezban.ui.theme.MezbanColors

@Composable
fun ExploreScreen(
    state: MezbanUiState,
    onQueryChange: (String) -> Unit,
    onToggleFilter: (String) -> Unit,
    onOpenRestaurant: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddDish: (Restaurant, Dish) -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchDishes = state.searchDishes
    val searchRestaurants = state.searchRestaurants

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(top = 14.dp, bottom = 140.dp),
    ) {
        item {
            Text(
                text = "Explore",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Find a restaurant or a dish you love.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.sp,
                    color = MezbanColors.Sub,
                ),
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(52.dp)
                    .shadow(
                        elevation = 5.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color(0x123A2E1E),
                        spotColor = Color(0x123A2E1E),
                    ),
                shape = RoundedCornerShape(16.dp),
                color = MezbanColors.Card,
                border = BorderStroke(1.dp, MezbanColors.Line),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MezbanColors.Faint,
                        modifier = Modifier.size(19.dp),
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (state.query.isEmpty()) {
                            Text(
                                text = "Search dishes and restaurants…",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = MezbanColors.Faint,
                                ),
                            )
                        }
                        BasicTextField(
                            value = state.query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MezbanColors.Ink,
                            ),
                            cursorBrush = SolidColor(MezbanColors.Green),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explore_search_input"),
                        )
                    }
                    if (state.query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onQueryChange("") }
                                .testTag("clear_search_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = "Clear search",
                                tint = MezbanColors.Faint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(RestaurantRepository.filterOptions, key = { it }) { filter ->
                    val active = state.filters.contains(filter)
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onToggleFilter(filter) }
                            .testTag("filter_${filter.lowercase().replace(" ", "_")}"),
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) MezbanColors.Green else MezbanColors.Card,
                        border = BorderStroke(
                            1.dp,
                            if (active) MezbanColors.Green else MezbanColors.Line,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                            Text(
                                text = filter,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MezbanColors.Ink,
                                ),
                            )
                        }
                    }
                }
            }
        }

        if (searchDishes.isNotEmpty()) {
            item {
                SectionHeader(title = "Dishes")
                MezbanWhiteCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalPadding = 6.dp,
                ) {
                    searchDishes.forEachIndexed { index, entry ->
                        Column {
                            Text(
                                text = "${entry.restaurant.name} · ${entry.restaurant.area}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    color = MezbanColors.Clay,
                                ),
                                modifier = Modifier.padding(top = 12.dp),
                            )
                            DishRow(
                                dish = entry.dish,
                                qty = state.cart[entry.dish.id]?.qty ?: 0,
                                onAdd = { onAddDish(entry.restaurant, entry.dish) },
                                onDecrement = { onUpdateQty(entry.dish.id, -1) },
                                onIncrement = { onUpdateQty(entry.dish.id, 1) },
                            )
                            if (index < searchDishes.lastIndex) {
                                HorizontalDivider(color = MezbanColors.Line)
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = if (state.query.isNotBlank()) "Restaurants" else "Recommended for you",
            )
        }

        if (searchRestaurants.isEmpty() && searchDishes.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.Search,
                    title = "Nothing found for “${state.query}”",
                    subtitle = "Try “biryani”, “burger” or a restaurant name.",
                )
            }
        } else {
            items(searchRestaurants, key = { "exp_${it.id}" }) { r ->
                RestaurantCard(
                    restaurant = r,
                    isFavorite = state.favorites.contains(r.id),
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
