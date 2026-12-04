package com.example.n42.study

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

//Title and subtitle at the top of a screen
@Composable
fun StudyHeader(title: String, subtitle: String) {
    val colors = studyColors()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 40.dp, top = 24.dp),
            color = colors.screenTitle,
            fontSize = 36.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = subtitle,
            modifier = Modifier.padding(start = 40.dp),
            color = colors.subtitle,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(20.dp))
        //divider line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(colors.divider)
        )
    }
}

//a full screen page with a back button, used by the detail pages
@Composable
fun DetailPage(onBackClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = studyColors()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back", color = colors.screenTitle, fontSize = 16.sp)
        }
        content()
        Spacer(modifier = Modifier.height(32.dp))
    }
}

/** Rose pill button used across the study screens. */
@Composable
fun StudyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = studyColors()
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = colors.tile, contentColor = colors.onTile)
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

// ---------------- Reminders ----------------

/**
 * Reminders tab: Weekly Check-In, Vitamin Reminder and Week X Delivery Info.
 * All text comes from Room through RemindersViewModel.
 */
@Composable
fun RemindersScreen(
    state: RemindersUiState,
    onCheckInClick: () -> Unit,
    onMarkVitaminTaken: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = studyColors()

    Column(modifier.fillMaxSize().background(colors.background)) {
        StudyHeader(title = "Reminders", subtitle = "Sent by the study team")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 25.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            when {
                state.isLoading -> Text("Loading…", color = colors.subtitle, fontSize = 16.sp)

                !state.checkInAvailable && !state.hasDelivery && state.vitaminSubtitle.isEmpty() ->
                    Text("No reminders right now.", color = colors.subtitle, fontSize = 16.sp)

                else -> {
                    if (state.checkInAvailable) {
                        ReminderCard(
                            icon = Icons.Outlined.AssignmentTurnedIn,
                            title = state.checkInTitle,
                            subtitle = state.checkInSubtitle,
                            onClick = if (state.checkInCompleted) null else onCheckInClick
                        ) {
                            if (state.checkInCompleted) {
                                Text("✓ Completed", color = colors.tile, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            } else {
                                Text("Tap to start  →", color = colors.tile, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    ReminderCard(
                        icon = Icons.Outlined.Medication,
                        title = state.vitaminTitle,
                        subtitle = state.vitaminSubtitle,
                        onClick = null
                    ) {
                        if (state.vitaminTakenToday) {
                            Text("✓ Taken Today", color = colors.tile, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        } else {
                            StudyButton(text = "Mark as Taken", onClick = onMarkVitaminTaken)
                        }
                    }

                    if (state.hasDelivery) {
                        ReminderCard(
                            icon = Icons.Outlined.LocalShipping,
                            title = state.deliveryTitle,
                            subtitle = state.deliveryDate,
                            onClick = null
                        ) {
                            Text(state.deliveryTime, color = colors.cardTitle, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/** White card with the rose tile icon on the left (same look as the original reminder rows). */
@Composable
fun ReminderCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
    footer: @Composable () -> Unit = {}
) {
    val colors = studyColors()
    val shape = RoundedCornerShape(15.dp)
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 90.dp)
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.cardBorder, shape)
            .then(clickModifier)
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(colors.tile, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = colors.onTile, modifier = Modifier.size(30.dp))
        }

        Spacer(modifier = Modifier.width(20.dp))

        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = title,
                color = colors.cardTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotEmpty()) {
                Text(text = subtitle, color = colors.subtitle, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            footer()
        }
    }
}

// ---------------- Tips ----------------

//Tips list screen. Tips come from Room through TipsViewModel.
@Composable
fun TipsScreen(
    tips: List<TipUi>,
    onTipClick: (TipUi) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = studyColors()

    Column(modifier.fillMaxSize().background(colors.background)) {
        StudyHeader(title = "Weekly Tips", subtitle = "From the Research Team")

        if (tips.isEmpty()) {
            Text(
                "No tips yet.",
                color = colors.subtitle,
                fontSize = 16.sp,
                modifier = Modifier.padding(25.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 25.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            items(tips, key = { it.id }) { tip ->
                TipCard(tip = tip, onClick = { onTipClick(tip) })
            }
        }
    }
}

@Composable
fun TipCard(tip: TipUi, onClick: () -> Unit) {
    val colors = studyColors()
    val shape = RoundedCornerShape(15.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(colors.tipCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = tip.title,
            color = colors.onTipCard,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = tip.summary,
            color = colors.onTipCard,
            fontSize = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

//the page you see after tapping a tip
@Composable
fun TipDetailScreen(tip: TipUi, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = studyColors()

    DetailPage(onBackClick = onBackClick, modifier = modifier) {
        Text("Week ${tip.releaseWeek}", color = colors.subtitle, fontSize = 14.sp)
        Text(
            text = tip.title,
            color = colors.screenTitle,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = tip.summary, color = colors.subtitle, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = tip.body, color = colors.bodyText, fontSize = 16.sp, lineHeight = 24.sp)
    }
}

//Previews use made-up state only; the app itself reads from Room.
private val previewReminders = RemindersUiState(
    isLoading = false, studyWeek = 10, checkInAvailable = true,
    checkInTitle = "Weekly check-in is open", checkInSubtitle = "Your Week 10 check-in is ready",
    vitaminTitle = "Vitamin Reminder", vitaminSubtitle = "Don't forget today's dose",
    hasDelivery = true, deliveryTitle = "Week 10 Delivery Info",
    deliveryDate = "Thursday, December 3", deliveryTime = "10:00 AM"
)

@Preview(showBackground = true, widthDp = 390, heightDp = 760)
@Composable
fun RemindersPreview() {
    RemindersScreen(state = previewReminders, onCheckInClick = {}, onMarkVitaminTaken = {})
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
fun TipsPreview() {
    TipsScreen(
        tips = listOf(TipUi("1", "Overnight oats", "A no-cook breakfast you make the night before.", "", 8)),
        onTipClick = {}
    )
}
