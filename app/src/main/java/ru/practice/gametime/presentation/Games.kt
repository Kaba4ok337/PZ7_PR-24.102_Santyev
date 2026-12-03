package ru.practice.gametime.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject
import ru.practice.gametime.R
import ru.practice.gametime.domain.GameDraft
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Карточка раздела главного экрана.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
private data class Feature(val title: String, val description: String, val artwork: Int)

private val Features = listOf(
    Feature("Schedule", "Easily schedule event/games then find like minded players for battle. You up for it?", R.drawable.card_schedule),
    Feature("Statistics", "All data from previous and upcoming games can be found here", R.drawable.card_statistics),
    Feature("Discover Combats", "Find out what’s new and compete among players with new challenges and earn cash with game points", R.drawable.card_discover),
    Feature("Message Players", "Found the profile of a player that interests you? Start a conversation", R.drawable.card_chat),
)

@Composable
internal fun Landing(
    name: String,
    onSchedule: () -> Unit,
    onPrivacy: () -> Unit,
    onTerms: () -> Unit,
    onLogout: () -> Unit,
) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(Modifier.fillMaxWidth(0.84f), drawerContainerColor = Color.White) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(25.dp)) {
                    TextButton({ scope.launch { drawer.close() } }, Modifier.align(Alignment.End)) { Text("✕ Close") }
                    Text(name, Modifier.padding(vertical = 18.dp), color = Pink, style = MaterialTheme.typography.titleLarge)
                    Text("My Profile", Modifier.padding(vertical = 10.dp))
                    TextButton({ scope.launch { drawer.close(); onSchedule() } }) { Text("Schedule") }
                    listOf("Statistics", "Discover Combat", "Chat", "Change Language", "Change App Skin").forEach {
                        Text(it, Modifier.padding(horizontal = 12.dp, vertical = 13.dp))
                    }
                    TextButton(onPrivacy) { Text("Privacy Policy") }
                    TextButton(onTerms) { Text("User Agreement") }
                    Spacer(Modifier.height(20.dp))
                    TextButton(onLogout) { Text("Logout") }
                }
            }
        },
    ) {
        PageWidth {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton({ scope.launch { drawer.open() } }) { Text("☰ Menu", color = Pink) }
                    Text(name, style = MaterialTheme.typography.labelLarge)
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Features.forEachIndexed { index, feature ->
                        val click = if (index == 0) Modifier.clickable(onClick = onSchedule) else Modifier
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 164.dp).clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFFFF5480), Rose))).then(click),
                        ) {
                            Image(
                                painterResource(feature.artwork), null,
                                Modifier.align(Alignment.CenterEnd).fillMaxWidth(.43f).height(148.dp),
                                contentScale = ContentScale.Fit,
                            )
                            Column(
                                Modifier.fillMaxWidth(.63f).padding(start = 18.dp, top = 17.dp, bottom = 13.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Text(feature.title, color = Color.White, style = MaterialTheme.typography.labelLarge)
                                Text(feature.description, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                Text("→", color = Color.White)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Pink, Rose))).padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Statistics", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Text("Discover", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Box(
                        Modifier.size(58.dp).clip(CircleShape).border(2.dp, Color.White, CircleShape)
                            .clickable(role = Role.Button, onClick = onSchedule),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(painterResource(R.drawable.navigation_calendar), "Schedule Game", Modifier.size(30.dp))
                    }
                    Text("Chat", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Text("Profile", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

private val StartFormat = DateTimeFormatter.ofPattern("EEE, MMM d yyyy", Locale.US)
private val TimeFormat = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
private val Categories = listOf("Action", "Adventure", "Fighting", "Racing", "Sports", "Strategy", "Other")

@Composable
internal fun ScheduleScreen(
    busy: Boolean,
    savedDraft: String?,
    onDraftChange: (String) -> Unit,
    onBack: () -> Unit,
    onPublish: (GameDraft) -> Unit,
) {
    val draft = remember { runCatching { JSONObject(savedDraft.orEmpty()) }.getOrElse { JSONObject() } }
    val initial = remember { LocalDateTime.now().plusHours(1).withSecond(0).withNano(0) }
    var title by rememberSaveable { mutableStateOf(draft.optString("title")) }
    var category by rememberSaveable { mutableStateOf(draft.optString("category")) }
    var prize by rememberSaveable { mutableStateOf(draft.optString("prize")) }
    var description by rememberSaveable { mutableStateOf(draft.optString("description")) }
    var reminder by rememberSaveable { mutableStateOf(draft.optBoolean("reminder")) }
    var fromText by rememberSaveable { mutableStateOf(draft.optString("from", initial.toString())) }
    var untilText by rememberSaveable { mutableStateOf(draft.optString("until", initial.plusHours(1).toString())) }
    var expanded by remember { mutableStateOf(false) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val from = LocalDateTime.parse(fromText)
    val until = LocalDateTime.parse(untilText)

    LaunchedEffect(title, category, prize, description, reminder, fromText, untilText) {
        onDraftChange(
            JSONObject().put("title", title).put("category", category).put("prize", prize)
                .put("description", description).put("reminder", reminder)
                .put("from", fromText).put("until", untilText).toString(),
        )
    }

    PageWidth {
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(23.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            TextButton(onBack, enabled = !busy) { Text("← Back") }
            Text("Schedule Game", style = MaterialTheme.typography.headlineSmall, color = Pink)
            LineField("Game Name", title, { title = it }, error = if (attempted && title.isBlank()) "Enter a game name." else null)
            Box(Modifier.fillMaxWidth()) {
                TextButton({ expanded = true }, Modifier.fillMaxWidth()) {
                    Text(if (category.isBlank()) "Category  ▾" else "$category  ▾")
                }
                DropdownMenu(expanded, { expanded = false }) {
                    Categories.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = { category = option; expanded = false })
                    }
                }
            }
            if (attempted && category.isBlank()) Text("Choose a category.", color = MaterialTheme.colorScheme.error)
            LineField("Winning Price", prize, { prize = it }, KeyboardType.Decimal)
            DateTimeRow("FROM", from) { fromText = it.toString() }
            DateTimeRow("TO", until) { untilText = it.toString() }
            if (attempted && !until.isAfter(from)) {
                Text("Choose an end time after the start.", color = MaterialTheme.colorScheme.error)
            }
            LineField("Description", description, { description = it }, singleLine = false)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("REMINDERS", color = Pink, style = MaterialTheme.typography.labelMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(reminder, { reminder = it })
                    Text("Notification")
                }
            }
            ActionButton(
                if (busy) "Publishing…" else "Publish",
                Modifier.align(Alignment.CenterHorizontally),
                enabled = !busy,
            ) {
                attempted = true
                if (title.isNotBlank() && category.isNotBlank() && until.isAfter(from)) {
                    onPublish(GameDraft(title.trim(), category, prize.trim(), from, until, description.trim(), reminder))
                }
            }
        }
    }
}

@Composable
private fun DateTimeRow(label: String, dateTime: LocalDateTime, onChange: (LocalDateTime) -> Unit) {
    val context = LocalContext.current
    Column {
        Text(label, color = Pink, style = MaterialTheme.typography.labelMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton({
                DatePickerDialog(
                    context, { _, year, month, day ->
                        onChange(java.time.LocalDate.of(year, month + 1, day).atTime(dateTime.toLocalTime()))
                    }, dateTime.year, dateTime.monthValue - 1, dateTime.dayOfMonth,
                ).show()
            }) { Text(dateTime.format(StartFormat).uppercase(Locale.US) + "  ▾", color = Ink) }
            TextButton({
                TimePickerDialog(
                    context, { _, hour, minute -> onChange(dateTime.withHour(hour).withMinute(minute)) },
                    dateTime.hour, dateTime.minute, android.text.format.DateFormat.is24HourFormat(context),
                ).show()
            }) { Text(dateTime.format(TimeFormat) + "  ▾", color = Ink) }
        }
    }
}

@Composable
internal fun SuccessScreen(onDone: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFFFF718F), Rose)))) {
        TextButton(onDone, Modifier.align(Alignment.TopEnd).padding(10.dp)) { Text("✕ Close", color = Color.White) }
        Column(
            Modifier.align(Alignment.Center).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(17.dp),
        ) {
            Box(Modifier.size(112.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Text("✓", color = Pink, fontSize = 58.sp)
            }
            Text("Published\nSuccessful", style = MaterialTheme.typography.headlineSmall,
                color = Color.White, textAlign = TextAlign.Center)
            Text("Your scheduled game has been saved.", color = Color.White, textAlign = TextAlign.Center)
            ActionButton("Statistics", onClick = onDone)
        }
    }
}
