# Mezban — Restaurants Mobile App

A professional restaurant discovery and food-ordering app built with **React Native (Expo + TypeScript)**.
Runs on iOS, Android and the web from one codebase.

## Features

- Home with location header, search, food categories and offers
- 8 curated restaurants with ratings, delivery time, fees and full menus
- Explore with live search (restaurants + dishes) and filters
- Restaurant detail with menu, veg/spicy markers and **table booking**
- Cart with quantity steppers, promo code (`MEZBAN10`), address and payment options
- Checkout with bill breakdown and **live order tracking** timeline
- Favourites, past orders with one-tap reorder, and a profile screen
- Manrope typography, warm cream + deep green design system, real food photography
- On desktop web it presents as a phone frame with a brand panel

## Run locally

```bash
npm install
npm start          # Expo dev server — scan the QR with Expo Go
npm run web        # run in the browser
npm run android    # Android emulator / device
npm run ios        # iOS simulator (macOS)
```

## Build for web (free hosting)

```bash
npm run export:web   # outputs static site to dist/
```

Deploy `dist/` on Vercel/Netlify free tier. `vercel.json` is already configured.

## Native builds

```bash
npx eas-cli build --platform android
npx eas-cli build --platform ios
```

> Demo data: restaurant names, prices and checkout are sample content — no real orders or payments are processed.
