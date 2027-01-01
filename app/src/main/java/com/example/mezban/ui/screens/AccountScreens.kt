package com.example.mezban.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mezban.data.ProfileSection
import com.example.mezban.data.SavedPayment
import com.example.mezban.ui.MezbanUiState
import com.example.mezban.ui.components.EmptyStateBox
import com.example.mezban.ui.components.MezbanWhiteCard
import com.example.mezban.ui.theme.MezbanColors

/* ------------------------------------------------------------------ */
/*  Shared bits                                                        */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountSheet(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MezbanColors.Bg,
        scrimColor = MezbanColors.SheetScrim,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 10.dp)
                    .size(width = 42.dp, height = 5.dp)
                    .background(MezbanColors.Line, RoundedCornerShape(3.dp)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp))
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun MezbanTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String = "",
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MezbanColors.Green,
            unfocusedBorderColor = MezbanColors.Line,
            focusedLabelColor = MezbanColors.Green,
            cursorColor = MezbanColors.Green,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
private fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MezbanColors.Green,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, color = Color.White),
            modifier = Modifier.padding(vertical = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun IconTile(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(38.dp)
            .background(MezbanColors.GreenSoft, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MezbanColors.Green, modifier = Modifier.size(18.dp))
    }
}

/* ------------------------------------------------------------------ */
/*  Address picker (Home location + Cart "Change")                     */
/* ------------------------------------------------------------------ */

@Composable
fun AddressPickerSheet(
    state: MezbanUiState,
    onDismiss: () -> Unit,
    onSelectAddress: (String) -> Unit,
    onAddAddress: (String, String, String) -> Unit,
) {
    var showForm by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("") }
    var line by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }

    AccountSheet(
        title = "Delivery address",
        subtitle = "Choose where your order should arrive.",
        onDismiss = onDismiss,
    ) {
        state.addresses.forEach { address ->
            val selected = address.id == state.selectedAddressId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) MezbanColors.GreenSoft else Color.White)
                    .border(1.dp, if (selected) MezbanColors.Green else MezbanColors.Line, RoundedCornerShape(14.dp))
                    .clickable { onSelectAddress(address.id) }
                    .padding(14.dp)
                    .testTag("address_option_${address.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconTile(if (address.label.equals("Home", true)) Icons.Outlined.Home else Icons.Outlined.LocationOn)
                Column(modifier = Modifier.weight(1f)) {
                    Text(address.label, style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp))
                    Text(
                        "${address.line}, ${address.area}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    )
                }
                if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MezbanColors.Green, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (showForm) {
            Spacer(modifier = Modifier.height(6.dp))
            MezbanTextField(label, { label = it }, "Label (Home, Office…)", testTag = "new_address_label")
            Spacer(modifier = Modifier.height(10.dp))
            MezbanTextField(line, { line = it }, "House, street, block", testTag = "new_address_line")
            Spacer(modifier = Modifier.height(10.dp))
            MezbanTextField(area, { area = it }, "Area, city (e.g. DHA, Lahore)", testTag = "new_address_area")
            Spacer(modifier = Modifier.height(14.dp))
            PrimaryActionButton("Save address", { onAddAddress(label, line, area) }, testTag = "save_address_button")
        } else {
            PrimaryActionButton("Add a new address", { showForm = true }, testTag = "add_address_button")
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Notifications (Home bell)                                          */
/* ------------------------------------------------------------------ */

@Composable
fun NotificationsSheet(
    state: MezbanUiState,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onMarkRead: (String) -> Unit,
) {
    AccountSheet(
        title = "Notifications",
        subtitle = if (state.unreadNotifications > 0) "${state.unreadNotifications} unread" else "You are all caught up.",
        onDismiss = onDismiss,
    ) {
        if (state.notifications.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Outlined.Notifications,
                title = "No notifications yet",
                subtitle = "Order updates and offers will show up here.",
            )
        } else {
            state.notifications.forEach { notification ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (notification.read) Color.White else MezbanColors.GreenSoft)
                        .border(1.dp, MezbanColors.Line, RoundedCornerShape(14.dp))
                        .clickable { onMarkRead(notification.id) }
                        .padding(14.dp)
                        .testTag("notification_${notification.id}"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(Icons.Outlined.Notifications)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                notification.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                notification.timeLabel,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, color = MezbanColors.Faint),
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            notification.body,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        )
                    }
                    if (!notification.read) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(8.dp)
                                .background(MezbanColors.Clay, CircleShape),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            if (state.unreadNotifications > 0) {
                PrimaryActionButton("Mark all as read", onMarkAllRead, testTag = "mark_all_read_button")
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Edit profile                                                       */
/* ------------------------------------------------------------------ */

@Composable
fun EditProfileSheet(
    state: MezbanUiState,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(state.userName) }
    var email by remember { mutableStateOf(state.userEmail) }
    var phone by remember { mutableStateOf(state.userPhone) }

    AccountSheet(
        title = "Edit profile",
        subtitle = "Your name shows on the home screen and orders.",
        onDismiss = onDismiss,
    ) {
        MezbanTextField(name, { name = it }, "Full name", testTag = "edit_name_field")
        Spacer(modifier = Modifier.height(12.dp))
        MezbanTextField(email, { email = it }, "Email", keyboardType = KeyboardType.Email, testTag = "edit_email_field")
        Spacer(modifier = Modifier.height(12.dp))
        MezbanTextField(phone, { phone = it }, "Phone", keyboardType = KeyboardType.Phone, testTag = "edit_phone_field")
        Spacer(modifier = Modifier.height(18.dp))
        PrimaryActionButton("Save changes", { onSave(name, email, phone) }, testTag = "save_profile_button")
    }
}

/* ------------------------------------------------------------------ */
/*  Profile section pages                                              */
/* ------------------------------------------------------------------ */

@Composable
fun ProfileSectionScreen(
    state: MezbanUiState,
    section: ProfileSection,
    onBack: () -> Unit,
    onSelectAddress: (String) -> Unit,
    onAddAddress: (String, String, String) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onSelectPayment: (SavedPayment) -> Unit,
    onAddPayment: (String, String) -> Unit,
    onDeletePayment: (String) -> Unit,
    onApplyOffer: (String) -> Unit,
    onCancelReservation: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(top = 14.dp, bottom = 140.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.White, CircleShape)
                        .border(1.dp, MezbanColors.Line, CircleShape)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("profile_section_back"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MezbanColors.Ink, modifier = Modifier.size(18.dp))
                }
                Text(section.title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp))
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        when (section) {
            ProfileSection.ADDRESSES -> item {
                AddressesSection(state, onSelectAddress, onAddAddress, onDeleteAddress)
            }
            ProfileSection.PAYMENTS -> item {
                PaymentsSection(state, onSelectPayment, onAddPayment, onDeletePayment)
            }
            ProfileSection.OFFERS -> item {
                OffersSection(state, onApplyOffer)
            }
            ProfileSection.RESERVATIONS -> item {
                ReservationsSection(state, onCancelReservation)
            }
            ProfileSection.HELP -> item {
                HelpSection()
            }
        }
    }
}

@Composable
private fun AddressesSection(
    state: MezbanUiState,
    onSelectAddress: (String) -> Unit,
    onAddAddress: (String, String, String) -> Unit,
    onDeleteAddress: (String) -> Unit,
) {
    var label by remember { mutableStateOf("") }
    var line by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        state.addresses.forEach { address ->
            val selected = address.id == state.selectedAddressId
            MezbanWhiteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(if (address.label.equals("Home", true)) Icons.Outlined.Home else Icons.Outlined.LocationOn)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(address.label, style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp))
                        Text(
                            "${address.line}, ${address.area}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        )
                        if (selected) {
                            Text(
                                "Delivering here",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, color = MezbanColors.Green),
                            )
                        }
                    }
                    if (!selected) {
                        Text(
                            "Use this",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp, color = MezbanColors.Clay),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectAddress(address.id) }
                                .padding(6.dp)
                                .testTag("use_address_${address.id}"),
                        )
                    }
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete ${address.label}",
                        tint = MezbanColors.Faint,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onDeleteAddress(address.id) }
                            .testTag("delete_address_${address.id}"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        MezbanWhiteCard {
            Text("Add a new address", style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp))
            Spacer(modifier = Modifier.height(12.dp))
            MezbanTextField(label, { label = it }, "Label (Home, Office…)", testTag = "section_address_label")
            Spacer(modifier = Modifier.height(10.dp))
            MezbanTextField(line, { line = it }, "House, street, block", testTag = "section_address_line")
            Spacer(modifier = Modifier.height(10.dp))
            MezbanTextField(area, { area = it }, "Area, city", testTag = "section_address_area")
            Spacer(modifier = Modifier.height(14.dp))
            PrimaryActionButton(
                "Save address",
                {
                    onAddAddress(label, line, area)
                    label = ""; line = ""; area = ""
                },
                testTag = "section_save_address",
            )
        }
    }
}

@Composable
private fun PaymentsSection(
    state: MezbanUiState,
    onSelectPayment: (SavedPayment) -> Unit,
    onAddPayment: (String, String) -> Unit,
    onDeletePayment: (String) -> Unit,
) {
    var label by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        state.savedPayments.forEach { payment ->
            val selected = state.paymentMethod == payment.label
            MezbanWhiteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(
                        if (payment.label.contains("JazzCash", true) || payment.label.contains("EasyPaisa", true)) {
                            Icons.Outlined.PhoneAndroid
                        } else {
                            Icons.Outlined.CreditCard
                        },
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectPayment(payment) }
                            .padding(vertical = 4.dp)
                            .testTag("saved_payment_${payment.id}"),
                    ) {
                        Text(payment.label, style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp))
                        Text(payment.detail, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp))
                        if (selected) {
                            Text(
                                "Selected for checkout",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, color = MezbanColors.Green),
                            )
                        }
                    }
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove ${payment.label}",
                        tint = MezbanColors.Faint,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onDeletePayment(payment.id) }
                            .testTag("delete_payment_${payment.id}"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        MezbanWhiteCard {
            Text("Add a payment method", style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "For cards, only write the last 4 digits — never the full number.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            MezbanTextField(label, { label = it }, "Name (e.g. Debit card, EasyPaisa)", testTag = "payment_label_field")
            Spacer(modifier = Modifier.height(10.dp))
            MezbanTextField(detail, { detail = it }, "Detail (e.g. •••• 4321 or mobile number)", testTag = "payment_detail_field")
            Spacer(modifier = Modifier.height(14.dp))
            PrimaryActionButton(
                "Save payment method",
                {
                    onAddPayment(label, detail)
                    label = ""; detail = ""
                },
                testTag = "save_payment_button",
            )
        }
    }
}

@Composable
private fun OffersSection(
    state: MezbanUiState,
    onApplyOffer: (String) -> Unit,
) {
    val offers = listOf(
        Triple("MEZBAN10", "10% off your first three orders", "Up to Rs. 400 · no minimum order"),
        Triple("MEZBAN10", "Free delivery weekend", "Applied as 10% off at checkout this weekend"),
    )
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        offers.forEachIndexed { index, (code, title, sub) ->
            MezbanWhiteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(Icons.Outlined.LocalOffer)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(code, style = MaterialTheme.typography.labelLarge.copy(color = MezbanColors.Clay, letterSpacing = 1.sp))
                        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp))
                        Text(sub, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp))
                    }
                    val applied = state.promoApplied && state.promoCode == code
                    Text(
                        if (applied) "Applied" else "Apply",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.5.sp,
                            color = if (applied) MezbanColors.Green else MezbanColors.Clay,
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { if (!applied) onApplyOffer(code) }
                            .padding(6.dp)
                            .testTag("apply_offer_$index"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        Text(
            "Offers apply in your cart. The discount shows in the bill before you place the order.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, color = MezbanColors.Faint),
        )
    }
}

@Composable
private fun ReservationsSection(
    state: MezbanUiState,
    onCancelReservation: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        if (state.reservations.isEmpty()) {
            MezbanWhiteCard {
                EmptyStateBox(
                    icon = Icons.Outlined.CalendarToday,
                    title = "No reservations yet",
                    subtitle = "Open any restaurant and tap “Book a table” — your booking will show up here.",
                )
            }
        } else {
            state.reservations.forEach { reservation ->
                MezbanWhiteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconTile(Icons.Outlined.CalendarToday)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reservation.restaurantName, style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp))
                            Text(
                                "${reservation.day} · ${reservation.time} · ${reservation.guests} guests",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            )
                            Text(
                                reservation.area,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            )
                        }
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp, color = MezbanColors.Clay),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onCancelReservation(reservation.id) }
                                .padding(6.dp)
                                .testTag("cancel_reservation_${reservation.id}"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HelpSection() {
    val context = LocalContext.current
    val faqs = listOf(
        "How do I track my order?" to "After placing an order, open the Orders tab. You will see the kitchen and rider status with the rider's details.",
        "How do I use a promo code?" to "Add items to your cart, write the code (for example MEZBAN10) in the promo box, and tap Apply. The discount shows in the bill.",
        "How do I book a table?" to "Open a restaurant, tap “Book a table”, choose the day, time and guests, then confirm. The booking appears under Profile → My reservations.",
        "Can I change my delivery address?" to "Yes. Tap the location at the top of the home screen, or Change in the cart, and pick or add an address.",
        "What payment methods can I use?" to "Cash on delivery, card and JazzCash at checkout. You can also save methods under Profile → Payment methods.",
    )
    var openIndex by remember { mutableStateOf<Int?>(0) }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        MezbanWhiteCard {
            faqs.forEachIndexed { index, (question, answer) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { openIndex = if (openIndex == index) null else index }
                        .padding(vertical = 10.dp)
                        .testTag("faq_$index"),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            question,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            if (openIndex == index) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MezbanColors.Sub,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (openIndex == index) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(answer, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp))
                    }
                }
                if (index < faqs.lastIndex) HorizontalDivider(color = MezbanColors.Line)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+923001234567")))
                    }
                    .testTag("help_call_button"),
                shape = RoundedCornerShape(16.dp),
                color = MezbanColors.Green,
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(7.dp))
                    Text("Call us", style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontSize = 14.sp))
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MezbanColors.Line, RoundedCornerShape(16.dp))
                    .clickable {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@mezban.example")).apply {
                            putExtra(Intent.EXTRA_SUBJECT, "Mezban support")
                        }
                        context.startActivity(intent)
                    }
                    .testTag("help_email_button"),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Email, contentDescription = null, tint = MezbanColors.Green, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(7.dp))
                    Text("Email us", style = MaterialTheme.typography.labelLarge.copy(color = MezbanColors.Green, fontSize = 14.sp))
                }
            }
        }
    }
}
