package com.example.mezban.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mezban.ui.MezbanUiState
import com.example.mezban.ui.components.AvatarBadge
import com.example.mezban.ui.components.MezbanWhiteCard
import com.example.mezban.ui.theme.MezbanColors

private data class ProfileMenuRow(
    val icon: ImageVector,
    val label: String,
    val sub: String,
)

@Composable
fun ProfileScreen(
    state: MezbanUiState,
    onEditProfile: () -> Unit,
    onRowClick: (String) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = listOf(
        ProfileMenuRow(
            Icons.Outlined.LocationOn,
            "Saved addresses",
            state.addresses.joinToString(" · ") { it.label },
        ),
        ProfileMenuRow(
            Icons.Outlined.CreditCard,
            "Payment methods",
            state.savedPayments.joinToString(" · ") { it.label },
        ),
        ProfileMenuRow(
            Icons.Outlined.LocalOffer,
            "Offers & vouchers",
            if (state.promoApplied) "${state.promoCode} applied" else "MEZBAN10 available",
        ),
        ProfileMenuRow(
            Icons.Outlined.CalendarToday,
            "My reservations",
            if (state.reservations.isEmpty()) {
                "No upcoming bookings"
            } else {
                "${state.reservations.size} upcoming booking${if (state.reservations.size == 1) "" else "s"}"
            },
        ),
        ProfileMenuRow(Icons.Outlined.HelpOutline, "Help & support", "FAQs, call and email"),
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MezbanColors.Bg),
        contentPadding = PaddingValues(top = 14.dp, bottom = 140.dp),
    ) {
        item {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        item {
            MezbanWhiteCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarBadge(initials = state.userInitials, size = 56.dp, fontSizeSp = 19f)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.userName,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        )
                        Text(
                            text = state.userEmail,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        )
                        Text(
                            text = state.userPhone,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onEditProfile)
                            .testTag("edit_profile_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit profile",
                            tint = MezbanColors.Sub,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileStat(value = (24 + if (state.activeOrder != null) 1 else 0).toString(), label = "Orders", modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(MezbanColors.Line),
                    )
                    ProfileStat(
                        value = state.favorites.size.toString(),
                        label = "Favourites",
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(MezbanColors.Line),
                    )
                    ProfileStat(value = "1,240", label = "Points", modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            MezbanWhiteCard(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalPadding = 6.dp,
            ) {
                rows.forEachIndexed { index, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onRowClick(row.label) }
                            .padding(vertical = 12.dp)
                            .testTag("profile_row_${row.label.lowercase().replace(" ", "_")}"),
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
                                imageVector = row.icon,
                                contentDescription = null,
                                tint = MezbanColors.Green,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                            )
                            Text(
                                text = row.sub,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MezbanColors.Faint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    HorizontalDivider(color = MezbanColors.Line)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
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
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = MezbanColors.Green,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notifications",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                        )
                        Text(
                            text = "Order updates and offers",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        )
                    }
                    Switch(
                        checked = state.notificationsEnabled,
                        onCheckedChange = onNotificationsChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MezbanColors.Green,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = MezbanColors.Line,
                            uncheckedBorderColor = Color.Transparent,
                        ),
                        modifier = Modifier.testTag("notifications_switch"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Mezban v1.0 · Made with Jetpack Compose",
                style = MaterialTheme.typography.bodySmall.copy(color = MezbanColors.Faint),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.SemiBold,
                color = MezbanColors.Faint,
            ),
        )
    }
}
