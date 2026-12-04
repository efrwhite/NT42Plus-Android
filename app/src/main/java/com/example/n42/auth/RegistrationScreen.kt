package com.example.n42.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch

/**
 * NT & NT+ "Register" screen (Figma frame "NT 3").
 *
 * [onCreateAccount] saves the account in Room (via AuthViewModel -> NT42Repository).
 * It returns null when the account was created, or an error message to show.
 * After success the screen confirms it and offers "Continue to Login".
 */
@Composable
fun RegistrationScreen(
    onBackClick: () -> Unit = {},
    onCreateAccount: suspend (firstName: String, lastName: String, email: String, password: String) -> String? =
        { _, _, _, _ -> null },
    onContinueToLogin: (email: String) -> Unit = {},
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    var registeredEmail by rememberSaveable { mutableStateOf<String?>(null) }

    val firstError = submitted && firstName.isBlank()
    val lastError = submitted && lastName.isBlank()
    val emailMessage = if (submitted) emailProblem(email) else null
    val passError = submitted && password.length < 8
    val confirmError = submitted && confirm != password
    val formReady = firstName.isNotBlank() && lastName.isNotBlank() && isValidEmail(email) &&
            password.length >= 8 && confirm == password

    val doneEmail = registeredEmail
    if (doneEmail != null) {
        RegistrationSuccess(email = doneEmail, onContinue = { onContinueToLogin(doneEmail) })
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthTheme.Background)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AuthTheme.ScreenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = AuthTheme.ContentMaxWidth).fillMaxWidth()) {
            Text(
                "← Back",
                style = AuthType.Link,
                modifier = Modifier.clickable(onClick = onBackClick).padding(vertical = 12.dp),
            )
            Spacer(Modifier.height(48.dp))
            Text("Register", style = AuthType.Title, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(49.dp))

            Column(verticalArrangement = Arrangement.spacedBy(AuthTheme.FieldGap)) {
                Row(horizontalArrangement = Arrangement.spacedBy(AuthTheme.FieldGap)) {
                    AuthTextField(
                        label = "First Name", value = firstName, onValueChange = { firstName = it },
                        placeholder = "John", modifier = Modifier.weight(1f),
                        isError = firstError, supportingText = if (firstError) "Required" else null,
                    )
                    AuthTextField(
                        label = "Last Name", value = lastName, onValueChange = { lastName = it },
                        placeholder = "Doe", modifier = Modifier.weight(1f),
                        isError = lastError, supportingText = if (lastError) "Required" else null,
                    )
                }
                AuthTextField(
                    label = "E-mail", value = email, onValueChange = { email = it },
                    placeholder = "Enter your email", keyboardType = KeyboardType.Email,
                    isError = emailMessage != null, supportingText = emailMessage,
                )
                AuthTextField(
                    label = "Password", value = password, onValueChange = { password = it },
                    placeholder = "*********", keyboardType = KeyboardType.Password, isPassword = true,
                    isError = passError, supportingText = "must contain 8 characters.",
                )
                AuthTextField(
                    label = "Confirm Password", value = confirm, onValueChange = { confirm = it },
                    placeholder = "*********", keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done, isPassword = true,
                    isError = confirmError, supportingText = if (confirmError) "Passwords do not match." else null,
                )
            }

            Spacer(Modifier.height(81.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AuthPrimaryButton(
                    text = if (saving) "Creating account…" else "Create Account",
                    ready = formReady,
                    onClick = {
                        submitted = true
                        saveError = null
                        if (formReady && !saving) {
                            saving = true
                            scope.launch {
                                val error = onCreateAccount(firstName.trim(), lastName.trim(), email.trim(), password)
                                saving = false
                                if (error == null) {
                                    registeredEmail = email.trim().lowercase()
                                } else {
                                    saveError = error
                                }
                            }
                        }
                    },
                )
                saveError?.let { message ->
                    Text(message, style = AuthType.Body.copy(color = AuthTheme.Error), modifier = Modifier.fillMaxWidth())
                }
                Text(
                    text = buildAnnotatedString {
                        append("By continuing, you agree to our ")
                        withStyle(SpanStyle(color = AuthTheme.Primary, textDecoration = TextDecoration.Underline)) {
                            append("Terms of Service")
                        }
                        append(" and ")
                        withStyle(SpanStyle(color = AuthTheme.Primary, textDecoration = TextDecoration.Underline)) {
                            append("Privacy Policy")
                        }
                        append(".")
                    },
                    style = AuthType.Body,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

/** Shown after the account is saved in Room. */
@Composable
private fun RegistrationSuccess(email: String, onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthTheme.Background)
            .systemBarsPadding()
            .padding(horizontal = AuthTheme.ScreenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            Modifier.widthIn(max = AuthTheme.ContentMaxWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Account created", style = AuthType.Title, modifier = Modifier.fillMaxWidth())
            Text(
                "Your account for $email has been saved. You can now log in.",
                style = AuthType.Body,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            AuthPrimaryButton("Continue to Login", ready = true, onClick = onContinue)
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun RegistrationPreview() = RegistrationScreen()
