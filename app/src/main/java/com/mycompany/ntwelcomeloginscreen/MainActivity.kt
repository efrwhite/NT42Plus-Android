package com.mycompany.ntwelcomeloginscreen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.n42.auth.ForgotPasswordScreen
import com.example.n42.auth.RegistrationScreen
import androidx.compose.ui.text.style.TextAlign
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.AuthViewModel
import com.mycompany.ntwelcomeloginscreen.ui.viewmodel.nt42ViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.mycompany.ntwelcomeloginscreen.ui.theme.NTWelcomeLoginScreenTheme
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily


// Approximate colors from the Figma screenshot.
private val cream = Color(0xFFF7F0EA)
private val green = Color(0xFF278B66)
private val burgundy = Color(0xFFA43F55)
private val pink = Color(0xFFCD7181)
private val darkText = Color(0xFF202B3E)
private val titleRose = Color(0xFF97404C) // deep rose from the NT & NT+ palette, matches the logo
private val roseButton = Color(0xFFB9707A) // NT_1 design: tagline and Register/Login buttons
private val pillarRose = Color(0xFFBA8989) // NT_1 design: "Nutrition Support ○ Resources ..." line

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NTWelcomeLoginScreenTheme {
                WelcomeLoginApp()
            }
        }
    }
}

/** App flow: Splash -> Welcome -> Register / Login -> Reminders (bottom navigation). */
@Composable
fun WelcomeLoginApp() {
    var screen by rememberSaveable { mutableStateOf("splash") }
    var lastRegisteredEmail by rememberSaveable { mutableStateOf("") }

    val auth: AuthViewModel = nt42ViewModel()
    val isReady by auth.isReady.collectAsState()
    val currentUserId by auth.currentUserId.collectAsState()

    // Leave the splash once the demo content is in Room (shown for at least a moment).
    LaunchedEffect(isReady) {
        if (screen == "splash" && isReady) {
            delay(1200)
            screen = "welcome"
        }
    }

    // The login session lives in memory; if Android restarted the app, go back to Welcome.
    LaunchedEffect(screen, currentUserId) {
        if (screen == "home" && currentUserId == null) screen = "welcome"
    }

    BackHandler(enabled = screen == "login" || screen == "register" || screen == "forgotPassword") {
        screen = if (screen == "forgotPassword") "login" else "welcome"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = cream
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            when (screen) {
                "splash" -> SplashScreen()

                "welcome" -> WelcomeScreen(
                    onLoginClick = { screen = "login" },
                    onRegisterClick = { screen = "register" }
                )

                "login" -> LoginScreen(
                    initialEmail = lastRegisteredEmail,
                    onBackClick = { screen = "welcome" },
                    onForgotPasswordClick = { screen = "forgotPassword" },
                    onLogin = { email, password -> auth.login(email, password) },
                    onLoggedIn = { screen = "home" }
                )

                "forgotPassword" -> ForgotPasswordScreen(
                    onBackToLogin = { screen = "login" }
                )

                "register" -> RegistrationScreen(
                    onBackClick = { screen = "welcome" },
                    onCreateAccount = { firstName, lastName, email, password ->
                        auth.register(firstName, lastName, email, password)
                    },
                    onContinueToLogin = { email ->
                        lastRegisteredEmail = email
                        screen = "login"
                    }
                )

                "home" -> MainNavigationScreen(
                    onLogout = {
                        auth.logout()
                        screen = "welcome"
                    }
                )
            }
        }
    }
}

/** Logo and app name while the local database gets ready. */
@Composable
fun SplashScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.nt_logo),
            contentDescription = "Nourish for Two logo",
            modifier = Modifier.size(180.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        AppTitle()
        Spacer(modifier = Modifier.height(32.dp))
        CircularProgressIndicator(color = titleRose)
    }
}

val almarai = FontFamily(Font(R.font.almarai_bold, FontWeight.Bold))
val baloo = FontFamily(Font(R.font.baloo_tamma_bold, FontWeight.Bold))

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    // Layout follows Anush's NT_1 design: logo, title, tagline, pillars, Register | Login.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1.2f))

        Image(
            painter = painterResource(R.drawable.nt_logo),
            contentDescription = "Nourish for Two logo",
            modifier = Modifier.size(235.dp)
        )

        Spacer(modifier = Modifier.weight(0.6f))

        Text(
            text = "Nourish for Two",
            color = Color(0xFF97404C),
            fontFamily = baloo,
            fontSize = 44.sp,
            lineHeight = 36.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(0.dp))

        Text(
            text = "Healthy Moms, Healthy Families.",
            color = roseButton,
            fontFamily = almarai,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .offset(y=(-16).dp)

        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Nutrition Support  •  Resources  •  Community  •  Education",
            color = pillarRose,
            fontFamily = almarai,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .offset(y=(-19).dp)
        )

        Spacer(modifier = Modifier.weight(2f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, roseButton),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = roseButton)
            ) {
                Text("Register", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = onLoginClick,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = roseButton,
                    contentColor = Color.White
                )
            ) {
                Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

/** App name: Anush's stylized "Nourish For Two" title asset (res/drawable/nt_title.png). */
@Composable
fun AppTitle() {
    Image(
        painter = painterResource(R.drawable.nt_title),
        contentDescription = "Nourish for Two",
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxWidth(0.95f)
    )
}

/**
 * Local login against the account saved in Room.
 * [onLogin] returns null on success or the error message to show.
 */
@Composable
fun LoginScreen(
    onBackClick: () -> Unit,
    onForgotPasswordClick: () -> Unit = {},
    initialEmail: String = "",
    onLogin: suspend (email: String, password: String) -> String? = { _, _ -> "Login is not available." },
    onLoggedIn: () -> Unit = {}
) {
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoggingIn by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back", color = darkText)
        }

        Spacer(modifier = Modifier.height(96.dp))

        Text(
            text = "Login",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = darkText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        FieldLabel("Email address")

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter your email") },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            colors = loginFieldColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        FieldLabel("Password")

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter your password") },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        color = green
                    )
                }
            },
            colors = loginFieldColors()
        )

        TextButton(
            onClick = onForgotPasswordClick,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Forgot Password?", color = pink)
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = burgundy,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        GreenButton(
            text = if (isLoggingIn) "Logging in…" else "Login",
            onClick = {
                when {
                    isLoggingIn -> Unit

                    email.isBlank() || password.isBlank() -> {
                        errorMessage =
                            "Please enter your email and password."
                    }

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim()).matches() -> {
                        errorMessage = "Please enter a valid email address."
                    }

                    else -> {
                        isLoggingIn = true
                        scope.launch {
                            val error = onLogin(email.trim(), password)
                            isLoggingIn = false
                            if (error == null) onLoggedIn() else errorMessage = error
                        }
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(green)
            )

            Text("Or", color = darkText, fontSize = 14.sp)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(green)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        listOf("Apple", "Google", "Facebook").forEach { provider ->
            OutlinedButton(
                onClick = {
                    Toast.makeText(
                        context,
                        "$provider login is not connected yet.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, pink),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = darkText
                )
            ) {
                Text("Continue with $provider")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun FieldLabel(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            color = darkText,
            fontSize = 14.sp
        )

        Text(
            text = "*",
            color = burgundy,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = green,
    unfocusedBorderColor = Color(0xFFD8E0EB),
    focusedTextColor = darkText,
    unfocusedTextColor = darkText,
    cursorColor = green
)

@Composable
fun GreenButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = green,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(
            horizontal = 24.dp,
            vertical = 12.dp
        )
    ) {
        Text(text)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun WelcomePreview() {
    NTWelcomeLoginScreenTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = cream
        ) {
            WelcomeScreen(
                onLoginClick = {},
                onRegisterClick = {}
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun LoginPreview() {
    NTWelcomeLoginScreenTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = cream
        ) {
            LoginScreen(onBackClick = {})
        }
    }
}
