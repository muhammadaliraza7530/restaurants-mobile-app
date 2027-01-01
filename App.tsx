import React, { useMemo, useRef, useState } from 'react';
import {
  Image,
  Modal,
  Pressable,
  ScrollView,
  StyleSheet,
  Switch,
  Text,
  TextInput,
  View,
  useWindowDimensions,
} from 'react-native';
import { StatusBar as ExpoStatusBar } from 'expo-status-bar';
import { Ionicons } from '@expo/vector-icons';
import {
  Manrope_400Regular,
  Manrope_500Medium,
  Manrope_600SemiBold,
  Manrope_700Bold,
  Manrope_800ExtraBold,
  useFonts,
} from '@expo-google-fonts/manrope';

/* ------------------------------------------------------------------ */
/*  Mezban — restaurant discovery & food ordering (React Native)       */
/* ------------------------------------------------------------------ */

const C = {
  bg: '#FAF6F0',
  card: '#FFFFFF',
  ink: '#1D1A16',
  sub: '#7A7268',
  faint: '#A79C8E',
  line: '#EDE5DA',
  green: '#17452F',
  greenSoft: '#E4EFE7',
  clay: '#C2512C',
  claySoft: '#FBEAE2',
  gold: '#D99A2B',
  cream: '#F3EAD9',
};

const img = (id: string, w = 900) =>
  `https://images.unsplash.com/photo-${id}?auto=format&fit=crop&w=${w}&q=80`;

type Dish = {
  id: string;
  name: string;
  desc: string;
  price: number;
  image: string;
  tag?: string;
  spicy?: boolean;
  veg?: boolean;
  rating: number;
};

type Restaurant = {
  id: string;
  name: string;
  cuisines: string;
  area: string;
  rating: number;
  reviews: string;
  time: string;
  mins: number;
  fee: number;
  minOrder: number;
  distance: string;
  image: string;
  offer?: string;
  categories: string[];
  menu: Dish[];
};

const d = (
  id: string,
  name: string,
  desc: string,
  price: number,
  image: string,
  extra: Partial<Dish> = {},
): Dish => ({ id, name, desc, price, image: img(image, 600), rating: 4.7, ...extra });

const RESTAURANTS: Restaurant[] = [
  {
    id: 'andaaz',
    name: 'Andaaz Kitchen',
    cuisines: 'Desi · BBQ · Handi',
    area: 'Gulberg III',
    rating: 4.8,
    reviews: '2.4k',
    time: '25–35 min',
    mins: 30,
    fee: 0,
    minOrder: 600,
    distance: '1.2 km',
    image: img('1552566626-52f8b828add9'),
    offer: '20% off up to Rs. 400',
    categories: ['Desi', 'BBQ'],
    menu: [
      d('a1', 'Chicken Karahi (Half)', 'Tomato, green chilli and ginger, cooked in desi ghee.', 1450, '1604908176997-125f25cc6f3d', { tag: 'Bestseller', spicy: true, rating: 4.9 }),
      d('a2', 'Seekh Kebab Platter', 'Charcoal-grilled beef seekh kebabs with mint raita and naan.', 980, '1555939594-58d7cb561ad1', { spicy: true }),
      d('a3', 'Dal Makhani', 'Slow-simmered black lentils finished with butter and cream.', 620, '1546833999-b9f581a1996d', { veg: true }),
      d('a4', 'Chicken Biryani', 'Sindhi-style, layered with potatoes and fried onions.', 540, '1563379091339-03b21ab4a4f8', { spicy: true, rating: 4.8 }),
      d('a5', 'Garlic Naan Basket', 'Four tandoor naans brushed with garlic butter.', 320, '1565557623262-b51c2513a641', { veg: true }),
    ],
  },
  {
    id: 'smoke',
    name: 'Smoke & Stack',
    cuisines: 'Burgers · Shakes · Fries',
    area: 'DHA Phase 5',
    rating: 4.7,
    reviews: '3.1k',
    time: '20–30 min',
    mins: 25,
    fee: 99,
    minOrder: 500,
    distance: '2.8 km',
    image: img('1571091718767-18b5b1457add'),
    offer: 'Buy 1 Get 1 on weekdays',
    categories: ['Burgers'],
    menu: [
      d('s1', 'Smash Stack Burger', 'Double smashed beef, cheddar, house sauce, potato bun.', 890, '1568901346375-23c9450c58cd', { tag: 'Bestseller', rating: 4.9 }),
      d('s2', 'Crispy Chicken Burger', 'Buttermilk fried thigh, honey mustard, pickles.', 720, '1606755962773-d324e0a13086'),
      d('s3', 'Loaded Cheese Fries', 'Cheese sauce, jalapeños and crispy chicken bits.', 550, '1573080496219-bb080dd4f877', { spicy: true }),
      d('s4', 'Lotus Biscoff Shake', 'Vanilla shake blended with Lotus spread and biscuit crumb.', 480, '1572490122747-3968b75cc699', { veg: true }),
    ],
  },
  {
    id: 'forno',
    name: 'Forno Verde',
    cuisines: 'Pizza · Pasta · Italian',
    area: 'MM Alam Road',
    rating: 4.9,
    reviews: '1.8k',
    time: '30–40 min',
    mins: 35,
    fee: 149,
    minOrder: 900,
    distance: '1.6 km',
    image: img('1414235077428-338989a2e8c0'),
    categories: ['Pizza'],
    menu: [
      d('f1', 'Margherita Classica', 'San Marzano tomato, fresh mozzarella, basil, wood-fired.', 1250, '1574071318508-1cdbab80d002', { veg: true, rating: 4.9 }),
      d('f2', 'Pepperoni & Hot Honey', 'Beef pepperoni, mozzarella, chilli honey drizzle.', 1650, '1565299624946-b28f40a0ae38', { tag: 'Chef’s pick', spicy: true }),
      d('f3', 'Alfredo Pasta', 'Creamy parmesan sauce with grilled chicken and mushrooms.', 1150, '1621996346565-e3dbc646d9a9'),
      d('f4', 'Burrata & Tomato Salad', 'Creamy burrata, heirloom tomatoes, basil oil.', 950, '1546069901-ba9599a7e63c', { veg: true }),
    ],
  },
  {
    id: 'dumpukht',
    name: 'Dum Pukht House',
    cuisines: 'Biryani · Pulao · Desi',
    area: 'Johar Town',
    rating: 4.6,
    reviews: '4.2k',
    time: '20–30 min',
    mins: 25,
    fee: 0,
    minOrder: 400,
    distance: '3.4 km',
    image: img('1589302168068-964664d93dc0'),
    offer: 'Free delivery over Rs. 999',
    categories: ['Biryani', 'Desi'],
    menu: [
      d('p1', 'Chicken Dum Biryani', 'Sealed and steamed on dum, served with raita and salad.', 480, '1563379091339-03b21ab4a4f8', { tag: 'Bestseller', spicy: true, rating: 4.8 }),
      d('p2', 'Beef Pulao', 'Yakhni pulao with tender beef and whole spices.', 560, '1596797038530-2c107229654b'),
      d('p3', 'Shami Kebab (4 pc)', 'Hand-pounded beef and chana dal, pan-fried.', 380, '1603360946369-dc9bb6258143'),
      d('p4', 'Kheer Cup', 'Chilled rice pudding with pistachio.', 220, '1563805042-7684c019e1cb', { veg: true }),
    ],
  },
  {
    id: 'jade',
    name: 'Jade Bowl',
    cuisines: 'Chinese · Pan-Asian',
    area: 'Cantt',
    rating: 4.7,
    reviews: '1.5k',
    time: '25–35 min',
    mins: 30,
    fee: 99,
    minOrder: 700,
    distance: '2.1 km',
    image: img('1517248135467-4c7edcad34c4'),
    categories: ['Chinese'],
    menu: [
      d('j1', 'Hakka Noodles', 'Wok-tossed noodles, chicken, crunchy vegetables.', 780, '1585032226651-759b368d7246', { spicy: true }),
      d('j2', 'Chicken Manchurian', 'Glossy garlic-chilli sauce, served with egg fried rice.', 920, '1603133872878-684f208fb84b', { tag: 'Bestseller', rating: 4.8 }),
      d('j3', 'Steamed Chicken Dumplings', 'Eight pieces with chilli oil and soy dip.', 650, '1496116218417-1a781b1c416c'),
      d('j4', 'Hot & Sour Soup', 'Peppery broth with chicken, tofu and mushrooms.', 420, '1547592166-23ac45744acd', { spicy: true }),
    ],
  },
  {
    id: 'verde',
    name: 'Verde Café',
    cuisines: 'Healthy · Brunch · Salads',
    area: 'Gulberg II',
    rating: 4.8,
    reviews: '980',
    time: '15–25 min',
    mins: 20,
    fee: 79,
    minOrder: 600,
    distance: '0.9 km',
    image: img('1466978913421-501180b1ec31'),
    offer: '15% off healthy bowls',
    categories: ['Healthy', 'Coffee'],
    menu: [
      d('v1', 'Grilled Chicken Power Bowl', 'Quinoa, avocado, greens, tahini-lemon dressing.', 1050, '1546069901-ba9599a7e63c', { tag: 'Bestseller', rating: 4.9 }),
      d('v2', 'Avocado Toast & Egg', 'Sourdough, smashed avocado, poached egg, chilli flakes.', 780, '1541519227354-08fa5d50c44d', { veg: true }),
      d('v3', 'Berry Yogurt Parfait', 'Greek yogurt, granola, seasonal berries, honey.', 520, '1488477181946-6428a0291777', { veg: true }),
      d('v4', 'Iced Spanish Latte', 'Double espresso, condensed milk, cold milk.', 450, '1461023058943-07fcbe16d735', { veg: true }),
    ],
  },
  {
    id: 'kebab',
    name: 'Kebab Junction',
    cuisines: 'BBQ · Rolls · Paratha',
    area: 'Model Town',
    rating: 4.5,
    reviews: '2.9k',
    time: '30–40 min',
    mins: 35,
    fee: 59,
    minOrder: 450,
    distance: '4.0 km',
    image: img('1555396273-367ea4eb4db5'),
    categories: ['BBQ', 'Desi'],
    menu: [
      d('k1', 'Chicken Tikka Leg', 'Overnight-marinated, charcoal finished, with chutney.', 520, '1599487488170-d11ec9c172f0', { spicy: true, rating: 4.7 }),
      d('k2', 'Malai Boti Roll', 'Creamy chicken boti wrapped in a flaky paratha.', 460, '1626700051175-6818013e1d4f', { tag: 'Bestseller' }),
      d('k3', 'Beef Bihari Boti', 'Mustard and raw papaya marinade, melt-in-mouth.', 840, '1544025162-d76694265947', { spicy: true }),
      d('k4', 'Mint Margarita', 'Fresh mint, lemon and soda over crushed ice.', 250, '1551538827-9c037cb4f32a', { veg: true }),
    ],
  },
  {
    id: 'sugar',
    name: 'The Sugar Room',
    cuisines: 'Desserts · Coffee · Bakery',
    area: 'DHA Phase 6',
    rating: 4.9,
    reviews: '1.2k',
    time: '20–30 min',
    mins: 25,
    fee: 99,
    minOrder: 500,
    distance: '3.1 km',
    image: img('1554118811-1e0d58224f24'),
    categories: ['Desserts', 'Coffee'],
    menu: [
      d('t1', 'Molten Lava Cake', 'Warm chocolate centre, served with vanilla gelato.', 620, '1606313564200-e75d5e30476c', { veg: true, rating: 4.9 }),
      d('t2', 'Basque Cheesecake Slice', 'Caramelised top, creamy centre.', 580, '1533134242443-d4fd215305ad', { veg: true, tag: 'Chef’s pick' }),
      d('t3', 'Strawberry Cream Cake', 'Light sponge, fresh cream and strawberries.', 540, '1565958011703-44f9829ba187', { veg: true }),
      d('t4', 'Cappuccino', 'Double shot with steamed milk and cocoa dust.', 380, '1509042239860-f550ce710b93', { veg: true }),
    ],
  },
];

const CATEGORIES = [
  { name: 'All', image: img('1504674900247-0877df9cc836', 300) },
  { name: 'Biryani', image: img('1563379091339-03b21ab4a4f8', 300) },
  { name: 'Burgers', image: img('1568901346375-23c9450c58cd', 300) },
  { name: 'Pizza', image: img('1513104890138-7c749659a591', 300) },
  { name: 'Desi', image: img('1585937421612-70a008356fbe', 300) },
  { name: 'BBQ', image: img('1555939594-58d7cb561ad1', 300) },
  { name: 'Chinese', image: img('1585032226651-759b368d7246', 300) },
  { name: 'Healthy', image: img('1512621776951-a57141f2eefd', 300) },
  { name: 'Desserts', image: img('1551024506-0bccd828d307', 300) },
  { name: 'Coffee', image: img('1509042239860-f550ce710b93', 300) },
];

const rs = (n: number) => `Rs. ${n.toLocaleString('en-PK')}`;

type Tab = 'home' | 'explore' | 'orders' | 'favorites' | 'profile';
type CartItem = { dish: Dish; restaurant: Restaurant; qty: number };

export default function App() {
  const [fontsLoaded] = useFonts({
    Manrope_400Regular,
    Manrope_500Medium,
    Manrope_600SemiBold,
    Manrope_700Bold,
    Manrope_800ExtraBold,
  });
  const { width, height } = useWindowDimensions();
  const isDesktop = width > 960;

  const [tab, setTab] = useState<Tab>('home');
  const [category, setCategory] = useState('All');
  const [query, setQuery] = useState('');
  const [filters, setFilters] = useState<string[]>([]);
  const [openId, setOpenId] = useState<string | null>(null);
  const [cart, setCart] = useState<Record<string, CartItem>>({});
  const [favorites, setFavorites] = useState<string[]>(['forno', 'verde']);
  const [showCart, setShowCart] = useState(false);
  const [promo, setPromo] = useState('');
  const [promoApplied, setPromoApplied] = useState(false);
  const [payment, setPayment] = useState('Cash on delivery');
  const [order, setOrder] = useState<null | { id: string; total: number; items: number; from: string }>(null);
  const [toast, setToast] = useState('');
  const [reserveFor, setReserveFor] = useState<Restaurant | null>(null);
  const [reserveDay, setReserveDay] = useState('Today');
  const [reserveTime, setReserveTime] = useState('8:00 PM');
  const [guests, setGuests] = useState(2);
  const [notifications, setNotifications] = useState(true);
  const toastTimer = useRef<ReturnType<typeof setTimeout> | null>(null);

  const cartItems = Object.values(cart);
  const cartCount = cartItems.reduce((s, i) => s + i.qty, 0);
  const subtotal = cartItems.reduce((s, i) => s + i.qty * i.dish.price, 0);
  const deliveryFee = cartItems.length ? Math.max(...cartItems.map((i) => i.restaurant.fee)) : 0;
  const discount = promoApplied ? Math.min(400, Math.round(subtotal * 0.1)) : 0;
  const total = subtotal + deliveryFee - discount;

  const showToast = (msg: string) => {
    setToast(msg);
    if (toastTimer.current) clearTimeout(toastTimer.current);
    toastTimer.current = setTimeout(() => setToast(''), 2600);
  };

  const addToCart = (restaurant: Restaurant, dish: Dish) => {
    setCart((prev) => {
      const existing = prev[dish.id];
      return { ...prev, [dish.id]: { dish, restaurant, qty: (existing?.qty ?? 0) + 1 } };
    });
    showToast(`${dish.name} added to cart`);
  };

  const setQty = (dishId: string, delta: number) => {
    setCart((prev) => {
      const item = prev[dishId];
      if (!item) return prev;
      const qty = item.qty + delta;
      const next = { ...prev };
      if (qty <= 0) delete next[dishId];
      else next[dishId] = { ...item, qty };
      return next;
    });
  };

  const toggleFav = (id: string) =>
    setFavorites((prev) => (prev.includes(id) ? prev.filter((f) => f !== id) : [...prev, id]));

  const visibleRestaurants = useMemo(() => {
    let list = RESTAURANTS.filter(
      (r) => category === 'All' || r.categories.includes(category),
    );
    if (filters.includes('Free delivery')) list = list.filter((r) => r.fee === 0);
    if (filters.includes('4.7+ rated')) list = list.filter((r) => r.rating >= 4.7);
    if (filters.includes('Under 30 min')) list = list.filter((r) => r.mins <= 30);
    if (filters.includes('Offers')) list = list.filter((r) => r.offer);
    return list;
  }, [category, filters]);

  const searchResults = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return { restaurants: visibleRestaurants, dishes: [] as { dish: Dish; restaurant: Restaurant }[] };
    const restaurants = RESTAURANTS.filter(
      (r) =>
        r.name.toLowerCase().includes(q) ||
        r.cuisines.toLowerCase().includes(q) ||
        r.area.toLowerCase().includes(q),
    );
    const dishes = RESTAURANTS.flatMap((r) =>
      r.menu
        .filter((m) => m.name.toLowerCase().includes(q) || m.desc.toLowerCase().includes(q))
        .map((dish) => ({ dish, restaurant: r })),
    );
    return { restaurants, dishes };
  }, [query, visibleRestaurants]);

  const openRestaurant = RESTAURANTS.find((r) => r.id === openId) ?? null;

  const placeOrder = () => {
    const from = cartItems[0]?.restaurant.name ?? 'Mezban';
    setOrder({ id: 'MZB-2481', total, items: cartCount, from });
    setCart({});
    setPromoApplied(false);
    setPromo('');
    setShowCart(false);
    setOpenId(null);
    setTab('orders');
    showToast('Order placed — kitchen confirmed');
  };

  /* ------------------------------ pieces ------------------------------ */

  const Rating = ({ value, reviews }: { value: number; reviews?: string }) => (
    <View style={styles.ratingPill}>
      <Ionicons name="star" size={11} color="#fff" />
      <Text style={styles.ratingText}>
        {value.toFixed(1)}
        {reviews ? ` (${reviews})` : ''}
      </Text>
    </View>
  );

  const Heart = ({ id, light }: { id: string; light?: boolean }) => {
    const active = favorites.includes(id);
    return (
      <Pressable
        onPress={() => toggleFav(id)}
        style={[styles.heartBtn, light && styles.heartBtnLight]}
        hitSlop={8}
      >
        <Ionicons
          name={active ? 'heart' : 'heart-outline'}
          size={18}
          color={active ? C.clay : light ? '#fff' : C.ink}
        />
      </Pressable>
    );
  };

  const RestaurantCard = ({ r, wide }: { r: Restaurant; wide?: boolean }) => (
    <Pressable
      key={r.id}
      onPress={() => setOpenId(r.id)}
      style={[styles.restCard, wide && styles.restCardWide]}
    >
      <View>
        <Image source={{ uri: r.image }} style={[styles.restImage, wide && { height: 150 }]} />
        {r.offer ? (
          <View style={styles.offerTag}>
            <Ionicons name="pricetag" size={11} color="#fff" />
            <Text style={styles.offerText}>{r.offer}</Text>
          </View>
        ) : null}
        <View style={styles.heartOnImage}>
          {Heart({ id: r.id, light: true })}
        </View>
        <View style={styles.timeTag}>
          <Text style={styles.timeTagText}>{r.time}</Text>
        </View>
      </View>
      <View style={styles.restBody}>
        <View style={styles.rowBetween}>
          <Text style={styles.restName} numberOfLines={1}>{r.name}</Text>
          {Rating({ value: r.rating, reviews: r.reviews })}
        </View>
        <Text style={styles.restMeta} numberOfLines={1}>
          {r.cuisines} · {r.area}
        </Text>
        <View style={styles.metaRow}>
          <Ionicons name="bicycle-outline" size={14} color={C.sub} />
          <Text style={styles.metaText}>{r.fee === 0 ? 'Free delivery' : `${rs(r.fee)} delivery`}</Text>
          <View style={styles.dot} />
          <Text style={styles.metaText}>Min {rs(r.minOrder)}</Text>
          <View style={styles.dot} />
          <Text style={styles.metaText}>{r.distance}</Text>
        </View>
      </View>
    </Pressable>
  );

  const Stepper = ({ dishId }: { dishId: string }) => {
    const qty = cart[dishId]?.qty ?? 0;
    if (qty === 0) return null;
    return (
      <View style={styles.stepper}>
        <Pressable onPress={() => setQty(dishId, -1)} style={styles.stepBtn} hitSlop={6}>
          <Ionicons name="remove" size={15} color="#fff" />
        </Pressable>
        <Text style={styles.stepQty}>{qty}</Text>
        <Pressable onPress={() => setQty(dishId, 1)} style={styles.stepBtn} hitSlop={6}>
          <Ionicons name="add" size={15} color="#fff" />
        </Pressable>
      </View>
    );
  };

  const DishRow = ({ dish, restaurant }: { dish: Dish; restaurant: Restaurant }) => (
    <View key={dish.id} style={styles.dishRow}>
      <View style={{ flex: 1, paddingRight: 12 }}>
        {dish.tag ? <Text style={styles.dishTag}>{dish.tag.toUpperCase()}</Text> : null}
        <View style={styles.rowCenter}>
          <Text style={styles.dishName}>{dish.name}</Text>
          {dish.veg ? <View style={styles.vegDot}><View style={styles.vegDotInner} /></View> : null}
          {dish.spicy ? <Ionicons name="flame" size={13} color={C.clay} style={{ marginLeft: 4 }} /> : null}
        </View>
        <View style={[styles.rowCenter, { marginTop: 3 }]}>
          <Ionicons name="star" size={12} color={C.gold} />
          <Text style={styles.dishRating}>{dish.rating.toFixed(1)}</Text>
        </View>
        <Text style={styles.dishDesc} numberOfLines={2}>{dish.desc}</Text>
        <Text style={styles.dishPrice}>{rs(dish.price)}</Text>
      </View>
      <View style={styles.dishImageWrap}>
        <Image source={{ uri: dish.image }} style={styles.dishImage} />
        {cart[dish.id] ? (
          <View style={styles.dishAction}>{Stepper({ dishId: dish.id })}</View>
        ) : (
          <Pressable style={styles.addBtn} onPress={() => addToCart(restaurant, dish)}>
            <Text style={styles.addBtnText}>ADD</Text>
            <Ionicons name="add" size={14} color={C.green} />
          </Pressable>
        )}
      </View>
    </View>
  );

  const SectionHead = ({ title, action, onAction }: { title: string; action?: string; onAction?: () => void }) => (
    <View style={styles.sectionHead}>
      <Text style={styles.sectionTitle}>{title}</Text>
      {action ? (
        <Pressable onPress={onAction} hitSlop={8}>
          <Text style={styles.sectionAction}>{action}</Text>
        </Pressable>
      ) : null}
    </View>
  );

  /* ------------------------------ screens ------------------------------ */

  const HomeScreen = () => (
    <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.scrollPad}>
      <View style={styles.headerRow}>
        <Pressable style={{ flex: 1 }} onPress={() => showToast('Delivering to Gulberg, Lahore')}>
          <Text style={styles.deliverLabel}>DELIVER TO</Text>
          <View style={styles.rowCenter}>
            <Ionicons name="location" size={16} color={C.clay} />
            <Text style={styles.deliverPlace}>Gulberg, Lahore</Text>
            <Ionicons name="chevron-down" size={14} color={C.sub} />
          </View>
        </Pressable>
        <Pressable style={styles.iconCircle} onPress={() => showToast('No new notifications')}>
          <Ionicons name="notifications-outline" size={19} color={C.ink} />
          <View style={styles.bellDot} />
        </Pressable>
        <Pressable style={styles.avatar} onPress={() => setTab('profile')}>
          <Text style={styles.avatarText}>AR</Text>
        </Pressable>
      </View>

      <Text style={styles.greeting}>Assalam-o-Alaikum, Ali</Text>
      <Text style={styles.greetingSub}>What are you craving today?</Text>

      <Pressable style={styles.searchBar} onPress={() => setTab('explore')}>
        <Ionicons name="search" size={18} color={C.faint} />
        <Text style={styles.searchPlaceholder}>Search biryani, burgers, restaurants…</Text>
        <View style={styles.searchFilter}>
          <Ionicons name="options-outline" size={16} color={C.green} />
        </View>
      </Pressable>

      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.catScroll} contentContainerStyle={{ paddingHorizontal: 20, gap: 14 }}>
        {CATEGORIES.map((cat) => {
          const active = category === cat.name;
          return (
            <Pressable key={cat.name} style={styles.catItem} onPress={() => setCategory(cat.name)}>
              <View style={[styles.catImageWrap, active && styles.catImageActive]}>
                <Image source={{ uri: cat.image }} style={styles.catImage} />
              </View>
              <Text style={[styles.catLabel, active && { color: C.green, fontFamily: 'Manrope_800ExtraBold' }]}>
                {cat.name}
              </Text>
            </Pressable>
          );
        })}
      </ScrollView>

      <View style={styles.promoBanner}>
        <View style={{ flex: 1 }}>
          <Text style={styles.promoKicker}>MEZBAN10</Text>
          <Text style={styles.promoTitle}>10% off your first{'\n'}three orders</Text>
          <Text style={styles.promoSub}>Use code MEZBAN10 at checkout · up to Rs. 400</Text>
          <Pressable
            style={styles.promoBtn}
            onPress={() => { setPromo('MEZBAN10'); showToast('Code MEZBAN10 saved for checkout'); }}
          >
            <Text style={styles.promoBtnText}>Use code</Text>
          </Pressable>
        </View>
        <Image source={{ uri: img('1504674900247-0877df9cc836', 500) }} style={styles.promoImage} />
      </View>

      {SectionHead({ title: 'Popular near you', action: 'See all', onAction: () => setTab('explore') })}
      <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ paddingHorizontal: 20, gap: 14 }}>
        {[...RESTAURANTS].sort((a, b) => b.rating - a.rating).slice(0, 4).map((r) => (
          RestaurantCard({ r, wide: true })
        ))}
      </ScrollView>

      {SectionHead({ title: category === 'All' ? 'All restaurants' : `${category} near you` })}
      <View style={{ paddingHorizontal: 20, gap: 16 }}>
        {visibleRestaurants.map((r) => (
          RestaurantCard({ r })
        ))}
        {visibleRestaurants.length === 0 ? (
          <Text style={styles.emptyText}>No restaurants in this category yet.</Text>
        ) : null}
      </View>
    </ScrollView>
  );

  const ExploreScreen = () => (
    <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.scrollPad} keyboardShouldPersistTaps="handled">
      <Text style={styles.screenTitle}>Explore</Text>
      <Text style={styles.screenSub}>Find a restaurant or a dish you love.</Text>
      <View style={[styles.searchBar, { marginTop: 16 }]}>
        <Ionicons name="search" size={18} color={C.faint} />
        <TextInput
          value={query}
          onChangeText={setQuery}
          placeholder="Search dishes and restaurants…"
          placeholderTextColor={C.faint}
          style={styles.searchInput}
          returnKeyType="search"
        />
        {query ? (
          <Pressable onPress={() => setQuery('')} hitSlop={8}>
            <Ionicons name="close-circle" size={18} color={C.faint} />
          </Pressable>
        ) : null}
      </View>

      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginTop: 14 }} contentContainerStyle={{ paddingHorizontal: 20, gap: 8 }}>
        {['Free delivery', '4.7+ rated', 'Under 30 min', 'Offers'].map((f) => {
          const active = filters.includes(f);
          return (
            <Pressable
              key={f}
              style={[styles.filterChip, active && styles.filterChipActive]}
              onPress={() => setFilters(active ? filters.filter((x) => x !== f) : [...filters, f])}
            >
              {active ? <Ionicons name="checkmark" size={13} color="#fff" /> : null}
              <Text style={[styles.filterText, active && { color: '#fff' }]}>{f}</Text>
            </Pressable>
          );
        })}
      </ScrollView>

      {searchResults.dishes.length > 0 ? (
        <>
          {SectionHead({ title: 'Dishes' })}
          <View style={styles.cardList}>
            {searchResults.dishes.map(({ dish, restaurant }) => (
              <View key={dish.id}>
                <Text style={styles.dishFrom}>{restaurant.name} · {restaurant.area}</Text>
                {DishRow({ dish, restaurant })}
              </View>
            ))}
          </View>
        </>
      ) : null}

      {SectionHead({ title: query ? 'Restaurants' : 'Recommended for you' })}
      <View style={{ paddingHorizontal: 20, gap: 16 }}>
        {searchResults.restaurants.map((r) => (
          RestaurantCard({ r })
        ))}
        {searchResults.restaurants.length === 0 && searchResults.dishes.length === 0 ? (
          <View style={styles.emptyBox}>
            <Ionicons name="search-outline" size={30} color={C.faint} />
            <Text style={styles.emptyTitle}>Nothing found for “{query}”</Text>
            <Text style={styles.emptyText}>Try “biryani”, “burger” or a restaurant name.</Text>
          </View>
        ) : null}
      </View>
    </ScrollView>
  );

  const DetailScreen = (r: Restaurant) => (
    <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={{ paddingBottom: 130 }}>
      <View>
        <Image source={{ uri: r.image }} style={styles.detailHero} />
        <View style={styles.detailTopRow}>
          <Pressable style={styles.detailIconBtn} onPress={() => setOpenId(null)}>
            <Ionicons name="arrow-back" size={19} color={C.ink} />
          </Pressable>
          <View style={{ flexDirection: 'row', gap: 10 }}>
            <Pressable style={styles.detailIconBtn} onPress={() => showToast('Link copied — share it with friends')}>
              <Ionicons name="share-outline" size={18} color={C.ink} />
            </Pressable>
            <View style={styles.detailIconBtn}>{Heart({ id: r.id })}</View>
          </View>
        </View>
      </View>

      <View style={styles.detailCard}>
        <View style={styles.rowBetween}>
          <Text style={styles.detailName}>{r.name}</Text>
          {Rating({ value: r.rating, reviews: r.reviews })}
        </View>
        <Text style={styles.restMeta}>{r.cuisines}</Text>
        <Text style={styles.restMeta}>{r.area}, Lahore · {r.distance} away</Text>
        <View style={styles.detailStats}>
          <View style={styles.detailStat}>
            <Ionicons name="time-outline" size={17} color={C.green} />
            <Text style={styles.detailStatValue}>{r.time}</Text>
            <Text style={styles.detailStatLabel}>Delivery</Text>
          </View>
          <View style={styles.detailStatDivider} />
          <View style={styles.detailStat}>
            <Ionicons name="bicycle-outline" size={17} color={C.green} />
            <Text style={styles.detailStatValue}>{r.fee === 0 ? 'Free' : rs(r.fee)}</Text>
            <Text style={styles.detailStatLabel}>Delivery fee</Text>
          </View>
          <View style={styles.detailStatDivider} />
          <View style={styles.detailStat}>
            <Ionicons name="receipt-outline" size={17} color={C.green} />
            <Text style={styles.detailStatValue}>{rs(r.minOrder)}</Text>
            <Text style={styles.detailStatLabel}>Min. order</Text>
          </View>
        </View>
        {r.offer ? (
          <View style={styles.detailOffer}>
            <Ionicons name="pricetag" size={14} color={C.clay} />
            <Text style={styles.detailOfferText}>{r.offer}</Text>
          </View>
        ) : null}
        <Pressable style={styles.reserveBtn} onPress={() => setReserveFor(r)}>
          <Ionicons name="calendar-outline" size={16} color={C.green} />
          <Text style={styles.reserveBtnText}>Book a table</Text>
        </Pressable>
      </View>

      {SectionHead({ title: 'Menu' })}
      <View style={styles.cardList}>
        {r.menu.map((dish, i) => (
          <View key={dish.id}>
            {DishRow({ dish, restaurant: r })}
            {i < r.menu.length - 1 ? <View style={styles.dishDivider} /> : null}
          </View>
        ))}
      </View>
      <Text style={styles.menuNote}>Prices include GST. Please tell the restaurant about any allergies.</Text>
    </ScrollView>
  );

  const CartScreen = () => (
    <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={{ paddingBottom: 40 }}>
      <View style={styles.subHeader}>
        <Pressable style={styles.iconCircle} onPress={() => setShowCart(false)}>
          <Ionicons name="arrow-back" size={18} color={C.ink} />
        </Pressable>
        <Text style={styles.subHeaderTitle}>Your cart</Text>
        <View style={{ width: 38 }} />
      </View>

      {cartItems.length === 0 ? (
        <View style={styles.emptyBox}>
          <Ionicons name="bag-handle-outline" size={34} color={C.faint} />
          <Text style={styles.emptyTitle}>Your cart is empty</Text>
          <Text style={styles.emptyText}>Add something delicious from a restaurant near you.</Text>
          <Pressable style={styles.primaryBtn} onPress={() => { setShowCart(false); setTab('home'); }}>
            <Text style={styles.primaryBtnText}>Browse restaurants</Text>
          </Pressable>
        </View>
      ) : (
        <View style={{ paddingHorizontal: 20, gap: 16 }}>
          <View style={styles.whiteCard}>
            {cartItems.map((item, i) => (
              <View key={item.dish.id}>
                <View style={styles.cartRow}>
                  <Image source={{ uri: item.dish.image }} style={styles.cartImage} />
                  <View style={{ flex: 1 }}>
                    <Text style={styles.cartDishName} numberOfLines={1}>{item.dish.name}</Text>
                    <Text style={styles.cartFrom}>{item.restaurant.name}</Text>
                    <Text style={styles.cartPrice}>{rs(item.dish.price * item.qty)}</Text>
                  </View>
                  {Stepper({ dishId: item.dish.id })}
                </View>
                {i < cartItems.length - 1 ? <View style={styles.dishDivider} /> : null}
              </View>
            ))}
          </View>

          <View style={styles.whiteCard}>
            <Text style={styles.cardTitle}>Promo code</Text>
            {promoApplied ? (
              <View style={styles.promoAppliedRow}>
                <Ionicons name="checkmark-circle" size={18} color={C.green} />
                <Text style={styles.promoAppliedText}>MEZBAN10 applied — you saved {rs(discount)}</Text>
                <Pressable onPress={() => setPromoApplied(false)} hitSlop={8}>
                  <Text style={styles.removeText}>Remove</Text>
                </Pressable>
              </View>
            ) : (
              <View style={styles.promoRow}>
                <TextInput
                  value={promo}
                  onChangeText={setPromo}
                  placeholder="Try MEZBAN10"
                  placeholderTextColor={C.faint}
                  autoCapitalize="characters"
                  style={styles.promoInput}
                />
                <Pressable
                  style={styles.promoApply}
                  onPress={() => {
                    if (promo.trim().toUpperCase() === 'MEZBAN10') {
                      setPromoApplied(true);
                      showToast('Promo applied');
                    } else {
                      showToast('That code is not valid');
                    }
                  }}
                >
                  <Text style={styles.promoApplyText}>Apply</Text>
                </Pressable>
              </View>
            )}
          </View>

          <View style={styles.whiteCard}>
            <Text style={styles.cardTitle}>Delivery address</Text>
            <View style={styles.addressRow}>
              <View style={styles.addressIcon}>
                <Ionicons name="home-outline" size={17} color={C.green} />
              </View>
              <View style={{ flex: 1 }}>
                <Text style={styles.addressTitle}>Home</Text>
                <Text style={styles.addressSub}>House 12, Street 4, Gulberg III, Lahore</Text>
              </View>
              <Pressable onPress={() => showToast('Address book coming with your account')} hitSlop={8}>
                <Text style={styles.changeText}>Change</Text>
              </Pressable>
            </View>
            <View style={styles.dishDivider} />
            <Text style={[styles.cardTitle, { marginTop: 4 }]}>Payment</Text>
            {['Cash on delivery', 'Debit / credit card', 'JazzCash'].map((method) => (
              <Pressable key={method} style={styles.payRow} onPress={() => setPayment(method)}>
                <Ionicons
                  name={method === 'Cash on delivery' ? 'cash-outline' : method === 'JazzCash' ? 'phone-portrait-outline' : 'card-outline'}
                  size={19}
                  color={C.sub}
                />
                <Text style={styles.payText}>{method}</Text>
                <View style={[styles.radio, payment === method && styles.radioActive]}>
                  {payment === method ? <View style={styles.radioDot} /> : null}
                </View>
              </Pressable>
            ))}
          </View>

          <View style={styles.whiteCard}>
            <Text style={styles.cardTitle}>Bill details</Text>
            <View style={styles.billRow}><Text style={styles.billLabel}>Subtotal</Text><Text style={styles.billValue}>{rs(subtotal)}</Text></View>
            <View style={styles.billRow}><Text style={styles.billLabel}>Delivery fee</Text><Text style={styles.billValue}>{deliveryFee === 0 ? 'Free' : rs(deliveryFee)}</Text></View>
            {discount > 0 ? (
              <View style={styles.billRow}><Text style={[styles.billLabel, { color: C.green }]}>Promo discount</Text><Text style={[styles.billValue, { color: C.green }]}>− {rs(discount)}</Text></View>
            ) : null}
            <View style={styles.dishDivider} />
            <View style={styles.billRow}><Text style={styles.billTotalLabel}>To pay</Text><Text style={styles.billTotal}>{rs(total)}</Text></View>
          </View>

          <Pressable style={styles.checkoutBtn} onPress={placeOrder}>
            <Text style={styles.checkoutText}>Place order</Text>
            <Text style={styles.checkoutTotal}>{rs(total)}</Text>
          </Pressable>
          <Text style={styles.menuNote}>By placing this order you agree to Mezban’s terms. Demo checkout — no real payment is taken.</Text>
        </View>
      )}
    </ScrollView>
  );

  const OrdersScreen = () => (
    <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.scrollPad}>
      <Text style={styles.screenTitle}>Orders</Text>
      <Text style={styles.screenSub}>Track live orders and reorder your favourites.</Text>

      {order ? (
        <View style={[styles.whiteCard, { marginHorizontal: 20, marginTop: 18 }]}>
          <View style={styles.rowBetween}>
            <View>
              <Text style={styles.orderFrom}>{order.from}</Text>
              <Text style={styles.cartFrom}>Order {order.id} · {order.items} items · {rs(order.total)}</Text>
            </View>
            <View style={styles.liveBadge}><View style={styles.liveDot} /><Text style={styles.liveText}>LIVE</Text></View>
          </View>
          <View style={styles.trackWrap}>
            {[
              { icon: 'receipt-outline', label: 'Order confirmed', done: true },
              { icon: 'restaurant-outline', label: 'Kitchen is preparing', done: true },
              { icon: 'bicycle-outline', label: 'Rider on the way', done: false },
              { icon: 'home-outline', label: 'Delivered', done: false },
            ].map((step, i, arr) => (
              <View key={step.label} style={styles.trackStep}>
                <View style={styles.trackIconCol}>
                  <View style={[styles.trackIcon, step.done && styles.trackIconDone]}>
                    <Ionicons name={step.icon as never} size={16} color={step.done ? '#fff' : C.faint} />
                  </View>
                  {i < arr.length - 1 ? <View style={[styles.trackLine, step.done && { backgroundColor: C.green }]} /> : null}
                </View>
                <Text style={[styles.trackLabel, step.done && { color: C.ink, fontFamily: 'Manrope_700Bold' }]}>{step.label}</Text>
                {i === 1 ? <Text style={styles.trackEta}>Arriving in ~25 min</Text> : null}
              </View>
            ))}
          </View>
          <View style={styles.riderRow}>
            <View style={styles.avatar}><Text style={styles.avatarText}>US</Text></View>
            <View style={{ flex: 1 }}>
              <Text style={styles.addressTitle}>Usman — your rider</Text>
              <Text style={styles.addressSub}>4.9 rating · Honda CD 70 · LEA-4821</Text>
            </View>
            <Pressable style={styles.callBtn} onPress={() => showToast('Calling rider… (demo)')}>
              <Ionicons name="call" size={16} color="#fff" />
            </Pressable>
          </View>
        </View>
      ) : null}

      {SectionHead({ title: 'Past orders' })}
      <View style={{ paddingHorizontal: 20, gap: 12 }}>
        {[
          { r: RESTAURANTS[3], items: 'Chicken Dum Biryani × 2, Kheer Cup', total: 1180, when: 'Yesterday, 8:42 PM' },
          { r: RESTAURANTS[1], items: 'Smash Stack Burger, Loaded Cheese Fries', total: 1539, when: '12 Dec, 7:15 PM' },
          { r: RESTAURANTS[2], items: 'Margherita Classica, Alfredo Pasta', total: 2549, when: '8 Dec, 9:03 PM' },
        ].map((past) => (
          <View key={past.when} style={styles.whiteCard}>
            <View style={styles.rowBetween}>
              <Text style={styles.orderFrom}>{past.r.name}</Text>
              <View style={styles.deliveredBadge}><Text style={styles.deliveredText}>Delivered</Text></View>
            </View>
            <Text style={styles.cartFrom}>{past.when}</Text>
            <Text style={[styles.addressSub, { marginTop: 6 }]}>{past.items}</Text>
            <View style={[styles.rowBetween, { marginTop: 12 }]}>
              <Text style={styles.billTotal}>{rs(past.total)}</Text>
              <Pressable
                style={styles.reorderBtn}
                onPress={() => { addToCart(past.r, past.r.menu[0]); }}
              >
                <Ionicons name="repeat" size={14} color={C.green} />
                <Text style={styles.reorderText}>Reorder</Text>
              </Pressable>
            </View>
          </View>
        ))}
      </View>
    </ScrollView>
  );

  const FavoritesScreen = () => {
    const favs = RESTAURANTS.filter((r) => favorites.includes(r.id));
    return (
      <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.scrollPad}>
        <Text style={styles.screenTitle}>Favourites</Text>
        <Text style={styles.screenSub}>Places you keep coming back to.</Text>
        <View style={{ paddingHorizontal: 20, gap: 16, marginTop: 18 }}>
          {favs.map((r) => (
            RestaurantCard({ r })
          ))}
          {favs.length === 0 ? (
            <View style={styles.emptyBox}>
              <Ionicons name="heart-outline" size={32} color={C.faint} />
              <Text style={styles.emptyTitle}>No favourites yet</Text>
              <Text style={styles.emptyText}>Tap the heart on any restaurant to save it here.</Text>
            </View>
          ) : null}
        </View>
      </ScrollView>
    );
  };

  const ProfileScreen = () => (
    <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.scrollPad}>
      <Text style={styles.screenTitle}>Profile</Text>
      <View style={[styles.whiteCard, { marginHorizontal: 20, marginTop: 18 }]}>
        <View style={styles.rowCenter}>
          <View style={[styles.avatar, { width: 56, height: 56, borderRadius: 28 }]}>
            <Text style={[styles.avatarText, { fontSize: 19 }]}>AR</Text>
          </View>
          <View style={{ marginLeft: 14, flex: 1 }}>
            <Text style={styles.profileName}>Ali Raza</Text>
            <Text style={styles.addressSub}>ali.raza@example.com</Text>
            <Text style={styles.addressSub}>+92 300 1234567</Text>
          </View>
          <Pressable onPress={() => showToast('Edit profile (demo)')} hitSlop={8}>
            <Ionicons name="create-outline" size={19} color={C.sub} />
          </Pressable>
        </View>
        <View style={styles.profileStats}>
          <View style={styles.profileStat}><Text style={styles.profileStatValue}>24</Text><Text style={styles.detailStatLabel}>Orders</Text></View>
          <View style={styles.detailStatDivider} />
          <View style={styles.profileStat}><Text style={styles.profileStatValue}>{favorites.length}</Text><Text style={styles.detailStatLabel}>Favourites</Text></View>
          <View style={styles.detailStatDivider} />
          <View style={styles.profileStat}><Text style={styles.profileStatValue}>1,240</Text><Text style={styles.detailStatLabel}>Points</Text></View>
        </View>
      </View>

      <View style={[styles.whiteCard, { marginHorizontal: 20, marginTop: 16, paddingVertical: 6 }]}>
        {[
          { icon: 'location-outline', label: 'Saved addresses', sub: 'Home · Office' },
          { icon: 'card-outline', label: 'Payment methods', sub: 'Cash · JazzCash' },
          { icon: 'pricetag-outline', label: 'Offers & vouchers', sub: 'MEZBAN10 active' },
          { icon: 'calendar-outline', label: 'My reservations', sub: 'No upcoming bookings' },
          { icon: 'help-circle-outline', label: 'Help & support', sub: 'Chat with us anytime' },
        ].map((row, i, arr) => (
          <View key={row.label}>
            <Pressable style={styles.profileRow} onPress={() => showToast(`${row.label} (demo)`)}>
              <View style={styles.addressIcon}>
                <Ionicons name={row.icon as never} size={17} color={C.green} />
              </View>
              <View style={{ flex: 1 }}>
                <Text style={styles.addressTitle}>{row.label}</Text>
                <Text style={styles.addressSub}>{row.sub}</Text>
              </View>
              <Ionicons name="chevron-forward" size={16} color={C.faint} />
            </Pressable>
            {i < arr.length - 1 ? <View style={styles.dishDivider} /> : null}
          </View>
        ))}
        <View style={styles.dishDivider} />
        <View style={styles.profileRow}>
          <View style={styles.addressIcon}>
            <Ionicons name="notifications-outline" size={17} color={C.green} />
          </View>
          <View style={{ flex: 1 }}>
            <Text style={styles.addressTitle}>Notifications</Text>
            <Text style={styles.addressSub}>Order updates and offers</Text>
          </View>
          <Switch
            value={notifications}
            onValueChange={setNotifications}
            trackColor={{ true: C.green, false: C.line }}
            thumbColor="#fff"
          />
        </View>
      </View>
      <Text style={styles.menuNote}>Mezban v1.0 · Made with React Native</Text>
    </ScrollView>
  );

  /* ------------------------------ shell ------------------------------ */

  if (!fontsLoaded) {
    return <View style={{ flex: 1, backgroundColor: C.bg }} />;
  }

  const tabs: { key: Tab; label: string; icon: string; activeIcon: string }[] = [
    { key: 'home', label: 'Home', icon: 'home-outline', activeIcon: 'home' },
    { key: 'explore', label: 'Explore', icon: 'compass-outline', activeIcon: 'compass' },
    { key: 'orders', label: 'Orders', icon: 'receipt-outline', activeIcon: 'receipt' },
    { key: 'favorites', label: 'Favourites', icon: 'heart-outline', activeIcon: 'heart' },
    { key: 'profile', label: 'Profile', icon: 'person-outline', activeIcon: 'person' },
  ];

  const phone = (
    <View style={[styles.phone, isDesktop && styles.phoneDesktop, isDesktop && { height: Math.min(880, height - 48) }]}>
      <ExpoStatusBar style="dark" />
      <View style={{ flex: 1 }}>
        {showCart ? (
          CartScreen()
        ) : openRestaurant ? (
          DetailScreen(openRestaurant)
        ) : tab === 'home' ? (
          HomeScreen()
        ) : tab === 'explore' ? (
          ExploreScreen()
        ) : tab === 'orders' ? (
          OrdersScreen()
        ) : tab === 'favorites' ? (
          FavoritesScreen()
        ) : (
          ProfileScreen()
        )}
      </View>

      {cartCount > 0 && !showCart ? (
        <Pressable style={styles.cartBar} onPress={() => setShowCart(true)}>
          <View style={styles.cartBarLeft}>
            <View style={styles.cartCountBadge}><Text style={styles.cartCountText}>{cartCount}</Text></View>
            <Text style={styles.cartBarText}>View cart</Text>
          </View>
          <Text style={styles.cartBarTotal}>{rs(subtotal)}</Text>
        </Pressable>
      ) : null}

      {toast ? (
        <View style={[styles.toast, cartCount > 0 && !showCart && { bottom: 150 }]}>
          <Ionicons name="checkmark-circle" size={16} color="#8FD0A8" />
          <Text style={styles.toastText}>{toast}</Text>
        </View>
      ) : null}

      <View style={styles.tabBar}>
        {tabs.map((t) => {
          const active = tab === t.key && !openRestaurant && !showCart;
          return (
            <Pressable
              key={t.key}
              style={styles.tabItem}
              onPress={() => { setTab(t.key); setOpenId(null); setShowCart(false); }}
            >
              <Ionicons name={(active ? t.activeIcon : t.icon) as never} size={22} color={active ? C.green : C.faint} />
              <Text style={[styles.tabLabel, active && styles.tabLabelActive]}>{t.label}</Text>
              {t.key === 'orders' && order ? <View style={styles.tabDot} /> : null}
            </Pressable>
          );
        })}
      </View>

      <Modal visible={!!reserveFor} transparent animationType="slide" onRequestClose={() => setReserveFor(null)}>
        <Pressable style={styles.modalBackdrop} onPress={() => setReserveFor(null)}>
          <Pressable style={styles.sheet} onPress={() => {}}>
            <View style={styles.sheetHandle} />
            <Text style={styles.sheetTitle}>Book a table</Text>
            <Text style={styles.addressSub}>{reserveFor?.name} · {reserveFor?.area}, Lahore</Text>

            <Text style={styles.sheetLabel}>Day</Text>
            <View style={styles.chipRow}>
              {['Today', 'Tomorrow', 'Saturday', 'Sunday'].map((day) => (
                <Pressable
                  key={day}
                  style={[styles.filterChip, reserveDay === day && styles.filterChipActive]}
                  onPress={() => setReserveDay(day)}
                >
                  <Text style={[styles.filterText, reserveDay === day && { color: '#fff' }]}>{day}</Text>
                </Pressable>
              ))}
            </View>

            <Text style={styles.sheetLabel}>Time</Text>
            <View style={styles.chipRow}>
              {['1:00 PM', '4:00 PM', '7:00 PM', '8:00 PM', '9:30 PM'].map((time) => (
                <Pressable
                  key={time}
                  style={[styles.filterChip, reserveTime === time && styles.filterChipActive]}
                  onPress={() => setReserveTime(time)}
                >
                  <Text style={[styles.filterText, reserveTime === time && { color: '#fff' }]}>{time}</Text>
                </Pressable>
              ))}
            </View>

            <View style={[styles.rowBetween, { marginTop: 20 }]}>
              <View>
                <Text style={styles.addressTitle}>Guests</Text>
                <Text style={styles.addressSub}>How many people?</Text>
              </View>
              <View style={styles.guestStepper}>
                <Pressable style={styles.guestBtn} onPress={() => setGuests(Math.max(1, guests - 1))}>
                  <Ionicons name="remove" size={16} color={C.ink} />
                </Pressable>
                <Text style={styles.guestCount}>{guests}</Text>
                <Pressable style={styles.guestBtn} onPress={() => setGuests(Math.min(12, guests + 1))}>
                  <Ionicons name="add" size={16} color={C.ink} />
                </Pressable>
              </View>
            </View>

            <Pressable
              style={[styles.checkoutBtn, { marginTop: 24 }]}
              onPress={() => {
                const name = reserveFor?.name;
                setReserveFor(null);
                showToast(`Table booked at ${name} — ${reserveDay}, ${reserveTime}, ${guests} guests`);
              }}
            >
              <Text style={styles.checkoutText}>Confirm reservation</Text>
            </Pressable>
          </Pressable>
        </Pressable>
      </Modal>
    </View>
  );

  if (!isDesktop) return phone;

  return (
    <View style={styles.desktopWrap}>
      <View style={styles.desktopCopy}>
        <View style={styles.logoRow}>
          <View style={styles.logoMark}>
            <Ionicons name="restaurant" size={20} color="#fff" />
          </View>
          <Text style={styles.logoText}>Mezban</Text>
        </View>
        <Text style={styles.desktopTitle}>Lahore’s best{'\n'}restaurants,{'\n'}one app.</Text>
        <Text style={styles.desktopSub}>
          Discover top-rated places near you, order in a few taps, book a table,
          and track your rider live — built with React Native for iOS, Android and web.
        </Text>
        {[
          '8 curated restaurants with full menus',
          'Cart, promo codes and checkout',
          'Live order tracking and table booking',
        ].map((line) => (
          <View key={line} style={styles.desktopFeature}>
            <Ionicons name="checkmark-circle" size={18} color={C.green} />
            <Text style={styles.desktopFeatureText}>{line}</Text>
          </View>
        ))}
        <Text style={styles.desktopHint}>Try the live app on the right — it is fully interactive.</Text>
      </View>
      {phone}
    </View>
  );
}

const shadow = {
  shadowColor: '#3A2E1E',
  shadowOffset: { width: 0, height: 6 },
  shadowOpacity: 0.07,
  shadowRadius: 16,
  elevation: 3,
};

const styles = StyleSheet.create({
  phone: { flex: 1, backgroundColor: C.bg, width: '100%' },
  phoneDesktop: {
    width: 412,
    flexGrow: 0,
    flexShrink: 0,
    flexBasis: 'auto',
    borderRadius: 40,
    overflow: 'hidden',
    borderWidth: 1,
    borderColor: '#E3D9C8',
    shadowColor: '#2A2118',
    shadowOffset: { width: 0, height: 24 },
    shadowOpacity: 0.22,
    shadowRadius: 48,
    elevation: 12,
  },
  desktopWrap: {
    flex: 1,
    width: '100%',
    height: '100%',
    backgroundColor: '#F1E9DB',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 72,
    paddingHorizontal: 48,
  },
  desktopCopy: { maxWidth: 460 },
  logoRow: { flexDirection: 'row', alignItems: 'center', gap: 10, marginBottom: 34 },
  logoMark: {
    width: 40, height: 40, borderRadius: 12, backgroundColor: C.green,
    alignItems: 'center', justifyContent: 'center',
  },
  logoText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 22, color: C.ink, letterSpacing: -0.4 },
  desktopTitle: {
    fontFamily: 'Manrope_800ExtraBold', fontSize: 54, lineHeight: 60,
    color: C.ink, letterSpacing: -1.4,
  },
  desktopSub: {
    fontFamily: 'Manrope_500Medium', fontSize: 16.5, lineHeight: 26,
    color: '#6B6154', marginTop: 20, marginBottom: 28,
  },
  desktopFeature: { flexDirection: 'row', alignItems: 'center', gap: 10, marginBottom: 12 },
  desktopFeatureText: { fontFamily: 'Manrope_600SemiBold', fontSize: 15, color: C.ink },
  desktopHint: { fontFamily: 'Manrope_500Medium', fontSize: 13.5, color: C.faint, marginTop: 26 },

  scrollPad: { paddingTop: 54, paddingBottom: 130 },
  rowCenter: { flexDirection: 'row', alignItems: 'center' },
  rowBetween: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },

  headerRow: { flexDirection: 'row', alignItems: 'center', paddingHorizontal: 20, gap: 10 },
  deliverLabel: { fontFamily: 'Manrope_700Bold', fontSize: 10.5, letterSpacing: 1.2, color: C.faint },
  deliverPlace: { fontFamily: 'Manrope_800ExtraBold', fontSize: 16, color: C.ink, marginHorizontal: 4 },
  iconCircle: {
    width: 38, height: 38, borderRadius: 19, backgroundColor: C.card,
    alignItems: 'center', justifyContent: 'center', borderWidth: 1, borderColor: C.line,
  },
  bellDot: {
    position: 'absolute', top: 9, right: 10, width: 7, height: 7,
    borderRadius: 4, backgroundColor: C.clay, borderWidth: 1.5, borderColor: '#fff',
  },
  avatar: {
    width: 38, height: 38, borderRadius: 19, backgroundColor: C.green,
    alignItems: 'center', justifyContent: 'center',
  },
  avatarText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 13, color: '#fff' },

  greeting: {
    fontFamily: 'Manrope_800ExtraBold', fontSize: 25, color: C.ink,
    letterSpacing: -0.6, paddingHorizontal: 20, marginTop: 22,
  },
  greetingSub: { fontFamily: 'Manrope_500Medium', fontSize: 14.5, color: C.sub, paddingHorizontal: 20, marginTop: 3 },

  searchBar: {
    flexDirection: 'row', alignItems: 'center', gap: 10,
    backgroundColor: C.card, borderWidth: 1, borderColor: C.line,
    borderRadius: 16, paddingHorizontal: 14, height: 52,
    marginHorizontal: 20, marginTop: 18, ...shadow,
  },
  searchPlaceholder: { flex: 1, fontFamily: 'Manrope_500Medium', fontSize: 14, color: C.faint },
  searchInput: { flex: 1, fontFamily: 'Manrope_600SemiBold', fontSize: 14.5, color: C.ink, outlineStyle: 'none' } as never,
  searchFilter: {
    width: 32, height: 32, borderRadius: 10, backgroundColor: C.greenSoft,
    alignItems: 'center', justifyContent: 'center',
  },

  catScroll: { marginTop: 20 },
  catItem: { alignItems: 'center', width: 62 },
  catImageWrap: {
    width: 58, height: 58, borderRadius: 29, padding: 2.5,
    borderWidth: 2, borderColor: 'transparent',
  },
  catImageActive: { borderColor: C.green },
  catImage: { width: '100%', height: '100%', borderRadius: 27 },
  catLabel: { fontFamily: 'Manrope_600SemiBold', fontSize: 12, color: C.sub, marginTop: 6 },

  promoBanner: {
    flexDirection: 'row', backgroundColor: C.green, borderRadius: 22,
    marginHorizontal: 20, marginTop: 22, padding: 18, overflow: 'hidden', ...shadow,
  },
  promoKicker: { fontFamily: 'Manrope_800ExtraBold', fontSize: 11, letterSpacing: 1.6, color: '#E9C46A' },
  promoTitle: { fontFamily: 'Manrope_800ExtraBold', fontSize: 20, lineHeight: 26, color: '#fff', marginTop: 6, letterSpacing: -0.4 },
  promoSub: { fontFamily: 'Manrope_500Medium', fontSize: 12, color: '#C9DCD0', marginTop: 6, maxWidth: 190 },
  promoBtn: {
    alignSelf: 'flex-start', backgroundColor: '#fff', borderRadius: 999,
    paddingHorizontal: 14, paddingVertical: 8, marginTop: 14,
  },
  promoBtnText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 12.5, color: C.green },
  promoImage: { width: 104, height: 128, borderRadius: 16, marginLeft: 12 },

  sectionHead: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between',
    paddingHorizontal: 20, marginTop: 26, marginBottom: 14,
  },
  sectionTitle: { fontFamily: 'Manrope_800ExtraBold', fontSize: 18.5, color: C.ink, letterSpacing: -0.4 },
  sectionAction: { fontFamily: 'Manrope_700Bold', fontSize: 13, color: C.clay },

  restCard: {
    backgroundColor: C.card, borderRadius: 20, overflow: 'hidden',
    borderWidth: 1, borderColor: C.line, ...shadow,
  },
  restCardWide: { width: 272 },
  restImage: { width: '100%', height: 168 },
  offerTag: {
    position: 'absolute', left: 12, bottom: 12, flexDirection: 'row', alignItems: 'center', gap: 5,
    backgroundColor: C.clay, borderRadius: 8, paddingHorizontal: 8, paddingVertical: 5,
  },
  offerText: { fontFamily: 'Manrope_700Bold', fontSize: 11, color: '#fff' },
  heartOnImage: { position: 'absolute', top: 10, right: 10 },
  heartBtn: {
    width: 34, height: 34, borderRadius: 17, backgroundColor: C.card,
    alignItems: 'center', justifyContent: 'center',
  },
  heartBtnLight: { backgroundColor: 'rgba(29,26,22,0.38)' },
  timeTag: {
    position: 'absolute', right: 12, bottom: 12, backgroundColor: '#fff',
    borderRadius: 8, paddingHorizontal: 8, paddingVertical: 5,
  },
  timeTagText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 11, color: C.ink },
  restBody: { padding: 14 },
  restName: { flex: 1, fontFamily: 'Manrope_800ExtraBold', fontSize: 16.5, color: C.ink, letterSpacing: -0.3, marginRight: 8 },
  restMeta: { fontFamily: 'Manrope_500Medium', fontSize: 13, color: C.sub, marginTop: 3 },
  ratingPill: {
    flexDirection: 'row', alignItems: 'center', gap: 3, backgroundColor: C.green,
    borderRadius: 8, paddingHorizontal: 7, paddingVertical: 4,
  },
  ratingText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 11.5, color: '#fff' },
  metaRow: { flexDirection: 'row', alignItems: 'center', gap: 5, marginTop: 9 },
  metaText: { fontFamily: 'Manrope_600SemiBold', fontSize: 12, color: C.sub },
  dot: { width: 3, height: 3, borderRadius: 2, backgroundColor: C.faint, marginHorizontal: 2 },

  screenTitle: {
    fontFamily: 'Manrope_800ExtraBold', fontSize: 27, color: C.ink,
    letterSpacing: -0.7, paddingHorizontal: 20,
  },
  screenSub: { fontFamily: 'Manrope_500Medium', fontSize: 14, color: C.sub, paddingHorizontal: 20, marginTop: 4 },

  filterChip: {
    flexDirection: 'row', alignItems: 'center', gap: 5, backgroundColor: C.card,
    borderWidth: 1, borderColor: C.line, borderRadius: 999, paddingHorizontal: 13, paddingVertical: 8,
  },
  filterChipActive: { backgroundColor: C.green, borderColor: C.green },
  filterText: { fontFamily: 'Manrope_700Bold', fontSize: 12.5, color: C.ink },
  chipRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },

  cardList: {
    backgroundColor: C.card, borderRadius: 20, borderWidth: 1, borderColor: C.line,
    marginHorizontal: 20, paddingHorizontal: 16, paddingVertical: 6, ...shadow,
  },
  dishFrom: { fontFamily: 'Manrope_700Bold', fontSize: 11.5, color: C.clay, marginTop: 12 },
  dishRow: { flexDirection: 'row', paddingVertical: 14 },
  dishTag: { fontFamily: 'Manrope_800ExtraBold', fontSize: 10, letterSpacing: 1.1, color: C.clay, marginBottom: 4 },
  dishName: { fontFamily: 'Manrope_700Bold', fontSize: 15, color: C.ink, flexShrink: 1 },
  vegDot: {
    width: 14, height: 14, borderRadius: 3, borderWidth: 1.4, borderColor: '#2E7D32',
    alignItems: 'center', justifyContent: 'center', marginLeft: 7,
  },
  vegDotInner: { width: 6, height: 6, borderRadius: 3, backgroundColor: '#2E7D32' },
  dishRating: { fontFamily: 'Manrope_700Bold', fontSize: 12, color: C.sub, marginLeft: 3 },
  dishDesc: { fontFamily: 'Manrope_500Medium', fontSize: 12.5, lineHeight: 17, color: C.sub, marginTop: 5 },
  dishPrice: { fontFamily: 'Manrope_800ExtraBold', fontSize: 14.5, color: C.ink, marginTop: 8 },
  dishImageWrap: { width: 104 },
  dishImage: { width: 104, height: 96, borderRadius: 14 },
  dishAction: { alignSelf: 'center', marginTop: -16 },
  addBtn: {
    alignSelf: 'center', marginTop: -16, flexDirection: 'row', alignItems: 'center', gap: 2,
    backgroundColor: '#fff', borderWidth: 1, borderColor: C.line, borderRadius: 10,
    paddingHorizontal: 16, paddingVertical: 7, ...shadow,
  },
  addBtnText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 12.5, color: C.green, letterSpacing: 0.6 },
  dishDivider: { height: 1, backgroundColor: C.line },
  stepper: {
    flexDirection: 'row', alignItems: 'center', backgroundColor: C.green,
    borderRadius: 10, paddingHorizontal: 4, paddingVertical: 4, ...shadow,
  },
  stepBtn: { width: 26, height: 24, alignItems: 'center', justifyContent: 'center' },
  stepQty: { fontFamily: 'Manrope_800ExtraBold', fontSize: 13.5, color: '#fff', minWidth: 18, textAlign: 'center' },
  menuNote: {
    fontFamily: 'Manrope_500Medium', fontSize: 12, color: C.faint,
    textAlign: 'center', paddingHorizontal: 32, marginTop: 18, lineHeight: 17,
  },

  detailHero: { width: '100%', height: 248 },
  detailTopRow: {
    position: 'absolute', top: 48, left: 16, right: 16,
    flexDirection: 'row', justifyContent: 'space-between',
  },
  detailIconBtn: {
    width: 38, height: 38, borderRadius: 19, backgroundColor: '#fff',
    alignItems: 'center', justifyContent: 'center', ...shadow,
  },
  detailCard: {
    backgroundColor: C.card, borderRadius: 22, borderWidth: 1, borderColor: C.line,
    marginHorizontal: 16, marginTop: -34, padding: 18, ...shadow,
  },
  detailName: { flex: 1, fontFamily: 'Manrope_800ExtraBold', fontSize: 22, color: C.ink, letterSpacing: -0.5, marginRight: 8 },
  detailStats: { flexDirection: 'row', alignItems: 'center', marginTop: 16 },
  detailStat: { flex: 1, alignItems: 'center', gap: 2 },
  detailStatValue: { fontFamily: 'Manrope_800ExtraBold', fontSize: 13.5, color: C.ink },
  detailStatLabel: { fontFamily: 'Manrope_600SemiBold', fontSize: 11, color: C.faint },
  detailStatDivider: { width: 1, height: 38, backgroundColor: C.line },
  detailOffer: {
    flexDirection: 'row', alignItems: 'center', gap: 7, backgroundColor: C.claySoft,
    borderRadius: 12, paddingHorizontal: 12, paddingVertical: 10, marginTop: 16,
  },
  detailOfferText: { fontFamily: 'Manrope_700Bold', fontSize: 13, color: C.clay },
  reserveBtn: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 7,
    borderWidth: 1.4, borderColor: C.green, borderRadius: 14, paddingVertical: 12, marginTop: 12,
  },
  reserveBtnText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 14, color: C.green },

  subHeader: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between',
    paddingHorizontal: 20, paddingTop: 54, marginBottom: 18,
  },
  subHeaderTitle: { fontFamily: 'Manrope_800ExtraBold', fontSize: 19, color: C.ink },
  whiteCard: {
    backgroundColor: C.card, borderRadius: 20, borderWidth: 1, borderColor: C.line,
    padding: 16, ...shadow,
  },
  cardTitle: { fontFamily: 'Manrope_800ExtraBold', fontSize: 15, color: C.ink, marginBottom: 12 },
  cartRow: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 10 },
  cartImage: { width: 54, height: 54, borderRadius: 12 },
  cartDishName: { fontFamily: 'Manrope_700Bold', fontSize: 14.5, color: C.ink },
  cartFrom: { fontFamily: 'Manrope_500Medium', fontSize: 12, color: C.sub, marginTop: 2 },
  cartPrice: { fontFamily: 'Manrope_800ExtraBold', fontSize: 13.5, color: C.ink, marginTop: 5 },

  promoRow: { flexDirection: 'row', gap: 10 },
  promoInput: {
    flex: 1, backgroundColor: C.bg, borderWidth: 1, borderColor: C.line, borderRadius: 12,
    paddingHorizontal: 14, height: 46, fontFamily: 'Manrope_700Bold', fontSize: 14, color: C.ink,
    outlineStyle: 'none',
  } as never,
  promoApply: {
    backgroundColor: C.green, borderRadius: 12, paddingHorizontal: 18,
    alignItems: 'center', justifyContent: 'center',
  },
  promoApplyText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 13.5, color: '#fff' },
  promoAppliedRow: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  promoAppliedText: { flex: 1, fontFamily: 'Manrope_700Bold', fontSize: 13, color: C.green },
  removeText: { fontFamily: 'Manrope_700Bold', fontSize: 12.5, color: C.clay },

  addressRow: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  addressIcon: {
    width: 38, height: 38, borderRadius: 12, backgroundColor: C.greenSoft,
    alignItems: 'center', justifyContent: 'center',
  },
  addressTitle: { fontFamily: 'Manrope_700Bold', fontSize: 14.5, color: C.ink },
  addressSub: { fontFamily: 'Manrope_500Medium', fontSize: 12.5, color: C.sub, marginTop: 2 },
  changeText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 12.5, color: C.clay },
  payRow: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 10 },
  payText: { flex: 1, fontFamily: 'Manrope_600SemiBold', fontSize: 14, color: C.ink },
  radio: {
    width: 20, height: 20, borderRadius: 10, borderWidth: 1.8, borderColor: C.faint,
    alignItems: 'center', justifyContent: 'center',
  },
  radioActive: { borderColor: C.green },
  radioDot: { width: 10, height: 10, borderRadius: 5, backgroundColor: C.green },

  billRow: { flexDirection: 'row', justifyContent: 'space-between', paddingVertical: 5 },
  billLabel: { fontFamily: 'Manrope_500Medium', fontSize: 13.5, color: C.sub },
  billValue: { fontFamily: 'Manrope_700Bold', fontSize: 13.5, color: C.ink },
  billTotalLabel: { fontFamily: 'Manrope_800ExtraBold', fontSize: 15, color: C.ink },
  billTotal: { fontFamily: 'Manrope_800ExtraBold', fontSize: 16, color: C.ink },
  checkoutBtn: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 12,
    backgroundColor: C.green, borderRadius: 16, paddingVertical: 17, ...shadow,
  },
  checkoutText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 15.5, color: '#fff' },
  checkoutTotal: { fontFamily: 'Manrope_800ExtraBold', fontSize: 15.5, color: '#E9C46A' },
  primaryBtn: {
    backgroundColor: C.green, borderRadius: 14, paddingHorizontal: 20,
    paddingVertical: 13, marginTop: 18,
  },
  primaryBtnText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 14, color: '#fff' },

  emptyBox: { alignItems: 'center', paddingHorizontal: 36, paddingVertical: 44 },
  emptyTitle: { fontFamily: 'Manrope_800ExtraBold', fontSize: 17, color: C.ink, marginTop: 14, textAlign: 'center' },
  emptyText: { fontFamily: 'Manrope_500Medium', fontSize: 13.5, color: C.sub, marginTop: 6, textAlign: 'center', lineHeight: 19 },

  orderFrom: { fontFamily: 'Manrope_800ExtraBold', fontSize: 16, color: C.ink },
  liveBadge: {
    flexDirection: 'row', alignItems: 'center', gap: 5, backgroundColor: C.claySoft,
    borderRadius: 999, paddingHorizontal: 9, paddingVertical: 5,
  },
  liveDot: { width: 7, height: 7, borderRadius: 4, backgroundColor: C.clay },
  liveText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 10.5, letterSpacing: 1, color: C.clay },
  deliveredBadge: { backgroundColor: C.greenSoft, borderRadius: 999, paddingHorizontal: 9, paddingVertical: 5 },
  deliveredText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 11, color: C.green },
  trackWrap: { marginTop: 18 },
  trackStep: { flexDirection: 'row', alignItems: 'flex-start', gap: 12, minHeight: 44 },
  trackIconCol: { alignItems: 'center' },
  trackIcon: {
    width: 32, height: 32, borderRadius: 16, backgroundColor: C.cream,
    alignItems: 'center', justifyContent: 'center',
  },
  trackIconDone: { backgroundColor: C.green },
  trackLine: { width: 2, height: 16, backgroundColor: C.line, marginTop: 2 },
  trackLabel: { flex: 1, fontFamily: 'Manrope_600SemiBold', fontSize: 14, color: C.faint, paddingTop: 6 },
  trackEta: { fontFamily: 'Manrope_700Bold', fontSize: 12, color: C.clay, paddingTop: 7 },
  riderRow: {
    flexDirection: 'row', alignItems: 'center', gap: 12, backgroundColor: C.bg,
    borderRadius: 16, padding: 12, marginTop: 8,
  },
  callBtn: {
    width: 40, height: 40, borderRadius: 20, backgroundColor: C.green,
    alignItems: 'center', justifyContent: 'center',
  },
  reorderBtn: {
    flexDirection: 'row', alignItems: 'center', gap: 6, borderWidth: 1.3,
    borderColor: C.green, borderRadius: 999, paddingHorizontal: 14, paddingVertical: 8,
  },
  reorderText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 12.5, color: C.green },

  profileName: { fontFamily: 'Manrope_800ExtraBold', fontSize: 18, color: C.ink },
  profileStats: { flexDirection: 'row', alignItems: 'center', marginTop: 18 },
  profileStat: { flex: 1, alignItems: 'center', gap: 2 },
  profileStatValue: { fontFamily: 'Manrope_800ExtraBold', fontSize: 17, color: C.ink },
  profileRow: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 13 },

  cartBar: {
    position: 'absolute', left: 16, right: 16, bottom: 92,
    flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between',
    backgroundColor: C.green, borderRadius: 16, paddingHorizontal: 16, paddingVertical: 15,
    shadowColor: '#17452F', shadowOffset: { width: 0, height: 10 },
    shadowOpacity: 0.35, shadowRadius: 20, elevation: 8,
  },
  cartBarLeft: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  cartCountBadge: {
    minWidth: 24, height: 24, borderRadius: 12, backgroundColor: '#fff',
    alignItems: 'center', justifyContent: 'center', paddingHorizontal: 6,
  },
  cartCountText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 12.5, color: C.green },
  cartBarText: { fontFamily: 'Manrope_800ExtraBold', fontSize: 15, color: '#fff' },
  cartBarTotal: { fontFamily: 'Manrope_800ExtraBold', fontSize: 15, color: '#E9C46A' },

  toast: {
    position: 'absolute', left: 20, right: 20, bottom: 92,
    flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 8,
    backgroundColor: C.ink, borderRadius: 14, paddingHorizontal: 16, paddingVertical: 13,
    shadowColor: '#000', shadowOffset: { width: 0, height: 8 },
    shadowOpacity: 0.25, shadowRadius: 16, elevation: 8,
  },
  toastText: { fontFamily: 'Manrope_700Bold', fontSize: 13, color: '#fff', flexShrink: 1, textAlign: 'center' },

  tabBar: {
    flexDirection: 'row', backgroundColor: '#fff', borderTopWidth: 1, borderTopColor: C.line,
    paddingTop: 10, paddingBottom: 22, paddingHorizontal: 8,
  },
  tabItem: { flex: 1, alignItems: 'center', gap: 3 },
  tabLabel: { fontFamily: 'Manrope_600SemiBold', fontSize: 10.5, color: C.faint },
  tabLabelActive: { fontFamily: 'Manrope_800ExtraBold', color: C.green },
  tabDot: { position: 'absolute', top: -2, right: '28%', width: 7, height: 7, borderRadius: 4, backgroundColor: C.clay },

  modalBackdrop: { flex: 1, backgroundColor: 'rgba(29,26,22,0.45)', justifyContent: 'flex-end' },
  sheet: {
    backgroundColor: C.bg, borderTopLeftRadius: 26, borderTopRightRadius: 26,
    paddingHorizontal: 22, paddingTop: 12, paddingBottom: 34,
  },
  sheetHandle: {
    alignSelf: 'center', width: 42, height: 5, borderRadius: 3,
    backgroundColor: C.line, marginBottom: 18,
  },
  sheetTitle: { fontFamily: 'Manrope_800ExtraBold', fontSize: 21, color: C.ink, letterSpacing: -0.4 },
  sheetLabel: { fontFamily: 'Manrope_800ExtraBold', fontSize: 13, color: C.ink, marginTop: 20, marginBottom: 10 },
  guestStepper: { flexDirection: 'row', alignItems: 'center', gap: 14 },
  guestBtn: {
    width: 36, height: 36, borderRadius: 18, backgroundColor: C.card,
    borderWidth: 1, borderColor: C.line, alignItems: 'center', justifyContent: 'center',
  },
  guestCount: { fontFamily: 'Manrope_800ExtraBold', fontSize: 17, color: C.ink, minWidth: 22, textAlign: 'center' },
});
