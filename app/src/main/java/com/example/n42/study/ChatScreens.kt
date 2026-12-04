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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Chats tab: the three fixed channels (Education, Group Forum, Study Notes) from Room. */
@Composable
fun ChatListScreen(
    channels: List<ChatChannelUi>,
    onChannelClick: (ChatChannelUi) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = studyColors()
    Column(modifier.fillMaxSize().background(colors.background)) {
        StudyHeader(title = "Chats", subtitle = "Talk with the study team and participants")

        if (channels.isEmpty()) {
            Text("Loading…", color = colors.subtitle, fontSize = 16.sp, modifier = Modifier.padding(25.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 25.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(channels, key = { it.id }) { channel ->
                val shape = RoundedCornerShape(15.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .background(colors.card, shape)
                        .border(1.dp, colors.cardBorder, shape)
                        .clickable { onChannelClick(channel) }
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(channel.name, color = colors.cardTitle, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Text(
                        channel.latestMessage,
                        color = colors.subtitle,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** One channel's messages plus a box to send a local message (saved in Room). */
@Composable
fun ChatChannelScreen(
    channelName: String,
    messages: List<ChatMessageUi>,
    onBackClick: () -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = studyColors()
    var draft by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier.fillMaxSize().background(colors.background).imePadding()) {
        TextButton(onClick = onBackClick, modifier = Modifier.padding(start = 12.dp)) {
            Text("← Chats", color = colors.screenTitle, fontSize = 16.sp)
        }
        Text(
            channelName,
            color = colors.screenTitle,
            fontSize = 30.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 25.dp)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { message -> MessageBubble(message) }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type message…") },
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.card,
                    unfocusedContainerColor = colors.card,
                    focusedBorderColor = colors.tile,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedTextColor = colors.cardTitle,
                    unfocusedTextColor = colors.cardTitle
                )
            )
            Spacer(Modifier.width(8.dp))
            StudyButton(
                text = "Send",
                enabled = draft.isNotBlank(),
                onClick = {
                    onSend(draft)
                    draft = ""
                }
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessageUi) {
    val colors = studyColors()
    val shape = RoundedCornerShape(14.dp)
    Box(Modifier.fillMaxWidth(), contentAlignment = if (message.isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(if (message.isMine) colors.tipCard else colors.card, shape)
                .border(1.dp, colors.cardBorder, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val textColor = if (message.isMine) colors.onTipCard else colors.cardTitle
            Text(
                "${message.senderLabel} · ${message.timeText}",
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(message.text, color = textColor, fontSize = 16.sp)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
fun ChatListPreview() {
    ChatListScreen(
        channels = listOf(
            ChatChannelUi("1", "Education", "Welcome to Education!"),
            ChatChannelUi("2", "Group Forum", "Hello everyone."),
            ChatChannelUi("3", "Study Notes", "Study notes will be posted here.")
        ),
        onChannelClick = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
fun ChatChannelPreview() {
    ChatChannelScreen(
        channelName = "Group Forum",
        messages = listOf(
            ChatMessageUi("1", "Study Team", "Welcome!", "9:00 AM", isMine = false),
            ChatMessageUi("2", "You", "Hello everyone.", "9:05 AM", isMine = true)
        ),
        onBackClick = {},
        onSend = {}
    )
}
