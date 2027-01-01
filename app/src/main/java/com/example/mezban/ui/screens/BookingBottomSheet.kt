package com.example.mezban.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mezban.data.Restaurant
import com.example.mezban.data.RestaurantRepository
import com.example.mezban.ui.theme.MezbanColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookingBottomSheet(
    restaurant: Restaurant,
    selectedDay: String,
    selectedTime: String,
    guests: Int,
    onSelectDay: (String) -> Unit,
    onSelectTime: (String) -> Unit,
    onChangeGuests: (Int) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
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
                .padding(bottom = 26.dp),
        ) {
            Text(
                text = "Book a table",
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${restaurant.name} · ${restaurant.area}, Lahore",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
            )

            Text(
                text = "Day",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RestaurantRepository.bookingDays.forEach { day ->
                    BookingChoiceChip(
                        label = day,
                        active = selectedDay == day,
                        onClick = { onSelectDay(day) },
                        testTag = "booking_day_${day.lowercase()}",
                    )
                }
            }

            Text(
                text = "Time",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RestaurantRepository.bookingTimes.forEach { time ->
                    BookingChoiceChip(
                        label = time,
                        active = selectedTime == time,
                        onClick = { onSelectTime(time) },
                        testTag = "booking_time_${time.lowercase().replace(" ", "_").replace(":", "")}",
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Guests",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                    )
                    Text(
                        text = "How many people?",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GuestCircleButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = "Decrease guests",
                        onClick = { onChangeGuests(-1) },
                        testTag = "guests_minus_button",
                    )
                    Text(
                        text = guests.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(min = 24.dp),
                    )
                    GuestCircleButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Increase guests",
                        onClick = { onChangeGuests(1) },
                        testTag = "guests_plus_button",
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onConfirm)
                    .testTag("confirm_reservation_button"),
                shape = RoundedCornerShape(16.dp),
                color = MezbanColors.Green,
            ) {
                Text(
                    text = "Confirm reservation",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 17.dp),
                )
            }
        }
    }
}

@Composable
private fun BookingChoiceChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(999.dp),
        color = if (active) MezbanColors.Green else MezbanColors.Card,
        border = BorderStroke(1.dp, if (active) MezbanColors.Green else MezbanColors.Line),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) Color.White else MezbanColors.Ink,
            ),
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun GuestCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = MezbanColors.Card,
            border = BorderStroke(1.dp, MezbanColors.Line),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = MezbanColors.Ink,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
