package com.example.mezban.data

import java.text.NumberFormat
import java.util.Locale

data class Dish(
    val id: String,
    val name: String,
    val desc: String,
    val price: Int,
    val image: String,
    val tag: String? = null,
    val spicy: Boolean = false,
    val veg: Boolean = false,
    val rating: Double = 4.7,
)

data class Restaurant(
    val id: String,
    val name: String,
    val cuisines: String,
    val area: String,
    val rating: Double,
    val reviews: String,
    val time: String,
    val mins: Int,
    val fee: Int,
    val minOrder: Int,
    val distance: String,
    val image: String,
    val offer: String? = null,
    val categories: List<String>,
    val menu: List<Dish>,
)

data class FoodCategory(
    val name: String,
    val image: String,
)

data class CartItem(
    val dish: Dish,
    val restaurant: Restaurant,
    val qty: Int,
)

data class DishWithRestaurant(
    val dish: Dish,
    val restaurant: Restaurant,
)

data class ActiveOrder(
    val id: String,
    val total: Int,
    val items: Int,
    val from: String,
)

data class PastOrder(
    val restaurant: Restaurant,
    val itemsSummary: String,
    val total: Int,
    val whenLabel: String,
)

data class SavedAddress(
    val id: String,
    val label: String,
    val line: String,
    val area: String,
)

data class SavedPayment(
    val id: String,
    val label: String,
    val detail: String,
)

data class Reservation(
    val id: String,
    val restaurantName: String,
    val area: String,
    val day: String,
    val time: String,
    val guests: Int,
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val read: Boolean = false,
)

enum class ProfileSection(val title: String) {
    ADDRESSES("Saved addresses"),
    PAYMENTS("Payment methods"),
    OFFERS("Offers & vouchers"),
    RESERVATIONS("My reservations"),
    HELP("Help & support"),
}

enum class MainTab(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    ORDERS("Orders"),
    FAVORITES("Favourites"),
    PROFILE("Profile"),
}

private val pakistaniLocale = Locale("en", "PK")

fun formatRs(amount: Int): String {
    val formatter = NumberFormat.getIntegerInstance(pakistaniLocale)
    return "Rs. ${formatter.format(amount)}"
}
