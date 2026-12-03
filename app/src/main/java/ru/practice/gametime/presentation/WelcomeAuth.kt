package ru.practice.gametime.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.practice.gametime.R
import ru.practice.gametime.domain.isValidEmail
import kotlinx.coroutines.launch

/**
 * Иллюстрация и текст одной страницы приветствия.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
private data class WelcomePage(val artwork: Int, val title: String, val description: String)

private val WelcomePages = listOf(
    WelcomePage(R.drawable.onboarding_one, "Get Paid! Playing Video Game", "Earn points and real cash when you win a battle with no delay in cashing out"),
    WelcomePage(R.drawable.onboarding_two, "Schedule Games With Friends", "Easily create an upcoming event and get ready for battle. Yeah! real combat fella."),
    WelcomePage(R.drawable.onboarding_three, "Text, Audio and Video Chat", "Intuitive real life experience on mobile. Chat with fellow gamers before and after combat for free!"),
)

@Composable
internal fun Splash() {
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFFFF5279), Rose)))) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ic_gametime), null, Modifier.size(58.dp))
            Text("GAAMETIME", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Text("CONNECT WITH YOUR REALITY", style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
        Image(
            painterResource(R.drawable.splash_pattern), null,
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().aspectRatio(750f / 355f),
            contentScale = ContentScale.FillBounds,
        )
    }
}

@Composable
internal fun Onboarding(initialPage: Int, onPageChange: (Int) -> Unit, finish: () -> Unit) {
    val pager = rememberPagerState(initialPage.coerceIn(0, WelcomePages.lastIndex)) { WelcomePages.size }
    LaunchedEffect(pager.settledPage) { onPageChange(pager.settledPage) }
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(pager, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            val page = WelcomePages[index]
            PageWidth {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(38.dp))
                    Image(
                        painterResource(page.artwork), null,
                        Modifier.fillMaxWidth().height(if (index == 2) 284.dp else 254.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Text(
                        page.title, Modifier.padding(horizontal = 44.dp, vertical = 13.dp),
                        style = MaterialTheme.typography.headlineSmall, color = Pink, textAlign = TextAlign.Center,
                    )
                    Text(
                        page.description, Modifier.padding(horizontal = 45.dp, vertical = 10.dp),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    if (index == WelcomePages.lastIndex) ActionButton("Let’s Combat!", onClick = finish)
                    else TextButton(finish) { Text("Skip") }
                }
            }
        }
        Row(
            Modifier.padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            WelcomePages.indices.forEach { index ->
                Box(
                    Modifier.padding(4.dp).size(8.dp)
                        .background(if (index == pager.currentPage) Pink else SoftPink, CircleShape),
                )
            }
        }
        if (pager.currentPage < WelcomePages.lastIndex) {
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            TextButton(onClick = {
                scope.launch { pager.animateScrollToPage((pager.currentPage + 1).coerceAtMost(WelcomePages.lastIndex)) }
            }) { Text("Next") }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun AuthScreen(
    registration: Boolean,
    busy: Boolean,
    onSwitch: () -> Unit,
    onPrivacy: () -> Unit,
    onTerms: () -> Unit,
    onSubmit: (Boolean, String, String, String, String, String) -> Unit,
) {
    androidx.compose.runtime.key(registration) {
        var name by rememberSaveable { mutableStateOf("") }
        var username by rememberSaveable { mutableStateOf("") }
        var phone by rememberSaveable { mutableStateOf("") }
        var email by rememberSaveable { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var confirmation by remember { mutableStateOf("") }
        var attempted by rememberSaveable { mutableStateOf(false) }
        val emailError = attempted && !isValidEmail(email.trim())
        val passwordError = attempted && password.length < if (registration) 6 else 1
        val confirmationError = registration && attempted && password != confirmation
        val nameError = registration && attempted && name.isBlank()
        val usernameError = registration && attempted && username.isBlank()

        PageWidth {
            LazyColumn(
                Modifier.fillMaxSize().imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Image(
                        painterResource(if (registration) R.drawable.register_illustration else R.drawable.login_illustration),
                        null, Modifier.fillMaxWidth().height(if (registration) 230.dp else 258.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
                stickyHeader {
                    Text(
                        if (registration) "Create Account" else "Welcome Back!",
                        Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 30.dp, vertical = 10.dp),
                        color = Pink, style = MaterialTheme.typography.headlineSmall,
                    )
                }
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 30.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            if (registration) "Hi, kindly fill in the form to proceed combat"
                            else "Hi, kindly login to continue battle",
                            Modifier.padding(bottom = 12.dp),
                        )
                        if (registration) {
                            LineField("Full Name", name, { name = it }, error = if (nameError) "Enter your name." else null)
                            LineField("User Name", username, { username = it }, error = if (usernameError) "Enter a username." else null)
                            LineField("Your Phone", phone, { phone = it }, keyboard = KeyboardType.Phone)
                        }
                        LineField("Email", email, { email = it }, KeyboardType.Email,
                            error = if (emailError) "Use lowercase letters and digits, e.g. name@example.ru." else null)
                        PasswordField("Password", password, { password = it },
                            if (passwordError) {
                                if (registration) "Use at least 6 characters." else "Enter your password."
                            } else null)
                        if (registration) PasswordField("Confirm Password", confirmation, { confirmation = it },
                            if (confirmationError) "The passwords do not match." else null)
                        Spacer(Modifier.height(14.dp))
                        ActionButton(
                            if (busy) "Please wait…" else if (registration) "Create Account" else "Let’s Combat!",
                            Modifier.align(Alignment.CenterHorizontally),
                            enabled = !busy,
                        ) {
                            attempted = true
                            val validRegistration = !registration || (
                                name.isNotBlank() && username.isNotBlank() && password == confirmation && password.length >= 6
                            )
                            if (isValidEmail(email.trim()) && password.isNotEmpty() && validRegistration) {
                                onSubmit(registration, name.trim(), username.trim(), phone.trim(), email.trim(), password)
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(22.dp))
                    Text(if (registration) "Already have an account?" else "Don’t have an account?")
                    TextButton(onSwitch, enabled = !busy) { Text(if (registration) "Login" else "Create Account") }
                    Row(horizontalArrangement = Arrangement.Center) {
                        TextButton(onPrivacy, enabled = !busy) { Text("Privacy Policy", style = MaterialTheme.typography.labelMedium) }
                        TextButton(onTerms, enabled = !busy) { Text("User Agreement", style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordField(label: String, value: String, onChange: (String) -> Unit, error: String?) {
    var visible by remember { mutableStateOf(false) }
    LineField(
        label, value, onChange, KeyboardType.Password, error,
        if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = {
            TextButton({ visible = !visible }) {
                Text(if (visible) "Hide" else "Show", style = MaterialTheme.typography.labelMedium)
            }
        },
    )
}

@Composable
internal fun LineField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    keyboard: KeyboardType = KeyboardType.Text,
    error: String? = null,
    transformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
) {
    TextField(
        value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
        label = { Text(label) }, textStyle = MaterialTheme.typography.bodyLarge,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = transformation,
        singleLine = singleLine,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent, unfocusedIndicatorColor = SoftPink,
        ),
    )
}

@Composable
internal fun PageWidth(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 480.dp).fillMaxWidth(), content = content)
    }
}

@Composable
internal fun ActionButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = modifier.widthIn(min = 186.dp).height(52.dp),
        enabled = enabled, shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Pink, contentColor = Color.White),
    ) { Text(text) }
}
