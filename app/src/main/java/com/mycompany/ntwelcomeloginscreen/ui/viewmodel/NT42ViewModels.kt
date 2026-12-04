// NT42 prototype - ViewModels. Screens never call Room directly:
// UI -> ViewModel (this file) -> NT42Repository -> DAO -> Room.
package com.mycompany.ntwelcomeloginscreen.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.n42.study.ChatChannelUi
import com.example.n42.study.ChatMessageUi
import com.example.n42.study.CheckInQuestionUi
import com.example.n42.study.CheckInUiState
import com.example.n42.study.RemindersUiState
import com.example.n42.study.TipUi
import com.example.n42.study.TriviaOptionUi
import com.example.n42.study.TriviaUiState
import com.mycompany.ntwelcomeloginscreen.data.demo.DemoContent
import com.mycompany.ntwelcomeloginscreen.data.demo.ReminderTypes
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TipEntity
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaOptionEntity
import com.mycompany.ntwelcomeloginscreen.data.repository.AuthResult
import com.mycompany.ntwelcomeloginscreen.data.repository.NT42Repository
import com.mycompany.ntwelcomeloginscreen.data.repository.ProfileInfo
import com.mycompany.ntwelcomeloginscreen.data.repository.RemindersSnapshot
import com.mycompany.ntwelcomeloginscreen.data.repository.TriviaAnswer
import com.mycompany.ntwelcomeloginscreen.data.repository.TriviaQuestionWithOptions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// ---------------- Factory ----------------

fun nt42ViewModelFactory(repository: NT42Repository): ViewModelProvider.Factory = viewModelFactory {
    initializer { AuthViewModel(repository) }
    initializer { RemindersViewModel(repository) }
    initializer { CheckInViewModel(repository) }
    initializer { ProfileViewModel(repository) }
    initializer { ChatViewModel(repository) }
    initializer { TipsViewModel(repository) }
    initializer { TriviaViewModel(repository) }
}

/** Gets (or creates) one of the ViewModels above, wired to the shared repository. */
@Composable
inline fun <reified VM : ViewModel> nt42ViewModel(): VM {
    val repository = NT42Repository.getInstance(LocalContext.current)
    return viewModel<VM>(factory = nt42ViewModelFactory(repository))
}

private const val STOP_TIMEOUT_MS = 5_000L

private fun localDateOf(epochMillis: Long): LocalDate =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()

private fun formatDate(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))

private fun formatTime(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("h:mm a"))

// ---------------- Auth (splash, register, login, logout) ----------------

class AuthViewModel(private val repository: NT42Repository) : ViewModel() {

    private val _isReady = MutableStateFlow(false)

    /** True once the shared demo content is in Room. The splash screen waits for this. */
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    /** Logged-in user's id, or null when nobody is logged in. */
    val currentUserId: StateFlow<String?> = repository.currentUserId

    init {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
            } catch (e: Exception) {
                Log.e("NT42", "Seeding demo content failed", e)
            } finally {
                _isReady.value = true
            }
        }
    }

    /** Returns null when the account was saved, otherwise the message to show. */
    suspend fun register(firstName: String, lastName: String, email: String, password: String): String? =
        when (val result = repository.registerUser(firstName, lastName, email, password)) {
            is AuthResult.Success -> null
            is AuthResult.Failure -> result.message
        }

    /** Returns null when login worked, otherwise the message to show. */
    suspend fun login(email: String, password: String): String? =
        when (val result = repository.loginUser(email, password)) {
            is AuthResult.Success -> null
            is AuthResult.Failure -> result.message
        }

    fun logout() = repository.logout()
}

// ---------------- Reminders (check-in card, vitamin, delivery) ----------------

class RemindersViewModel(private val repository: NT42Repository) : ViewModel() {

    val uiState: StateFlow<RemindersUiState> = repository.getReminders()
        .map { toUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), RemindersUiState())

    fun markVitaminTaken() {
        viewModelScope.launch { repository.markVitaminTaken() }
    }

    private fun toUiState(snapshot: RemindersSnapshot?): RemindersUiState {
        if (snapshot == null) return RemindersUiState(isLoading = false)
        val week = snapshot.studyWeek
        val checkInReminder = snapshot.reminders.firstOrNull { it.reminderType == ReminderTypes.CHECK_IN }
        val vitamin = snapshot.reminders.firstOrNull { it.reminderType == ReminderTypes.VITAMIN }
        val delivery = snapshot.reminders.firstOrNull { it.reminderType == ReminderTypes.DELIVERY }
        val checkInDone = snapshot.checkIn?.status == "completed"
        val vitaminTakenAt = vitamin?.completedAt

        return RemindersUiState(
            isLoading = false,
            studyWeek = week,
            checkInAvailable = snapshot.checkIn != null,
            checkInTitle = if (checkInDone) "Weekly check-in complete"
            else checkInReminder?.title ?: "Weekly check-in is open",
            checkInSubtitle = if (checkInDone) "Your Week $week check-in is saved"
            else checkInReminder?.details ?: "Your Week $week check-in is ready",
            checkInCompleted = checkInDone,
            vitaminTitle = vitamin?.title ?: "Vitamin Reminder",
            vitaminSubtitle = vitamin?.details ?: "",
            vitaminTakenToday = vitaminTakenAt != null && localDateOf(vitaminTakenAt) == LocalDate.now(),
            hasDelivery = delivery != null,
            deliveryTitle = delivery?.title ?: "",
            deliveryDate = delivery?.let { formatDate(it.scheduledDate) } ?: "",
            deliveryTime = delivery?.let { formatTime(it.scheduledDate) } ?: ""
        )
    }
}

// ---------------- Weekly check-in (one question at a time) ----------------

class CheckInViewModel(private val repository: NT42Repository) : ViewModel() {

    private val questions = DemoContent.CHECK_IN_QUESTIONS.map { CheckInQuestionUi(it.id, it.text, it.options) }

    private val _uiState = MutableStateFlow(CheckInUiState(questions = questions))
    val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()

    /** Call when the check-in is opened, so a new attempt starts at question 1. */
    fun start() {
        _uiState.value = CheckInUiState(questions = questions)
    }

    fun selectAnswer(answer: String) {
        _uiState.update { state ->
            val question = state.currentQuestion ?: return@update state
            state.copy(answers = state.answers + (question.id to answer), errorMessage = null)
        }
    }

    fun next() {
        _uiState.update { state ->
            when {
                state.currentAnswer == null -> state.copy(errorMessage = "Please choose an answer.")
                state.isLastStep -> state
                else -> state.copy(stepIndex = state.stepIndex + 1, errorMessage = null)
            }
        }
    }

    /** Goes to the previous question; the earlier answer is kept. */
    fun back() {
        _uiState.update { state ->
            state.copy(stepIndex = (state.stepIndex - 1).coerceAtLeast(0), errorMessage = null)
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting || state.isComplete) return
        if (state.questions.any { it.id !in state.answers }) {
            _uiState.update { it.copy(errorMessage = "Please answer every question.") }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val saved = try {
                repository.completeCheckIn(state.answers)
            } catch (e: Exception) {
                Log.e("NT42", "Saving check-in failed", e)
                false
            }
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    isComplete = saved,
                    errorMessage = if (saved) null else "Couldn't save your check-in. Please try again."
                )
            }
        }
    }
}

// ---------------- Profile ----------------

class ProfileViewModel(repository: NT42Repository) : ViewModel() {
    val profile: StateFlow<ProfileInfo?> = repository.getProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)
}

// ---------------- Chat ----------------

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(private val repository: NT42Repository) : ViewModel() {

    val channels: StateFlow<List<ChatChannelUi>> = repository.getChatChannels()
        .map { list ->
            list.map { ChatChannelUi(it.channelId, it.channelName, it.latestMessage ?: "No messages yet") }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val openChannelId = MutableStateFlow<String?>(null)

    val messages: StateFlow<List<ChatMessageUi>> =
        combine(openChannelId, repository.currentUserId) { channelId, userId -> channelId to userId }
            .flatMapLatest { (channelId, userId) ->
                if (channelId == null) {
                    flowOf<List<ChatMessageUi>>(emptyList())
                } else {
                    repository.getMessages(channelId).map { list ->
                        list.map { message ->
                            val mine = message.senderUserId == userId
                            ChatMessageUi(
                                id = message.messageId,
                                senderLabel = if (mine) "You" else message.senderName,
                                text = message.messageText,
                                timeText = formatTime(message.sentAt),
                                isMine = mine
                            )
                        }
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun setOpenChannel(channelId: String?) {
        openChannelId.value = channelId
    }

    fun send(text: String) {
        val channelId = openChannelId.value ?: return
        viewModelScope.launch { repository.sendMessage(channelId, text) }
    }
}

// ---------------- Tips ----------------

class TipsViewModel(repository: NT42Repository) : ViewModel() {

    val tips: StateFlow<List<TipUi>> = repository.getWeeklyTips()
        .map { list -> list.map { it.toUi() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** The first paragraph is the card summary; the rest is the detail text. */
    private fun TipEntity.toUi() = TipUi(
        id = tipId,
        title = title,
        summary = content.substringBefore("\n\n").trim(),
        body = content.substringAfter("\n\n", content).trim(),
        releaseWeek = releaseWeek
    )
}

// ---------------- Trivia (5 questions, score) ----------------

class TriviaViewModel(private val repository: NT42Repository) : ViewModel() {

    private var questions: List<TriviaQuestionWithOptions> = emptyList()
    private val selected = mutableMapOf<String, TriviaOptionEntity>() // questionId -> chosen option
    private var index = 0

    private val _uiState = MutableStateFlow<TriviaUiState>(TriviaUiState.Intro)
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    val latestScoreText: StateFlow<String?> = repository.getLatestTriviaScore()
        .map { score -> score?.let { "Your last score: ${it.score} / ${it.totalQuestions}" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    fun start() {
        _uiState.value = TriviaUiState.Loading
        viewModelScope.launch {
            val loaded = try {
                repository.getTriviaQuestions()
            } catch (e: Exception) {
                Log.e("NT42", "Loading trivia failed", e)
                emptyList()
            }
            if (loaded.isEmpty()) {
                _uiState.value = TriviaUiState.Error("Trivia questions aren't available yet.")
            } else {
                questions = loaded
                selected.clear()
                index = 0
                showQuestion()
            }
        }
    }

    fun selectOption(optionId: String) {
        val current = questions.getOrNull(index) ?: return
        val option = current.options.firstOrNull { it.optionId == optionId } ?: return
        selected[current.question.questionId] = option
        showQuestion()
    }

    fun next() {
        val current = questions.getOrNull(index) ?: return
        if (current.question.questionId !in selected) return
        if (index < questions.lastIndex) {
            index++
            showQuestion()
        } else {
            finish()
        }
    }

    fun back() {
        if (index > 0) {
            index--
            showQuestion()
        } else {
            _uiState.value = TriviaUiState.Intro
        }
    }

    fun backToIntro() {
        _uiState.value = TriviaUiState.Intro
    }

    private fun finish() {
        val answers = questions.mapNotNull { q ->
            selected[q.question.questionId]?.let { TriviaAnswer(q.question.questionId, it) }
        }
        _uiState.value = TriviaUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                TriviaUiState.Result(score = repository.finishTrivia(answers), total = answers.size)
            } catch (e: Exception) {
                Log.e("NT42", "Saving trivia failed", e)
                TriviaUiState.Error("Couldn't save your score. Please try again.")
            }
        }
    }

    private fun showQuestion() {
        val current = questions[index]
        _uiState.value = TriviaUiState.Question(
            number = index + 1,
            total = questions.size,
            text = current.question.questionText,
            options = current.options.mapIndexed { i, option ->
                TriviaOptionUi(option.optionId, ('A' + i).toString(), option.optionText)
            },
            selectedOptionId = selected[current.question.questionId]?.optionId
        )
    }
}
