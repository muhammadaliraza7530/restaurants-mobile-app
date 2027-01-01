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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PedalBike
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mezban.data.ActiveOrder
import com.example.mezban.data.PastOrder
import com.example.mezban.data.RestaurantRepository
import com.example.mezban.data.formatRs
import com.example.mezban.ui.MezbanUiState
import com.example.mezban.ui.components.AvatarBadge
import com.example.mezban.ui.components.MezbanWhiteCard
import com.example.mezban.ui.components.SectionHeader
import com.example.mezban.ui.theme.MezbanColors

private data class TrackingStep(
    val icon: ImageVector,
    val label: String,
    val done: Boolean,
    val eta: String? = null,
)

@Composable
fun OrdersScreen(
    state: MezbanUiState,
    onCallRider: () -> Unit,
    onReorder: (PastOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(top = 14.dp, bottom = 140.dp),
    ) {
        item {
            Text(
                text = "Orders",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Track live orders and reorder your favourites.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.sp,
                    color = MezbanColors.Sub,
                ),
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        if (state.activeOrder != null) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                LiveOrderCard(
                    order = state.activeOrder,
                    onCallRider = onCallRider,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        item {
            SectionHeader(title = "Past orders")
        }

        items(RestaurantRepository.pastOrders, key = { it.whenLabel }) { past ->
            MezbanWhiteCard(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = past.restaurant.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Box(
                        modifier = Modifier
                            .background(MezbanColors.GreenSoft, RoundedCornerShape(999.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "Delivered",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MezbanColors.Green,
                            ),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = past.whenLabel,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = past.itemsSummary,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = formatRs(past.total),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onReorder(past) }
                            .testTag("reorder_${past.restaurant.id}"),
                        shape = RoundedCornerShape(999.dp),
                        color = MezbanColors.Card,
                        border = BorderStroke(1.3.dp, MezbanColors.Green),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = MezbanColors.Green,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Reorder",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.5.sp,
                                    color = MezbanColors.Green,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveOrderCard(
    order: ActiveOrder,
    onCallRider: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val steps = listOf(
        TrackingStep(Icons.Outlined.ReceiptLong, "Order confirmed", done = true),
        TrackingStep(Icons.Outlined.Restaurant, "Kitchen is preparing", done = true, eta = "Arriving in ~25 min"),
        TrackingStep(Icons.Outlined.PedalBike, "Rider on the way", done = false),
        TrackingStep(Icons.Outlined.Home, "Delivered", done = false),
    )

    MezbanWhiteCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.from,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Order ${order.id} · ${order.items} items · ${formatRs(order.total)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(
                modifier = Modifier
                    .background(MezbanColors.ClaySoft, RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(MezbanColors.Clay, CircleShape),
                )
                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MezbanColors.Clay,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        steps.forEachIndexed { index, step ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                color = if (step.done) MezbanColors.Green else MezbanColors.Cream,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = if (step.done) Color.White else MezbanColors.Faint,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp, bottom = 2.dp)
                                .width(2.dp)
                                .height(16.dp)
                                .background(if (step.done) MezbanColors.Green else MezbanColors.Line),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = step.label,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = if (step.done) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (step.done) MezbanColors.Ink else MezbanColors.Faint,
                        ),
                    )
                    if (step.eta != null) {
                        Text(
                            text = step.eta,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MezbanColors.Clay,
                            ),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MezbanColors.Bg, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AvatarBadge(initials = "US", size = 38.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Usman — your rider",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                )
                Text(
                    text = "4.9 rating · Honda CD 70 · LEA-4821",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onCallRider)
                    .testTag("call_rider_button"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MezbanColors.Green, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call rider",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
