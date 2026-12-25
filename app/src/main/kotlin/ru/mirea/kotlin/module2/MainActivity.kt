package ru.mirea.kotlin.module2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Module2Theme { PracticeApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PracticeApp() {
    // ID маршрута сохраняется независимо от содержимого экрана.
    var page by rememberSaveable { mutableIntStateOf(PracticeTask.GREETING.id) }
    val task = PracticeTask.fromId(page)
    val stateHolder = rememberSaveableStateHolder()
    BackHandler(enabled = task != null) { page = 0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(task?.label ?: "Модуль 2 · Практика", maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                actions = {
                    if (task != null) {
                        TextButton(onClick = { page = 0 }) {
                            Text("Все задания", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                },
            )
        },
    ) { inset ->
        // SaveableStateProvider оставляет rememberSaveable каждого задания
        // при уходе в меню. Ключ — стабильный ID, а не позиция в списке.
        stateHolder.SaveableStateProvider(task?.id ?: 0) {
            Box(
                Modifier.fillMaxSize().padding(inset),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    Modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight()
                        .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (task == null) {
                        PracticeMenu(onSelect = { page = it.id })
                    } else {
                        if (task != PracticeTask.WATER && task != PracticeTask.CART) {
                            Text(task.title, style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.semantics { heading() })
                        }
                        Text(task.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        HorizontalDivider()
                        when (task) {
                            PracticeTask.GREETING -> {
                                Hello(greetingName)
                                Text("Варианты namedDebug и missingDebug задают разные значения имени. "
                                    + "Три Preview доступны в UiBasics.kt.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            PracticeTask.TEXT -> TextVariations()
                            PracticeTask.BUTTON -> StyledButton()
                            PracticeTask.AVATAR -> InitialsAvatar()
                            PracticeTask.VECTOR -> { CircleTopEnd(); CircleCentered() }
                            PracticeTask.CONTACTS -> ContactsExercise()
                            PracticeTask.WATER -> WaterTracker()
                            PracticeTask.CART -> ShoppingCartScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeMenu(onSelect: (PracticeTask) -> Unit) {
    Text("10 заданий · 8 экранов", style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() })
    Text("Выбирайте упражнения в любом порядке. Введённые данные трекера и корзины "
        + "сохраняются при переходах и пересоздании экрана; для повторной демонстрации есть явный сброс.",
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    PracticeTask.entries.forEach { task ->
        OutlinedButton(
            onClick = { onSelect(task) },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 68.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(task.menuText, style = MaterialTheme.typography.titleMedium)
                Text(task.description, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Preview(name = "Меню · светлая тема", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun PracticeMenuLightPreview() = Module2Theme(darkTheme = false) {
    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PracticeMenu(onSelect = {})
    }
}

@Preview(name = "Меню · тёмная тема", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun PracticeMenuDarkPreview() = Module2Theme(darkTheme = true) {
    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PracticeMenu(onSelect = {})
    }
}
