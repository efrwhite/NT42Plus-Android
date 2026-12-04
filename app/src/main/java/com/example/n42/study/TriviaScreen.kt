package com.example.n42.study

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Trivia tab: intro -> Question 1 of 5 ... Question 5 of 5 -> Score: X / 5. Questions come from Room. */
@Composable
fun TriviaScreen(
    state: TriviaUiState,
    latestScoreText: String?,
    onStart: () -> Unit,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = studyColors()

    Column(modifier.fillMaxSize().background(colors.background)) {
        StudyHeader(title = "Trivia", subtitle = "Test what you know")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 25.dp, vertical = 24.dp)
        ) {
            when (state) {
                is TriviaUiState.Intro -> {
                    Text(
                        "Answer 5 questions. Each correct answer is worth 1 point.",
                        color = colors.bodyText,
                        fontSize = 17.sp
                    )
                    if (latestScoreText != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(latestScoreText, color = colors.screenTitle, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(28.dp))
                    StudyButton(text = "Start Trivia", onClick = onStart, modifier = Modifier.fillMaxWidth())
                }

                is TriviaUiState.Loading -> Text("Loading…", color = colors.subtitle, fontSize = 16.sp)

                is TriviaUiState.Question -> {
                    TextButton(onClick = onBack) {
                        Text("← Back", color = colors.screenTitle, fontSize = 16.sp)
                    }
                    Text(
                        "Question ${state.number} of ${state.total}",
                        color = colors.screenTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.number.toFloat() / state.total.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.tile,
                        trackColor = colors.card
                    )
                    Spacer(Modifier.height(24.dp))
                    Text(state.text, color = colors.bodyText, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(20.dp))
                    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.options.forEach { option ->
                            AnswerRow(
                                text = option.text,
                                label = option.letter,
                                selected = option.id == state.selectedOptionId,
                                onClick = { onSelectOption(option.id) }
                            )
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    StudyButton(
                        text = if (state.number == state.total) "Finish" else "Next",
                        onClick = onNext,
                        enabled = state.selectedOptionId != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is TriviaUiState.Result -> {
                    Text("Trivia complete", color = colors.subtitle, fontSize = 16.sp)
                    Text(
                        "Score: ${state.score} / ${state.total}",
                        color = colors.screenTitle,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Your score has been saved.", color = colors.bodyText, fontSize = 16.sp)
                    Spacer(Modifier.height(28.dp))
                    StudyButton(text = "Done", onClick = onDone, modifier = Modifier.fillMaxWidth())
                }

                is TriviaUiState.Error -> {
                    Text(state.message, color = colors.bodyText, fontSize = 16.sp)
                    Spacer(Modifier.height(20.dp))
                    StudyButton(text = "Back", onClick = onDone, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 760)
@Composable
fun TriviaQuestionPreview() {
    TriviaScreen(
        state = TriviaUiState.Question(
            number = 1, total = 5,
            text = "Which nutrient helps prevent neural tube defects?",
            options = listOf(
                TriviaOptionUi("a", "A", "Folate"), TriviaOptionUi("b", "B", "Vitamin C"),
                TriviaOptionUi("c", "C", "Sodium"), TriviaOptionUi("d", "D", "Fiber")
            ),
            selectedOptionId = "a"
        ),
        latestScoreText = null,
        onStart = {}, onSelectOption = {}, onNext = {}, onBack = {}, onDone = {}
    )
}
