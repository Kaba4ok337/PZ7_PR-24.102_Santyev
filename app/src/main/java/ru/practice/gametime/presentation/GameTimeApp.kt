package ru.practice.gametime.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.practice.gametime.R
import ru.practice.gametime.data.Preferences
import ru.practice.gametime.domain.GameRepository

/**
 * Экраны и сохранённые маршруты конкурсного спринта.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
internal enum class Screen {
    SPLASH, WELCOME, REGISTER, LOGIN, LANDING, SCHEDULE, SUCCESS, PRIVACY, TERMS,
}

internal val Pink = Color(0xFFFF386A)
internal val Rose = Color(0xFFF72560)
internal val SoftPink = Color(0xFFFFD1DC)
internal val Ink = Color(0xFF17131A)

private val AppFont = FontFamily(
    Font(R.font.poppins_regular), Font(R.font.poppins_semibold, FontWeight.SemiBold),
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = AppFont, fontSize = 14.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = AppFont, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    labelMedium = TextStyle(fontFamily = AppFont, fontSize = 11.sp),
)

@Composable
internal fun GameTimeApp(preferences: Preferences, repository: GameRepository) {
    var screen by rememberSaveable { mutableStateOf(Screen.SPLASH) }
    var legalBack by rememberSaveable { mutableStateOf(Screen.LOGIN) }
    var session by remember { mutableStateOf(preferences.session) }
    var busy by remember { mutableStateOf(false) }
    var notification by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = screen != Screen.SPLASH && screen != Screen.SUCCESS
            controller.isAppearanceLightNavigationBars = screen != Screen.SPLASH && screen != Screen.SUCCESS
        }
    }

    fun navigate(next: Screen) {
        screen = next
        if (next != Screen.SPLASH) preferences.screen = next.name
    }

    fun openLegal(next: Screen) {
        legalBack = screen
        preferences.legalBack = screen.name
        navigate(next)
    }

    fun completeRequest(request: suspend () -> Screen) {
        if (busy) return
        busy = true
        notification = null
        scope.launch {
            try {
                navigate(request())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                notification = when (failure) {
                    is java.net.ConnectException, is java.net.UnknownHostException, is java.net.SocketTimeoutException ->
                        "Unable to reach the server. Check your connection."
                    is java.io.IOException -> failure.message ?: "Server request failed."
                    else -> "Unable to read the server response."
                }
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (screen != Screen.SPLASH) return@LaunchedEffect
        delay(850)
        val restored = Screen.entries.firstOrNull { it.name == preferences.screen }
        legalBack = Screen.entries.firstOrNull { it.name == preferences.legalBack } ?: Screen.LOGIN
        val safeRestore = when (restored) {
            Screen.LANDING, Screen.SCHEDULE, Screen.SUCCESS -> restored.takeIf { session != null }
            Screen.PRIVACY, Screen.TERMS, Screen.LOGIN, Screen.REGISTER -> restored
            else -> null
        }
        navigate(
            when {
                !preferences.onboarded -> Screen.WELCOME
                safeRestore != null -> safeRestore
                session != null -> Screen.LANDING
                else -> Screen.LOGIN
            },
        )
    }

    LaunchedEffect(notification) {
        if (notification != null) {
            delay(5_000)
            notification = null
        }
    }
    BackHandler(enabled = busy) { }
    BackHandler(!busy && screen in setOf(Screen.SCHEDULE, Screen.SUCCESS, Screen.PRIVACY, Screen.TERMS)) {
        navigate(if (screen == Screen.PRIVACY || screen == Screen.TERMS) legalBack else Screen.LANDING)
    }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Pink, surface = Color.White, background = Color.White, onSurface = Ink),
        typography = AppTypography,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = if (screen == Screen.SPLASH) Rose else Color.White,
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (screen) {
                    Screen.SPLASH -> Splash()
                    Screen.WELCOME -> Onboarding(preferences.welcomePage, { preferences.welcomePage = it }) {
                        preferences.finishOnboarding()
                        navigate(Screen.REGISTER)
                    }
                    Screen.REGISTER, Screen.LOGIN -> AuthScreen(
                        registration = screen == Screen.REGISTER,
                        busy = busy,
                        onSwitch = { navigate(if (screen == Screen.REGISTER) Screen.LOGIN else Screen.REGISTER) },
                        onPrivacy = { openLegal(Screen.PRIVACY) },
                        onTerms = { openLegal(Screen.TERMS) },
                    ) { registration, name, username, phone, email, password ->
                        completeRequest {
                            val opened = if (registration) repository.register(name, username, phone, email, password)
                            else repository.login(email, password)
                            session = opened
                            preferences.session = opened
                            Screen.LANDING
                        }
                    }
                    Screen.LANDING -> Landing(
                        name = session?.name.orEmpty(),
                        onSchedule = { navigate(Screen.SCHEDULE) },
                        onPrivacy = { openLegal(Screen.PRIVACY) },
                        onTerms = { openLegal(Screen.TERMS) },
                        onLogout = {
                            session = null
                            preferences.session = null
                            preferences.draft = null
                            navigate(Screen.LOGIN)
                        },
                    )
                    Screen.SCHEDULE -> ScheduleScreen(
                        busy, preferences.draft, { preferences.draft = it }, { navigate(Screen.LANDING) },
                    ) { draft ->
                        completeRequest {
                            val token = session?.token ?: throw java.io.IOException("Sign in before publishing a game.")
                            repository.publish(token, draft)
                            preferences.draft = null
                            Screen.SUCCESS
                        }
                    }
                    Screen.SUCCESS -> SuccessScreen { navigate(Screen.LANDING) }
                    Screen.PRIVACY, Screen.TERMS -> LegalScreen(screen == Screen.PRIVACY) { navigate(legalBack) }
                }
                notification?.let { message ->
                    Snackbar(
                        modifier = Modifier.align(Alignment.TopCenter).padding(12.dp),
                        containerColor = Rose,
                        contentColor = Color.White,
                        action = { TextButton({ notification = null }) { Text("Close", color = Color.White) } },
                    ) { Text(message) }
                }
            }
        }
    }
}
