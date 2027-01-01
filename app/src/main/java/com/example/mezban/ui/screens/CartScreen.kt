package com.example.mezban.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mezban.data.RestaurantRepository
import com.example.mezban.data.formatRs
import com.example.mezban.ui.MezbanUiState
import com.example.mezban.ui.components.EmptyStateBox
import com.example.mezban.ui.components.MezbanWhiteCard
import com.example.mezban.ui.components.QuantityStepper
import com.example.mezban.ui.theme.MezbanColors

@Composable
fun CartScreen(
    state: MezbanUiState,
    onBack: () -> Unit,
    onBrowseRestaurants: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onPromoCodeChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onRemovePromo: () -> Unit,
    onChangeAddress: () -> Unit,
    onSelectPayment: (String) -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val cartItems = state.cartItems

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(top = 10.dp, bottom = 40.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("cart_back_button"),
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
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MezbanColors.Ink,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = "Your cart",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        if (cartItems.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Outlined.ShoppingBag,
                    title = "Your cart is empty",
                    subtitle = "Add something delicious from a restaurant near you.",
                    actionLabel = "Browse restaurants",
                    onAction = onBrowseRestaurants,
                )
            }
        } else {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MezbanWhiteCard {
                        cartItems.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AsyncImage(
                                    model = item.dish.image,
                                    contentDescription = item.dish.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MezbanColors.Cream),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.dish.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.restaurant.name,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatRs(item.dish.price * item.qty),
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                                    )
                                }
                                QuantityStepper(
                                    qty = item.qty,
                                    onDecrement = { onUpdateQty(item.dish.id, -1) },
                                    onIncrement = { onUpdateQty(item.dish.id, 1) },
                                    dishId = item.dish.id,
                                )
                            }
                            if (index < cartItems.lastIndex) {
                                HorizontalDivider(color = MezbanColors.Line)
                            }
                        }
                    }

                    MezbanWhiteCard {
                        Text(
                            text = "Promo code",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (state.promoApplied) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MezbanColors.Green,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "MEZBAN10 applied — you saved ${formatRs(state.discount)}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MezbanColors.Green,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(onClick = onRemovePromo)
                                        .padding(horizontal = 4.dp)
                                        .testTag("remove_promo_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Remove",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.5.sp,
                                            color = MezbanColors.Clay,
                                        ),
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MezbanColors.Bg,
                                    border = BorderStroke(1.dp, MezbanColors.Line),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        if (state.promoCode.isEmpty()) {
                                            Text(
                                                text = "Try MEZBAN10",
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontSize = 14.sp,
                                                    color = MezbanColors.Faint,
                                                ),
                                            )
                                        }
                                        BasicTextField(
                                            value = state.promoCode,
                                            onValueChange = onPromoCodeChange,
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            cursorBrush = SolidColor(MezbanColors.Green),
                                            keyboardOptions = KeyboardOptions(
                                                capitalization = KeyboardCapitalization.Characters,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("promo_input"),
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable(onClick = onApplyPromo)
                                        .testTag("apply_promo_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MezbanColors.Green,
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "Apply",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = 13.5.sp,
                                                color = Color.White,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MezbanWhiteCard {
                        Text(
                            text = "Delivery address",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(MezbanColors.GreenSoft, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Home,
                                    contentDescription = null,
                                    tint = MezbanColors.Green,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.selectedAddress.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                )
                                Text(
                                    text = "${state.selectedAddress.line}, ${state.selectedAddress.area}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onChangeAddress)
                                    .padding(horizontal = 4.dp)
                                    .testTag("change_address_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 12.5.sp,
                                        color = MezbanColors.Clay,
                                    ),
                                )
                            }
                        }

                        HorizontalDivider(
                            color = MezbanColors.Line,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )

                        Text(
                            text = "Payment",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        (RestaurantRepository.paymentMethods + state.savedPayments.map { it.label })
                            .distinct()
                            .forEach { method ->
                            val selected = state.paymentMethod == method
                            val icon = when (method) {
                                "Cash on delivery" -> Icons.Outlined.Payments
                                "JazzCash" -> Icons.Outlined.PhoneAndroid
                                else -> Icons.Outlined.CreditCard
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectPayment(method) }
                                    .padding(vertical = 8.dp)
                                    .testTag("payment_${method.lowercase().replace(" ", "_")}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MezbanColors.Sub,
                                    modifier = Modifier.size(19.dp),
                                )
                                Text(
                                    text = method,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .border(
                                            width = 1.8.dp,
                                            color = if (selected) MezbanColors.Green else MezbanColors.Faint,
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(MezbanColors.Green, CircleShape),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MezbanWhiteCard {
                        Text(
                            text = "Bill details",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BillLine(label = "Subtotal", value = formatRs(state.subtotal))
                        BillLine(
                            label = "Delivery fee",
                            value = if (state.deliveryFee == 0) "Free" else formatRs(state.deliveryFee),
                        )
                        if (state.discount > 0) {
                            BillLine(
                                label = "Promo discount",
                                value = "− ${formatRs(state.discount)}",
                                highlightColor = MezbanColors.Green,
                            )
                        }
                        HorizontalDivider(
                            color = MezbanColors.Line,
                            modifier = Modifier.padding(vertical = 10.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "To pay",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                            )
                            Text(
                                text = formatRs(state.total),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = Color(0x4017452F),
                                spotColor = Color(0x4017452F),
                            )
                            .clickable(onClick = onPlaceOrder)
                            .testTag("place_order_button"),
                        shape = RoundedCornerShape(16.dp),
                        color = MezbanColors.Green,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 17.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Place order",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                ),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = formatRs(state.total),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MezbanColors.PromoGold,
                                ),
                            )
                        }
                    }

                    Text(
                        text = "By placing this order you agree to Mezban’s terms. Demo checkout — no real payment is taken.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MezbanColors.Faint),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BillLine(
    label: String,
    value: String,
    highlightColor: Color? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = highlightColor ?: MezbanColors.Sub,
            ),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = highlightColor ?: MezbanColors.Ink,
            ),
        )
    }
}
