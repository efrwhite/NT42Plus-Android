package com.example.n42.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Weekly check-in, one question per step:
 * Question 1 of 2 -> Next -> Question 2 of 2 -> Submit Check-In -> Weekly Check-In Complete.
 */
@Composable
fun CheckInScreen(
    state: CheckInUiState,
    studyWeek: Int,
    onSelectAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = studyColors()
    val question = state.currentQuestion

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp)
    ) {
        if (state.isComplete) {
            Spacer(Modifier.height(64.dp))
            Text("✓", color = colors.tile, fontSize = 56.sp)
            Text(
                "Weekly Check-In Complete",
                color = colors.screenTitle,
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Thank you. Your Week $studyWeek answers were saved.",
                color = colors.bodyText,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(32.dp))
            StudyButton(text = "Back to Reminders", onClick = onClose, modifier = Modifier.fillMaxWidth())
        } else {
            TextButton(onClick = { if (state.stepIndex == 0) onClose() else onBack() }) {
                Text("← Back", color = colors.screenTitle, fontSize = 16.sp)
            }

            Text("Week $studyWeek check-in", color = colors.subtitle, fontSize = 14.sp)
            Text(
                "Question ${state.stepIndex + 1} of ${state.questions.size}",
                color = colors.screenTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (state.stepIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth(),
                color = colors.tile,
                trackColor = colors.card
            )
            Spacer(Modifier.height(28.dp))

            if (question != null) {
                Text(question.text, color = colors.bodyText, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(20.dp))

                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.options.forEach { option ->
                        AnswerRow(
                            text = option,
                            selected = state.currentAnswer == option,
                            onClick = { onSelectAnswer(option) }
                        )
                    }
                }
            }

            state.errorMessage?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = colors.tile, fontSize = 14.sp)
            }

            Spacer(Modifier.height(32.dp))

            if (state.isLastStep) {
                StudyButton(
                    text = if (state.isSubmitting) "Saving…" else "Submit Check-In",
                    onClick = onSubmit,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                StudyButton(text = "Next", onClick = onNext, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

/** A tappable answer with a radio button; also used by Trivia. */
@Composable
fun AnswerRow(text: String, selected: Boolean, onClick: () -> Unit, label: String? = null) {
    val colors = studyColors()
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(colors.card, shape)
            .border(if (selected) 2.dp else 1.dp, colors.cardBorder, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = colors.tile, unselectedColor = colors.cardBorder)
        )
        Text(
            text = if (label != null) "$label.  $text" else text,
            color = colors.cardTitle,
            fontSize = 17.sp,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 760)
@Composable
fun CheckInPreview() {
    CheckInScreen(
        state = CheckInUiState(
            questions = listOf(
                CheckInQuestionUi("q1", "How would you rate this week's check-in experience?", listOf("Easy", "Okay", "Difficult")),
                CheckInQuestionUi("q2", "Would you like the study team to follow up with you?", listOf("Yes", "No"))
            ),
            answers = mapOf("q1" to "Easy")
        ),
        studyWeek = 10,
        onSelectAnswer = {}, onNext = {}, onBack = {}, onSubmit = {}, onClose = {}
    )
}
