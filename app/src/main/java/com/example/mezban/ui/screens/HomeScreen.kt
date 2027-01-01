package com.example.mezban.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mezban.data.FoodCategory
import com.example.mezban.data.RestaurantRepository
import com.example.mezban.ui.MezbanUiState
import com.example.mezban.ui.components.AvatarBadge
import com.example.mezban.ui.components.RestaurantCard
import com.example.mezban.ui.components.SectionHeader
import com.example.mezban.ui.theme.MezbanColors

@Composable
fun HomeScreen(
    state: MezbanUiState,
    onLocationClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onSearchClick: () -> Unit,
    onCategorySelect: (String) -> Unit,
    onUsePromoClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onOpenRestaurant: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(top = 12.dp, bottom = 140.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onLocationClick)
                        .padding(vertical = 4.dp)
                        .testTag("delivery_location_button"),
                ) {
                    Text(
                        text = "DELIVER TO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            color = MezbanColors.Faint,
                        ),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MezbanColors.Clay,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = state.selectedAddress.area,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change delivery location",
                            tint = MezbanColors.Sub,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onNotificationsClick)
                        .testTag("notifications_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(MezbanColors.Card, CircleShape)
                            .border(1.dp, MezbanColors.Line, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = MezbanColors.Ink,
                            modifier = Modifier.size(19.dp),
                        )
                        if (state.unreadNotifications > 0) Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 9.dp)
                                .size(7.dp)
                                .background(MezbanColors.Clay, CircleShape)
                                .border(1.5.dp, Color.White, CircleShape),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onAvatarClick)
                        .testTag("home_avatar_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    AvatarBadge(initials = state.userInitials, size = 38.dp)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Assalam-o-Alaikum, ${state.firstName}",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "What are you craving today?",
                style = MaterialTheme.typography.bodyLarge.copy(color = MezbanColors.Sub),
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Spacer(modifier = Modifier.height(18.dp))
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
                    )
                    .clickable(onClick = onSearchClick)
                    .testTag("home_search_bar"),
                shape = RoundedCornerShape(16.dp),
                color = MezbanColors.Card,
                border = BorderStroke(1.dp, MezbanColors.Line),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MezbanColors.Faint,
                        modifier = Modifier.size(19.dp),
                    )
                    Text(
                        text = "Search biryani, burgers, restaurants…",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.sp,
                            color = MezbanColors.Faint,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MezbanColors.GreenSoft, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filters",
                            tint = MezbanColors.Green,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(RestaurantRepository.categories, key = { it.name }) { cat ->
                    CategoryChipItem(
                        category = cat,
                        active = state.category == cat.name,
                        onClick = { onCategorySelect(cat.name) },
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))
            PromoBannerCard(
                onUseCode = onUsePromoClick,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            SectionHeader(
                title = "Popular near you",
                action = "See all",
                onAction = onSeeAllClick,
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(state.popularRestaurants, key = { "pop_${it.id}" }) { r ->
                    RestaurantCard(
                        restaurant = r,
                        isFavorite = state.favorites.contains(r.id),
                        onClick = { onOpenRestaurant(r.id) },
                        onToggleFavorite = { onToggleFavorite(r.id) },
                        wide = true,
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = if (state.category == "All") "All restaurants" else "${state.category} near you",
            )
        }

        if (state.visibleRestaurants.isEmpty()) {
            item {
                Text(
                    text = "No restaurants in this category yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                )
            }
        } else {
            items(state.visibleRestaurants, key = { it.id }) { r ->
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

@Composable
private fun CategoryChipItem(
    category: FoodCategory,
    active: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("category_${category.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .border(
                    width = 2.dp,
                    color = if (active) MezbanColors.Green else Color.Transparent,
                    shape = CircleShape,
                )
                .padding(3.dp),
        ) {
            AsyncImage(
                model = category.image,
                contentDescription = category.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(MezbanColors.Cream),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (active) MezbanColors.Green else MezbanColors.Sub,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PromoBannerCard(
    onUseCode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0x3317452F),
                spotColor = Color(0x3317452F),
            ),
        shape = RoundedCornerShape(22.dp),
        color = MezbanColors.Green,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MEZBAN10",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MezbanColors.PromoGold,
                    ),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "10% off your first\nthree orders",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        color = Color.White,
                    ),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Use code MEZBAN10 at checkout · up to Rs. 400",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MezbanColors.PromoMuted,
                    ),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onUseCode)
                        .testTag("promo_use_code_button"),
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White,
                ) {
                    Text(
                        text = "Use code",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.5.sp,
                            color = MezbanColors.Green,
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            AsyncImage(
                model = RestaurantRepository.promoBannerImage,
                contentDescription = "Featured dishes",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 104.dp, height = 128.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MezbanColors.Cream),
            )
        }
    }
}
