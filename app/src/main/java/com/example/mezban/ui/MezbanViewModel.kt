package com.example.mezban.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mezban.data.ActiveOrder
import com.example.mezban.data.AppNotification
import com.example.mezban.data.ProfileSection
import com.example.mezban.data.Reservation
import com.example.mezban.data.SavedAddress
import com.example.mezban.data.SavedPayment
import com.example.mezban.data.CartItem
import com.example.mezban.data.Dish
import com.example.mezban.data.DishWithRestaurant
import com.example.mezban.data.MainTab
import com.example.mezban.data.Restaurant
import com.example.mezban.data.RestaurantRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

data class MezbanUiState(
    val tab: MainTab = MainTab.HOME,
    val category: String = "All",
    val query: String = "",
    val filters: Set<String> = emptySet(),
    val openRestaurantId: String? = null,
    val cart: Map<String, CartItem> = emptyMap(),
    val favorites: Set<String> = setOf("forno", "verde"),
    val showCart: Boolean = false,
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val paymentMethod: String = "Cash on delivery",
    val activeOrder: ActiveOrder? = null,
    val toastMessage: String? = null,
    val reserveFor: Restaurant? = null,
    val reserveDay: String = "Today",
    val reserveTime: String = "8:00 PM",
    val guests: Int = 2,
    val notificationsEnabled: Boolean = true,
    val userName: String = "Ali Raza",
    val userEmail: String = "ali.raza@example.com",
    val userPhone: String = "+92 300 1234567",
    val addresses: List<SavedAddress> = listOf(
        SavedAddress("home", "Home", "House 12, Street 4, Gulberg III", "Gulberg, Lahore"),
        SavedAddress("office", "Office", "Office 4, Main Boulevard, Gulberg II", "Gulberg, Lahore"),
    ),
    val selectedAddressId: String = "home",
    val savedPayments: List<SavedPayment> = listOf(
        SavedPayment("cash", "Cash on delivery", "Pay the rider in cash"),
        SavedPayment("jazzcash", "JazzCash", "0300 1234567"),
    ),
    val reservations: List<Reservation> = emptyList(),
    val notifications: List<AppNotification> = listOf(
        AppNotification("n1", "Welcome to Mezban", "Use code MEZBAN10 for 10% off your first three orders.", "Just now"),
        AppNotification("n2", "Free delivery near you", "Andaaz Kitchen and Dum Pukht House are delivering free today.", "2h ago"),
        AppNotification("n3", "New on Mezban", "The Sugar Room joined Mezban — desserts and coffee in DHA.", "Yesterday", read = true),
    ),
    val showAddressPicker: Boolean = false,
    val showNotifications: Boolean = false,
    val showEditProfile: Boolean = false,
    val profileSection: ProfileSection? = null,
) {
    val selectedAddress: SavedAddress
        get() = addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.first()

    val unreadNotifications: Int
        get() = notifications.count { !it.read }

    val userInitials: String
        get() = userName.trim().split(" ").filter { it.isNotEmpty() }
            .take(2).joinToString("") { it.first().uppercase() }
            .ifEmpty { "M" }

    val firstName: String
        get() = userName.trim().substringBefore(" ").ifEmpty { "there" }

    val openRestaurant: Restaurant?
        get() = RestaurantRepository.restaurants.find { it.id == openRestaurantId }

    val cartItems: List<CartItem>
        get() = cart.values.toList()

    val cartCount: Int
        get() = cart.values.sumOf { it.qty }

    val subtotal: Int
        get() = cart.values.sumOf { it.qty * it.dish.price }

    val deliveryFee: Int
        get() = cart.values.maxOfOrNull { it.restaurant.fee } ?: 0

    val discount: Int
        get() = if (promoApplied) min(400, (subtotal * 0.1).roundToInt()) else 0

    val total: Int
        get() = subtotal + deliveryFee - discount

    val popularRestaurants: List<Restaurant>
        get() = RestaurantRepository.restaurants.sortedByDescending { it.rating }.take(4)

    val visibleRestaurants: List<Restaurant>
        get() = RestaurantRepository.restaurants
            .filter { category == "All" || it.categories.contains(category) }
            .filter { !filters.contains("Free delivery") || it.fee == 0 }
            .filter { !filters.contains("4.7+ rated") || it.rating >= 4.7 }
            .filter { !filters.contains("Under 30 min") || it.mins <= 30 }
            .filter { !filters.contains("Offers") || it.offer != null }

    val searchRestaurants: List<Restaurant>
        get() {
            val q = query.trim().lowercase()
            if (q.isEmpty()) return visibleRestaurants
            return RestaurantRepository.restaurants.filter { r ->
                r.name.lowercase().contains(q) ||
                    r.cuisines.lowercase().contains(q) ||
                    r.area.lowercase().contains(q)
            }
        }

    val searchDishes: List<DishWithRestaurant>
        get() {
            val q = query.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            return RestaurantRepository.restaurants.flatMap { r ->
                r.menu
                    .filter { m -> m.name.lowercase().contains(q) || m.desc.lowercase().contains(q) }
                    .map { dish -> DishWithRestaurant(dish = dish, restaurant = r) }
            }
        }

    val favoriteRestaurants: List<Restaurant>
        get() = RestaurantRepository.restaurants.filter { favorites.contains(it.id) }
}

class MezbanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MezbanUiState())
    val uiState: StateFlow<MezbanUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(tab = tab, openRestaurantId = null, showCart = false, profileSection = null) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(category = category) }
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun toggleFilter(filter: String) {
        _uiState.update { state ->
            val next = if (state.filters.contains(filter)) {
                state.filters - filter
            } else {
                state.filters + filter
            }
            state.copy(filters = next)
        }
    }

    fun openRestaurant(id: String) {
        _uiState.update { it.copy(openRestaurantId = id, showCart = false) }
    }

    fun closeRestaurant() {
        _uiState.update { it.copy(openRestaurantId = null) }
    }

    fun openCart() {
        _uiState.update { it.copy(showCart = true) }
    }

    fun closeCart() {
        _uiState.update { it.copy(showCart = false) }
    }

    fun toggleFavorite(restaurantId: String) {
        _uiState.update { state ->
            val next = if (state.favorites.contains(restaurantId)) {
                state.favorites - restaurantId
            } else {
                state.favorites + restaurantId
            }
            state.copy(favorites = next)
        }
    }

    fun addToCart(restaurant: Restaurant, dish: Dish) {
        _uiState.update { state ->
            val existing = state.cart[dish.id]
            val nextQty = (existing?.qty ?: 0) + 1
            val nextCart = state.cart.toMutableMap().apply {
                put(dish.id, CartItem(dish = dish, restaurant = restaurant, qty = nextQty))
            }
            state.copy(cart = nextCart)
        }
        showToast("${dish.name} added to cart")
    }

    fun updateQty(dishId: String, delta: Int) {
        _uiState.update { state ->
            val item = state.cart[dishId] ?: return@update state
            val nextQty = item.qty + delta
            val nextCart = state.cart.toMutableMap()
            if (nextQty <= 0) {
                nextCart.remove(dishId)
            } else {
                nextCart[dishId] = item.copy(qty = nextQty)
            }
            state.copy(cart = nextCart)
        }
    }

    fun updatePromoCode(code: String) {
        _uiState.update { it.copy(promoCode = code) }
    }

    fun savePromoBannerCode() {
        _uiState.update { it.copy(promoCode = "MEZBAN10") }
        showToast("Code MEZBAN10 saved for checkout")
    }

    fun applyPromoCode() {
        val code = _uiState.value.promoCode.trim().uppercase()
        if (code == "MEZBAN10") {
            _uiState.update { it.copy(promoCode = "MEZBAN10", promoApplied = true) }
            showToast("Promo applied")
        } else {
            showToast("That code is not valid")
        }
    }

    fun removePromoCode() {
        _uiState.update { it.copy(promoApplied = false) }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun placeOrder() {
        val state = _uiState.value
        val from = state.cartItems.firstOrNull()?.restaurant?.name ?: "Mezban"
        val order = ActiveOrder(
            id = "MZB-${2481 + state.notifications.size}",
            total = state.total,
            items = state.cartCount,
            from = from,
        )
        _uiState.update {
            it.copy(
                activeOrder = order,
                cart = emptyMap(),
                promoApplied = false,
                promoCode = "",
                showCart = false,
                openRestaurantId = null,
                tab = MainTab.ORDERS,
                notifications = listOf(
                    AppNotification(
                        id = "order-${order.id}",
                        title = "Order confirmed",
                        body = "${order.from} is preparing your order ${order.id}.",
                        timeLabel = "Just now",
                    ),
                ) + it.notifications,
            )
        }
        showToast("Order placed — kitchen confirmed")
    }

    fun openReservationSheet(restaurant: Restaurant) {
        _uiState.update { it.copy(reserveFor = restaurant) }
    }

    fun closeReservationSheet() {
        _uiState.update { it.copy(reserveFor = null) }
    }

    fun selectReserveDay(day: String) {
        _uiState.update { it.copy(reserveDay = day) }
    }

    fun selectReserveTime(time: String) {
        _uiState.update { it.copy(reserveTime = time) }
    }

    fun changeGuests(delta: Int) {
        _uiState.update { it.copy(guests = (it.guests + delta).coerceIn(1, 12)) }
    }

    fun confirmReservation() {
        val state = _uiState.value
        val restaurant = state.reserveFor ?: return
        val reservation = Reservation(
            id = "res-${state.reservations.size + 1}",
            restaurantName = restaurant.name,
            area = restaurant.area,
            day = state.reserveDay,
            time = state.reserveTime,
            guests = state.guests,
        )
        _uiState.update {
            it.copy(
                reserveFor = null,
                reservations = listOf(reservation) + it.reservations,
                notifications = listOf(
                    AppNotification(
                        id = "notif-${reservation.id}",
                        title = "Table booked",
                        body = "${restaurant.name} · ${state.reserveDay}, ${state.reserveTime}, ${state.guests} guests.",
                        timeLabel = "Just now",
                    ),
                ) + it.notifications,
            )
        }
        showToast("Table booked at ${restaurant.name} — ${state.reserveDay}, ${state.reserveTime}, ${state.guests} guests")
    }

    fun cancelReservation(id: String) {
        _uiState.update { it.copy(reservations = it.reservations.filterNot { r -> r.id == id }) }
        showToast("Reservation cancelled")
    }

    // --- Account: addresses, notifications, profile, payments, offers ---

    fun openAddressPicker() = _uiState.update { it.copy(showAddressPicker = true) }
    fun closeAddressPicker() = _uiState.update { it.copy(showAddressPicker = false) }

    fun selectAddress(id: String) {
        _uiState.update { it.copy(selectedAddressId = id, showAddressPicker = false) }
        val address = _uiState.value.selectedAddress
        showToast("Delivering to ${address.label} — ${address.area}")
    }

    fun addAddress(label: String, line: String, area: String) {
        if (label.isBlank() || line.isBlank() || area.isBlank()) {
            showToast("Please fill label, address and area")
            return
        }
        val address = SavedAddress(
            id = "addr-${_uiState.value.addresses.size + 1}-${label.lowercase().replace(" ", "-")}",
            label = label.trim(),
            line = line.trim(),
            area = area.trim(),
        )
        _uiState.update {
            it.copy(
                addresses = it.addresses + address,
                selectedAddressId = address.id,
                showAddressPicker = false,
            )
        }
        showToast("Address saved — delivering to ${address.label}")
    }

    fun deleteAddress(id: String) {
        val state = _uiState.value
        if (state.addresses.size <= 1) {
            showToast("Keep at least one address")
            return
        }
        val remaining = state.addresses.filterNot { it.id == id }
        _uiState.update {
            it.copy(
                addresses = remaining,
                selectedAddressId = if (it.selectedAddressId == id) remaining.first().id else it.selectedAddressId,
            )
        }
        showToast("Address removed")
    }

    fun openNotifications() = _uiState.update { it.copy(showNotifications = true) }
    fun closeNotifications() = _uiState.update { it.copy(showNotifications = false) }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(read = true) })
        }
    }

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == id) it.copy(read = true) else it
                },
            )
        }
    }

    fun openEditProfile() = _uiState.update { it.copy(showEditProfile = true) }
    fun closeEditProfile() = _uiState.update { it.copy(showEditProfile = false) }

    fun saveProfile(name: String, email: String, phone: String) {
        if (name.isBlank() || !email.contains("@") || phone.isBlank()) {
            showToast("Please enter a valid name, email and phone")
            return
        }
        _uiState.update {
            it.copy(
                userName = name.trim(),
                userEmail = email.trim(),
                userPhone = phone.trim(),
                showEditProfile = false,
            )
        }
        showToast("Profile updated")
    }

    fun openProfileSection(section: ProfileSection) {
        _uiState.update { it.copy(profileSection = section) }
    }

    fun closeProfileSection() {
        _uiState.update { it.copy(profileSection = null) }
    }

    fun addSavedPayment(label: String, detail: String) {
        if (label.isBlank() || detail.isBlank()) {
            showToast("Please enter payment name and details")
            return
        }
        val payment = SavedPayment(
            id = "pay-${_uiState.value.savedPayments.size + 1}",
            label = label.trim(),
            detail = detail.trim(),
        )
        _uiState.update {
            it.copy(savedPayments = it.savedPayments + payment, paymentMethod = payment.label)
        }
        showToast("${payment.label} saved and selected")
    }

    fun selectSavedPayment(payment: SavedPayment) {
        _uiState.update { it.copy(paymentMethod = payment.label) }
        showToast("${payment.label} selected for checkout")
    }

    fun deleteSavedPayment(id: String) {
        _uiState.update { it.copy(savedPayments = it.savedPayments.filterNot { p -> p.id == id }) }
        showToast("Payment method removed")
    }

    fun applyOffer(code: String) {
        _uiState.update { it.copy(promoCode = code, promoApplied = true, profileSection = null) }
        showToast("Offer $code applied — discount shows in your cart")
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2600)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
}
