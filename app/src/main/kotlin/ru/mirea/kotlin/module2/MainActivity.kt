package ru.mirea.kotlin.module2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Module2Theme { PracticeApp() } }
    }
}

@Composable
internal fun Module2Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFF5C18BF), surface = Color.White),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PracticeApp() {
    var page by rememberSaveable { mutableIntStateOf(1) }
    BackHandler(enabled = page != 0) { page = 0 }
    val screenNames = listOf(
        "Приветствие и Preview", "Оформление текста", "Кнопка", "Аватар",
        "Векторный круг", "Контакты", "Трекер воды и UI-тесты", "Корзина",
    )
    val tasks = listOf("№1–2", "№3", "№4", "№5", "№6", "№7", "№8–9", "№10")
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (page == 0) "Модуль 2 · Практика" else tasks[page - 1]) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                ),
                actions = {
                    if (page != 0) TextButton(onClick = { page = 0 }) {
                        Text("Все задания", color = Color.White)
                    }
                },
            )
        },
    ) { inset ->
        key(page) {
            Column(
                Modifier.fillMaxSize().padding(inset).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (page) {
                    0 -> screenNames.forEachIndexed { index, name ->
                        OutlinedButton(
                            onClick = { page = index + 1 },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("${tasks[index]} · $name") }
                    }
                    1 -> Hello(greetingName)
                    2 -> TextVariations()
                    3 -> StyledButton()
                    4 -> InitialsAvatar()
                    5 -> { CircleTopEnd(); CircleCentered() }
                    6 -> ContactsExercise()
                    7 -> WaterTracker()
                    8 -> ShoppingCartScreen()
                }
            }
        }
    }
}
