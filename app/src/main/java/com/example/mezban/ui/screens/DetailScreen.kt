package com.example.mezban.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PedalBike
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mezban.data.CartItem
import com.example.mezban.data.Dish
import com.example.mezban.data.Restaurant
import com.example.mezban.data.formatRs
import com.example.mezban.ui.components.DishRow
import com.example.mezban.ui.components.MezbanWhiteCard
import com.example.mezban.ui.components.RatingPill
import com.example.mezban.ui.components.SectionHeader
import com.example.mezban.ui.theme.MezbanColors

@Composable
fun DetailScreen(
    restaurant: Restaurant,
    isFavorite: Boolean,
    cart: Map<String, CartItem>,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onBookTable: () -> Unit,
    onAddDish: (Dish) -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(bottom = 140.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp)
                    .background(MezbanColors.Cream),
            ) {
                AsyncImage(
                    model = restaurant.image,
                    contentDescription = restaurant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FloatingCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        testTag = "detail_back_button",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FloatingCircleIconButton(
                            icon = Icons.Outlined.Share,
                            contentDescription = "Share restaurant",
                            onClick = onShare,
                            testTag = "detail_share_button",
                        )
                        FloatingCircleIconButton(
                            icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favourites" else "Add to favourites",
                            tint = if (isFavorite) MezbanColors.Clay else MezbanColors.Ink,
                            onClick = onToggleFavorite,
                            testTag = "detail_favorite_button",
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-34).dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color(0x163A2E1E),
                        spotColor = Color(0x163A2E1E),
                    ),
                shape = RoundedCornerShape(22.dp),
                color = MezbanColors.Card,
                border = BorderStroke(1.dp, MezbanColors.Line),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = restaurant.name,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                        RatingPill(rating = restaurant.rating, reviews = restaurant.reviews)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = restaurant.cuisines,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${restaurant.area}, Lahore · ${restaurant.distance} away",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DetailStatItem(
                            icon = Icons.Outlined.Schedule,
                            value = restaurant.time,
                            label = "Delivery",
                            modifier = Modifier.weight(1f),
                        )
                        VerticalStatDivider()
                        DetailStatItem(
                            icon = Icons.Outlined.PedalBike,
                            value = if (restaurant.fee == 0) "Free" else formatRs(restaurant.fee),
                            label = "Delivery fee",
                            modifier = Modifier.weight(1f),
                        )
                        VerticalStatDivider()
                        DetailStatItem(
                            icon = Icons.Outlined.ReceiptLong,
                            value = formatRs(restaurant.minOrder),
                            label = "Min. order",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (restaurant.offer != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MezbanColors.ClaySoft, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = MezbanColors.Clay,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = restaurant.offer,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MezbanColors.Clay,
                                ),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onBookTable)
                            .testTag("book_table_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = MezbanColors.Card,
                        border = BorderStroke(1.4.dp, MezbanColors.Green),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = MezbanColors.Green,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Book a table",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    color = MezbanColors.Green,
                                ),
                            )
                        }
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.offset(y = (-26).dp)) {
                SectionHeader(title = "Menu")
            }
            MezbanWhiteCard(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-26).dp),
                verticalPadding = 6.dp,
            ) {
                restaurant.menu.forEachIndexed { index, dish ->
                    DishRow(
                        dish = dish,
                        qty = cart[dish.id]?.qty ?: 0,
                        onAdd = { onAddDish(dish) },
                        onDecrement = { onUpdateQty(dish.id, -1) },
                        onIncrement = { onUpdateQty(dish.id, 1) },
                    )
                    if (index < restaurant.menu.lastIndex) {
                        HorizontalDivider(color = MezbanColors.Line)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Prices include GST. Please tell the restaurant about any allergies.",
                style = MaterialTheme.typography.bodySmall.copy(color = MezbanColors.Faint),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-16).dp)
                    .padding(horizontal = 32.dp),
            )
        }
    }
}

@Composable
private fun FloatingCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = MezbanColors.Ink,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(5.dp, CircleShape, ambientColor = Color(0x203A2E1E), spotColor = Color(0x203A2E1E))
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun DetailStatItem(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MezbanColors.Green,
            modifier = Modifier.size(17.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.SemiBold,
                color = MezbanColors.Faint,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun VerticalStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(38.dp)
            .background(MezbanColors.Line),
    )
}
