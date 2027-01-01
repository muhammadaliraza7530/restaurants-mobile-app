package com.example.mezban.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PedalBike
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mezban.data.Dish
import com.example.mezban.data.Restaurant
import com.example.mezban.data.formatRs
import com.example.mezban.ui.theme.MezbanColors
import java.util.Locale

@Composable
fun RatingPill(
    rating: Double,
    reviews: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(MezbanColors.Green, RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(11.dp),
        )
        val ratingText = String.format(Locale.US, "%.1f", rating)
        Text(
            text = if (reviews != null) "$ratingText ($reviews)" else ratingText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            ),
        )
    }
}

@Composable
fun FavoriteHeartButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    lightOnImage: Boolean = false,
    testTag: String = "favorite_button",
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onToggle)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(
                    color = if (lightOnImage) MezbanColors.LightHeartScrim else MezbanColors.Card,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove from favourites" else "Add to favourites",
                tint = when {
                    isFavorite -> MezbanColors.Clay
                    lightOnImage -> Color.White
                    else -> MezbanColors.Ink
                },
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun RestaurantCard(
    restaurant: Restaurant,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
) {
    val imageHeight: Dp = if (wide) 150.dp else 168.dp
    Surface(
        modifier = modifier
            .then(if (wide) Modifier.width(272.dp) else Modifier.fillMaxWidth())
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color(0x143A2E1E),
                spotColor = Color(0x143A2E1E),
            )
            .clickable(onClick = onClick)
            .testTag("restaurant_card_${restaurant.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MezbanColors.Card,
        border = BorderStroke(1.dp, MezbanColors.Line),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .background(MezbanColors.Cream),
            ) {
                AsyncImage(
                    model = restaurant.image,
                    contentDescription = restaurant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (restaurant.offer != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 12.dp, bottom = 12.dp)
                            .background(MezbanColors.Clay, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = restaurant.offer,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            ),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp),
                ) {
                    FavoriteHeartButton(
                        isFavorite = isFavorite,
                        onToggle = onToggleFavorite,
                        lightOnImage = true,
                        testTag = "heart_${restaurant.id}",
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 12.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = restaurant.time,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MezbanColors.Ink,
                        ),
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = restaurant.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    )
                    RatingPill(rating = restaurant.rating, reviews = restaurant.reviews)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${restaurant.cuisines} · ${restaurant.area}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(9.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PedalBike,
                        contentDescription = null,
                        tint = MezbanColors.Sub,
                        modifier = Modifier.size(14.dp),
                    )
                    MetaText(
                        if (restaurant.fee == 0) "Free delivery" else "${formatRs(restaurant.fee)} delivery",
                    )
                    MetaDot()
                    MetaText("Min ${formatRs(restaurant.minOrder)}")
                    MetaDot()
                    MetaText(restaurant.distance)
                }
            }
        }
    }
}

@Composable
private fun MetaText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
            color = MezbanColors.Sub,
        ),
        maxLines = 1,
    )
}

@Composable
private fun MetaDot() {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .size(3.dp)
            .background(MezbanColors.Faint, CircleShape),
    )
}

@Composable
fun QuantityStepper(
    qty: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    dishId: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(10.dp), ambientColor = Color(0x1F17452F), spotColor = Color(0x1F17452F))
            .background(MezbanColors.Green, RoundedCornerShape(10.dp))
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onDecrement)
                .testTag("qty_minus_$dishId"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Decrease quantity",
                tint = Color.White,
                modifier = Modifier.size(15.dp),
            )
        }
        Text(
            text = qty.toString(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.5.sp,
                color = Color.White,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 18.dp),
        )
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onIncrement)
                .testTag("qty_plus_$dishId"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Increase quantity",
                tint = Color.White,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
fun DishRow(
    dish: Dish,
    qty: Int,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            if (dish.tag != null) {
                Text(
                    text = dish.tag.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MezbanColors.Clay,
                    ),
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (dish.veg) {
                    Spacer(modifier = Modifier.width(7.dp))
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .border(1.4.dp, MezbanColors.VegGreen, RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(MezbanColors.VegGreen, CircleShape),
                        )
                    }
                }
                if (dish.spicy) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Whatshot,
                        contentDescription = "Spicy",
                        tint = MezbanColors.Clay,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MezbanColors.Gold,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = String.format(Locale.US, "%.1f", dish.rating),
                    style = MaterialTheme.typography.labelMedium.copy(color = MezbanColors.Sub),
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = dish.desc,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = MezbanColors.Sub,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatRs(dish.price),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
            )
        }

        Column(
            modifier = Modifier.width(104.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model = dish.image,
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 104.dp, height = 96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MezbanColors.Cream),
            )
            Box(
                modifier = Modifier.offset(y = (-14).dp),
                contentAlignment = Alignment.Center,
            ) {
                if (qty > 0) {
                    QuantityStepper(
                        qty = qty,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                        dishId = dish.id,
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .shadow(
                                elevation = 5.dp,
                                shape = RoundedCornerShape(10.dp),
                                ambientColor = Color(0x143A2E1E),
                                spotColor = Color(0x143A2E1E),
                            )
                            .clickable(onClick = onAdd)
                            .testTag("add_dish_${dish.id}"),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, MezbanColors.Line),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "ADD",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = MezbanColors.Green,
                                ),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add ${dish.name}",
                                tint = MezbanColors.Green,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 26.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.5.sp),
        )
        if (action != null && onAction != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("section_action_${title.lowercase(Locale.US).replace(" ", "_")}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = action,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MezbanColors.Clay,
                    ),
                )
            }
        }
    }
}

@Composable
fun AvatarBadge(
    initials: String,
    size: Dp = 38.dp,
    fontSizeSp: Float = 13f,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(MezbanColors.Green, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = fontSizeSp.sp,
                color = Color.White,
            ),
        )
    }
}

@Composable
fun MezbanWhiteCard(
    modifier: Modifier = Modifier,
    verticalPadding: Dp = 16.dp,
    horizontalPadding: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color(0x123A2E1E),
                spotColor = Color(0x123A2E1E),
            ),
        shape = RoundedCornerShape(20.dp),
        color = MezbanColors.Card,
        border = BorderStroke(1.dp, MezbanColors.Line),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
        ) {
            content()
        }
    }
}

@Composable
fun EmptyStateBox(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MezbanColors.Faint,
            modifier = Modifier.size(34.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onAction)
                    .testTag("empty_state_action"),
                shape = RoundedCornerShape(14.dp),
                color = MezbanColors.Green,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        color = Color.White,
                    ),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp),
                )
            }
        }
    }
}

@Composable
fun FloatingCartBar(
    itemCount: Int,
    subtotal: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x5517452F),
                spotColor = Color(0x5517452F),
            )
            .clickable(onClick = onClick)
            .testTag("floating_cart_bar"),
        shape = RoundedCornerShape(16.dp),
        color = MezbanColors.Green,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 24.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = itemCount.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MezbanColors.Green,
                        ),
                    )
                }
                Text(
                    text = "View cart",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    ),
                )
            }
            Text(
                text = formatRs(subtotal),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MezbanColors.PromoGold,
                ),
            )
        }
    }
}

@Composable
fun ToastBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(10.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = MezbanColors.Ink,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MezbanColors.ToastCheck,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}
