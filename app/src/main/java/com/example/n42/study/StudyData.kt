package com.example.n42.study

// UI state for the study screens. The values come from Room through the ViewModels in
// com.mycompany.ntwelcomeloginscreen.ui.viewmodel. Nothing in this file is sample data.

// ---------- Reminders ----------

data class RemindersUiState(
    val isLoading: Boolean = true,
    val studyWeek: Int = 0,
    val checkInAvailable: Boolean = false,
    val checkInTitle: String = "",
    val checkInSubtitle: String = "",
    val checkInCompleted: Boolean = false,
    val vitaminTitle: String = "",
    val vitaminSubtitle: String = "",
    val vitaminTakenToday: Boolean = false,
    val hasDelivery: Boolean = false,
    val deliveryTitle: String = "",
    val deliveryDate: String = "",
    val deliveryTime: String = ""
)

// ---------- Weekly check-in ----------

data class CheckInQuestionUi(val id: String, val text: String, val options: List<String>)

data class CheckInUiState(
    val questions: List<CheckInQuestionUi> = emptyList(),
    val stepIndex: Int = 0,
    val answers: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val isComplete: Boolean = false,
    val errorMessage: String? = null
) {
    val currentQuestion: CheckInQuestionUi? get() = questions.getOrNull(stepIndex)
    val currentAnswer: String? get() = currentQuestion?.let { answers[it.id] }
    val isLastStep: Boolean get() = stepIndex == questions.lastIndex
}

// ---------- Tips ----------

data class TipUi(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val releaseWeek: Int
)

// ---------- Chat ----------

data class ChatChannelUi(val id: String, val name: String, val latestMessage: String)

data class ChatMessageUi(
    val id: String,
    val senderLabel: String,
    val text: String,
    val timeText: String,
    val isMine: Boolean
)

// ---------- Trivia ----------

data class TriviaOptionUi(val id: String, val letter: String, val text: String)

sealed interface TriviaUiState {
    data object Intro : TriviaUiState
    data object Loading : TriviaUiState
    data class Question(
        val number: Int,
        val total: Int,
        val text: String,
        val options: List<TriviaOptionUi>,
        val selectedOptionId: String?
    ) : TriviaUiState
    data class Result(val score: Int, val total: Int) : TriviaUiState
    data class Error(val message: String) : TriviaUiState
}
