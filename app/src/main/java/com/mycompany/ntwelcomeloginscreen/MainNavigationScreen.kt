package com.mycompany.ntwelcomeloginscreen

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.n42.study.ChatChannelScreen
import com.example.n42.study.ChatListScreen
import com.example.n42.study.CheckInScreen
import com.example.n42.study.RemindersScreen
import com.example.n42.study.TipDetailScreen
import com.example.n42.study.TipsScreen
import com.example.n42.study.TriviaScreen
import com.mycompany.ntwelcomeloginscreen.ui.theme.NTWelcomeLoginScreenTheme
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.ChatViewModel
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.CheckInViewModel
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.ProfileViewModel
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.RemindersViewModel
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.TipsViewModel
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.TriviaViewModel
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.nt42ViewModel

private val navigationPink = Color(0xFFE1A6B0)
private val navigationSelected = Color(0xFF983D4A)
private val pageCream = Color(0xFFF7F0EA)

/** Final bottom navigation: Profile | Reminders | Chat | Tips | Trivia. */
enum class AppTab(val label: String, @DrawableRes val icon: Int) {
    Profile("Profile", R.drawable.ic_nav_profile),
    Reminders("Reminders", R.drawable.ic_nav_reminders),
    Chat("Chat", R.drawable.ic_nav_chat),
    Tips("Tips", R.drawable.ic_nav_tips),
    Trivia("Trivia", R.drawable.ic_nav_trivia)
}

/** The signed-in app. Opens on Reminders after login. */
@Composable
fun MainNavigationScreen(onLogout: () -> Unit) {
    var selectedName by rememberSaveable { mutableStateOf(AppTab.Reminders.name) }
    var checkInOpen by rememberSaveable { mutableStateOf(false) }
    var openTipId by rememberSaveable { mutableStateOf<String?>(null) }
    var openChannelId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = AppTab.valueOf(selectedName)

    val remindersViewModel: RemindersViewModel = nt42ViewModel()
    val checkInViewModel: CheckInViewModel = nt42ViewModel()
    val profileViewModel: ProfileViewModel = nt42ViewModel()
    val chatViewModel: ChatViewModel = nt42ViewModel()
    val tipsViewModel: TipsViewModel = nt42ViewModel()
    val triviaViewModel: TriviaViewModel = nt42ViewModel()

    val reminders by remindersViewModel.uiState.collectAsState()
    val checkIn by checkInViewModel.uiState.collectAsState()
    val profile by profileViewModel.profile.collectAsState()
    val channels by chatViewModel.channels.collectAsState()
    val messages by chatViewModel.messages.collectAsState()
    val tips by tipsViewModel.tips.collectAsState()
    val trivia by triviaViewModel.uiState.collectAsState()
    val latestTriviaScore by triviaViewModel.latestScoreText.collectAsState()

    LaunchedEffect(openChannelId) { chatViewModel.setOpenChannel(openChannelId) }

    BackHandler(enabled = checkInOpen || openTipId != null || openChannelId != null || selected != AppTab.Reminders) {
        when {
            checkInOpen -> checkInOpen = false
            openTipId != null -> openTipId = null
            openChannelId != null -> openChannelId = null
            else -> selectedName = AppTab.Reminders.name
        }
    }

    // Full-screen pages opened from a tab.
    if (checkInOpen) {
        CheckInScreen(
            state = checkIn,
            studyWeek = reminders.studyWeek,
            onSelectAnswer = checkInViewModel::selectAnswer,
            onNext = checkInViewModel::next,
            onBack = checkInViewModel::back,
            onSubmit = checkInViewModel::submit,
            onClose = { checkInOpen = false }
        )
        return
    }
    val openTip = tips.firstOrNull { it.id == openTipId }
    if (selected == AppTab.Tips && openTip != null) {
        TipDetailScreen(tip = openTip, onBackClick = { openTipId = null })
        return
    }
    val openChannel = channels.firstOrNull { it.id == openChannelId }
    if (selected == AppTab.Chat && openChannel != null) {
        ChatChannelScreen(
            channelName = openChannel.name,
            messages = messages,
            onBackClick = { openChannelId = null },
            onSend = chatViewModel::send
        )
        return
    }

    Scaffold(
        containerColor = pageCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AppNavigationBar(selectedTab = selected, onTabSelected = {
                openTipId = null
                openChannelId = null
                selectedName = it.name
            })
        }
    ) { padding ->
        val contentModifier = Modifier.padding(padding)
        key(selected) {
            when (selected) {
                AppTab.Profile -> ProfileScreen(
                    name = profile?.fullName ?: "",
                    email = profile?.email ?: "",
                    onLogout = onLogout,
                    modifier = contentModifier
                )
                AppTab.Reminders -> RemindersScreen(
                    state = reminders,
                    onCheckInClick = {
                        checkInViewModel.start()
                        checkInOpen = true
                    },
                    onMarkVitaminTaken = remindersViewModel::markVitaminTaken,
                    modifier = contentModifier
                )
                AppTab.Chat -> ChatListScreen(
                    channels = channels,
                    onChannelClick = { openChannelId = it.id },
                    modifier = contentModifier
                )
                AppTab.Tips -> TipsScreen(
                    tips = tips,
                    onTipClick = { openTipId = it.id },
                    modifier = contentModifier
                )
                AppTab.Trivia -> TriviaScreen(
                    state = trivia,
                    latestScoreText = latestTriviaScore,
                    onStart = triviaViewModel::start,
                    onSelectOption = triviaViewModel::selectOption,
                    onNext = triviaViewModel::next,
                    onBack = triviaViewModel::back,
                    onDone = triviaViewModel::backToIntro,
                    modifier = contentModifier
                )
            }
        }
    }
}

@Composable
fun AppNavigationBar(selectedTab: AppTab, onTabSelected: (AppTab) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AppTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight()
                    .background(if (selected) navigationSelected else navigationPink)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onTabSelected(tab) })
                    .heightIn(min = 104.dp).padding(horizontal = 2.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    painterResource(tab.icon), contentDescription = null,
                    tint = if (selected) Color.White else Color.Black,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    tab.label, color = Color.White, fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 440)
@Composable
private fun RemindersNavigationPreview() {
    NTWelcomeLoginScreenTheme {
        AppNavigationBar(AppTab.Reminders, onTabSelected = {})
    }
}
