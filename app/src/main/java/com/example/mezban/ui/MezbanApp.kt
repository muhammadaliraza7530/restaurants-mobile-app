package com.example.mezban.ui

import android.content.Intent
import android.net.Uri

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mezban.data.MainTab
import com.example.mezban.data.ProfileSection
import com.example.mezban.ui.components.FloatingCartBar
import com.example.mezban.ui.components.ToastBanner
import com.example.mezban.ui.screens.AddressPickerSheet
import com.example.mezban.ui.screens.BookingBottomSheet
import com.example.mezban.ui.screens.EditProfileSheet
import com.example.mezban.ui.screens.NotificationsSheet
import com.example.mezban.ui.screens.ProfileSectionScreen
import com.example.mezban.ui.screens.CartScreen
import com.example.mezban.ui.screens.DetailScreen
import com.example.mezban.ui.screens.ExploreScreen
import com.example.mezban.ui.screens.FavoritesScreen
import com.example.mezban.ui.screens.HomeScreen
import com.example.mezban.ui.screens.OrdersScreen
import com.example.mezban.ui.screens.ProfileScreen
import com.example.mezban.ui.theme.MezbanColors

private data class TabItemSpec(
    val tab: MainTab,
    val icon: ImageVector,
    val activeIcon: ImageVector,
)

private val mainTabs = listOf(
    TabItemSpec(MainTab.HOME, Icons.Outlined.Home, Icons.Rounded.Home),
    TabItemSpec(MainTab.EXPLORE, Icons.Outlined.Explore, Icons.Rounded.Explore),
    TabItemSpec(MainTab.ORDERS, Icons.Outlined.ReceiptLong, Icons.Rounded.ReceiptLong),
    TabItemSpec(MainTab.FAVORITES, Icons.Outlined.FavoriteBorder, Icons.Rounded.Favorite),
    TabItemSpec(MainTab.PROFILE, Icons.Outlined.Person, Icons.Rounded.Person),
)

@Composable
fun MezbanApp(
    viewModel: MezbanViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val openRestaurant = state.openRestaurant
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                val applyStatusBar = state.showCart || openRestaurant == null
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (applyStatusBar) {
                                Modifier.windowInsetsPadding(WindowInsets.statusBars)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    when {
                        state.showCart -> CartScreen(
                            state = state,
                            onBack = viewModel::closeCart,
                            onBrowseRestaurants = {
                                viewModel.closeCart()
                                viewModel.selectTab(MainTab.HOME)
                            },
                            onUpdateQty = viewModel::updateQty,
                            onPromoCodeChange = viewModel::updatePromoCode,
                            onApplyPromo = viewModel::applyPromoCode,
                            onRemovePromo = viewModel::removePromoCode,
                            onChangeAddress = viewModel::openAddressPicker,
                            onSelectPayment = viewModel::selectPaymentMethod,
                            onPlaceOrder = viewModel::placeOrder,
                        )

                        openRestaurant != null -> DetailScreen(
                            restaurant = openRestaurant,
                            isFavorite = state.favorites.contains(openRestaurant.id),
                            cart = state.cart,
                            onBack = viewModel::closeRestaurant,
                            onShare = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Check out ${openRestaurant.name} (${openRestaurant.cuisines}) in ${openRestaurant.area}, Lahore on Mezban — rated ${openRestaurant.rating}, delivery in ${openRestaurant.time}.",
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share restaurant"))
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(openRestaurant.id) },
                            onBookTable = { viewModel.openReservationSheet(openRestaurant) },
                            onAddDish = { dish -> viewModel.addToCart(openRestaurant, dish) },
                            onUpdateQty = viewModel::updateQty,
                        )

                        state.profileSection != null -> ProfileSectionScreen(
                            state = state,
                            section = state.profileSection!!,
                            onBack = viewModel::closeProfileSection,
                            onSelectAddress = viewModel::selectAddress,
                            onAddAddress = viewModel::addAddress,
                            onDeleteAddress = viewModel::deleteAddress,
                            onSelectPayment = viewModel::selectSavedPayment,
                            onAddPayment = viewModel::addSavedPayment,
                            onDeletePayment = viewModel::deleteSavedPayment,
                            onApplyOffer = viewModel::applyOffer,
                            onCancelReservation = viewModel::cancelReservation,
                        )

                        state.tab == MainTab.HOME -> HomeScreen(
                            state = state,
                            onLocationClick = viewModel::openAddressPicker,
                            onNotificationsClick = viewModel::openNotifications,
                            onAvatarClick = { viewModel.selectTab(MainTab.PROFILE) },
                            onSearchClick = { viewModel.selectTab(MainTab.EXPLORE) },
                            onCategorySelect = viewModel::selectCategory,
                            onUsePromoClick = viewModel::savePromoBannerCode,
                            onSeeAllClick = { viewModel.selectTab(MainTab.EXPLORE) },
                            onOpenRestaurant = viewModel::openRestaurant,
                            onToggleFavorite = viewModel::toggleFavorite,
                        )

                        state.tab == MainTab.EXPLORE -> ExploreScreen(
                            state = state,
                            onQueryChange = viewModel::updateQuery,
                            onToggleFilter = viewModel::toggleFilter,
                            onOpenRestaurant = viewModel::openRestaurant,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onAddDish = viewModel::addToCart,
                            onUpdateQty = viewModel::updateQty,
                        )

                        state.tab == MainTab.ORDERS -> OrdersScreen(
                            state = state,
                            onCallRider = {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:+923001234567")),
                                )
                            },
                            onReorder = { past -> viewModel.addToCart(past.restaurant, past.restaurant.menu.first()) },
                        )

                        state.tab == MainTab.FAVORITES -> FavoritesScreen(
                            state = state,
                            onOpenRestaurant = viewModel::openRestaurant,
                            onToggleFavorite = viewModel::toggleFavorite,
                        )

                        else -> ProfileScreen(
                            state = state,
                            onEditProfile = viewModel::openEditProfile,
                            onRowClick = { label ->
                                ProfileSection.entries
                                    .firstOrNull { it.title == label }
                                    ?.let(viewModel::openProfileSection)
                            },
                            onNotificationsChange = viewModel::setNotificationsEnabled,
                        )
                    }
                }

                // Floating cart bar
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.cartCount > 0 && !state.showCart,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp),
                ) {
                    FloatingCartBar(
                        itemCount = state.cartCount,
                        subtotal = state.subtotal,
                        onClick = viewModel::openCart,
                    )
                }

                // Toast banner positioned above bottom bar (and above cart bar when visible)
                val toastBottomPadding = if (state.cartCount > 0 && !state.showCart) 76.dp else 14.dp
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.toastMessage != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = toastBottomPadding),
                ) {
                    state.toastMessage?.let { msg ->
                        ToastBanner(message = msg)
                    }
                }
            }

            MezbanBottomBar(
                activeTab = state.tab,
                isSubScreenOpen = openRestaurant != null || state.showCart,
                hasActiveOrder = state.activeOrder != null,
                onSelectTab = viewModel::selectTab,
            )
        }
    }

    state.reserveFor?.let { restaurant ->
        BookingBottomSheet(
            restaurant = restaurant,
            selectedDay = state.reserveDay,
            selectedTime = state.reserveTime,
            guests = state.guests,
            onSelectDay = viewModel::selectReserveDay,
            onSelectTime = viewModel::selectReserveTime,
            onChangeGuests = viewModel::changeGuests,
            onDismiss = viewModel::closeReservationSheet,
            onConfirm = viewModel::confirmReservation,
        )
    }

    if (state.showAddressPicker) {
        AddressPickerSheet(
            state = state,
            onDismiss = viewModel::closeAddressPicker,
            onSelectAddress = viewModel::selectAddress,
            onAddAddress = viewModel::addAddress,
        )
    }

    if (state.showNotifications) {
        NotificationsSheet(
            state = state,
            onDismiss = viewModel::closeNotifications,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onMarkRead = viewModel::markNotificationRead,
        )
    }

    if (state.showEditProfile) {
        EditProfileSheet(
            state = state,
            onDismiss = viewModel::closeEditProfile,
            onSave = viewModel::saveProfile,
        )
    }
}

@Composable
private fun MezbanBottomBar(
    activeTab: MainTab,
    isSubScreenOpen: Boolean,
    hasActiveOrder: Boolean,
    onSelectTab: (MainTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = MezbanColors.Line)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            mainTabs.forEach { spec ->
                val active = activeTab == spec.tab && !isSubScreenOpen
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectTab(spec.tab) }
                        .padding(vertical = 4.dp)
                        .testTag("tab_${spec.tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (active) spec.activeIcon else spec.icon,
                                contentDescription = spec.tab.label,
                                tint = if (active) MezbanColors.Green else MezbanColors.Faint,
                                modifier = Modifier.size(22.dp),
                            )
                            if (spec.tab == MainTab.ORDERS && hasActiveOrder) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(MezbanColors.Clay, CircleShape),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = spec.tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                letterSpacing = 0.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (active) MezbanColors.Green else MezbanColors.Faint,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
