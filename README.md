# Mezban — Restaurants Android App

A restaurant discovery and food-ordering Android application built with **Kotlin and Jetpack Compose (Material 3)**.

## Features

- Home feed with delivery location header, search bar, circular food categories, `MEZBAN10` promo banner, and popular restaurant carousel
- 8 curated Lahore restaurants with ratings, review counts, delivery times, fees, minimum orders, offers, and full menus
- Explore screen with live search across restaurants and dishes plus filter chips (`Free delivery`, `4.7+ rated`, `Under 30 min`, `Offers`)
- Restaurant detail view with hero image, delivery stats, veg/spicy dish indicators, quantity steppers, and a **Book a table** bottom sheet
- Cart & checkout flow with quantity steppers, `MEZBAN10` promo code (10% off up to Rs. 400), delivery address, payment method options, and bill breakdown
- Live order tracking timeline with rider card plus past orders with one-tap reorder
- Favourites list and Profile screen with user stats, account menu rows, and notifications toggle
- Warm cream (`#FAF6F0`), deep forest green (`#17452F`), terracotta clay (`#C2512C`), and Manrope typography

## Project Structure

- `app/src/main/java/com/example/mezban/data/` — Data models and restaurant repository
- `app/src/main/java/com/example/mezban/ui/theme/` — Mezban colors, Manrope typography, and Material 3 theme
- `app/src/main/java/com/example/mezban/ui/components/` — Reusable cards, dish rows, steppers, cart bar, and toast
- `app/src/main/java/com/example/mezban/ui/screens/` — Home, Explore, Detail, Booking sheet, Cart, Orders, Favourites, and Profile screens
- `app/src/main/java/com/example/mezban/ui/MezbanViewModel.kt` — App state and business logic (`StateFlow`)
- `app/src/main/res/font/manrope.ttf` — Bundled Manrope font resource

## Build

```bash
./gradlew :app:assembleDebug
```

> Demo data: restaurant names, prices, reservations, and checkout are sample content — no real orders or payments are processed.
