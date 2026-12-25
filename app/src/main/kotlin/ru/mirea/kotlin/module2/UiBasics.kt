package ru.mirea.kotlin.module2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// №1. Нужное значение поступает из отдельного source set варианта сборки.
@Composable
fun Hello(name: String?, modifier: Modifier = Modifier) {
    Text(if (name == null) "Имя не задано" else "Привет, $name!", modifier)
}

// №2. Эти предпросмотры отображаются в Android Studio.
@Preview(name = "portrait", device = "spec:width=411dp,height=891dp,orientation=portrait", showSystemUi = true)
@Composable
private fun HelloPreviewPortrait() = Module2Theme { Hello("Гость", Modifier.padding(start = 12.dp, top = 36.dp)) }

@Preview(name = "landscape", device = "spec:width=411dp,height=891dp,orientation=landscape", showSystemUi = true)
@Composable
private fun HelloPreviewLandscape() = Module2Theme { Hello("Гость", Modifier.padding(start = 12.dp, top = 36.dp)) }

@Preview(name = "round", device = "spec:width=200dp,height=200dp,isRound=true", showSystemUi = true,
    showBackground = true, backgroundColor = 0xFFFFFF00)
@Composable
private fun HelloPreviewRound() = Module2Theme {
    Box(Modifier.fillMaxSize().clip(CircleShape).background(Color.Yellow), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides Color.Black) {
            Hello("Гость")
        }
    }
}

// №3. Все три примера берут строку непосредственно из res/values/strings.xml.
@Composable
internal fun TextVariations() {
    val sample = stringResource(R.string.compose_description)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Светлый фон выделяет учебный образец и сохраняет контраст заданного зелёного цвета.
        Text(sample, Modifier.fillMaxWidth().background(Color.White).padding(8.dp), color = Color(0xFF008000), fontSize = 16.sp,
            fontStyle = FontStyle.Italic, textAlign = TextAlign.Center)
        Text(sample, Modifier.fillMaxWidth(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(sample, Modifier.fillMaxWidth().background(Color(0xFF00C853)), color = Color.Black,
            fontSize = 24.sp, textDecoration = TextDecoration.Underline,
            style = TextStyle(textIndent = TextIndent(firstLine = 48.sp)))
    }
}
@Preview(name = "Три варианта текста", widthDp = 360, showBackground = true)
@Composable private fun VariationsPreview() = Module2Theme { TextVariations() }

// №4.
@Composable
internal fun StyledButton() {
    Button(
        onClick = {},
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, Color.Gray),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray, contentColor = Color.Black),
    ) { Text("Кнопка") }
}

// №5. 100 dp минус 2×16 dp дают круг диаметром 68 dp.
@Composable
internal fun InitialsAvatar() {
    Box(Modifier.fillMaxWidth().height(100.dp).background(Color.Gray).padding(vertical = 16.dp),
        contentAlignment = Alignment.Center) {
        Box(Modifier.size(68.dp).clip(CircleShape).background(Color(0xFFEEE5FF)),
            contentAlignment = Alignment.Center) {
            Text("ДП", color = Color(0xFF361765), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// №6.
@Composable
internal fun CircleTopEnd() {
    Box(Modifier.widthIn(max = 240.dp).fillMaxWidth().height(120.dp).background(Color.Black)) {
        Image(painterResource(R.drawable.circle), "Оранжевый круг", Modifier.size(48.dp).align(Alignment.TopEnd))
    }
}
@Composable
internal fun CircleCentered() {
    Box(Modifier.widthIn(max = 240.dp).fillMaxWidth().height(120.dp).background(Color.Blue),
        contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.circle), "Фиолетовый круг", Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds, colorFilter = ColorFilter.tint(Color(0xFFA020F0)))
    }
}

private data class Contact(val name: String, val patronymic: String, val surname: String, val phone: String, val address: String)
private val examples = listOf(
    Contact("Евгений", "Андреевич", "Лукашин", "+7 000 000 00 01", "Учебный город, Примерная ул., д. 1"),
    Contact("Василий", "Егорович", "Кузякин", "---", "Учебная область, Тестовая ул., д. 2"),
    Contact("Людмила", "Прокофьевна", "Калугина", "+7 000 000 00 03", "Учебный город, Демонстрационная ул., д. 3"),
)
@Composable
private fun ContactColumn(c: Contact, modifier: Modifier = Modifier, centered: Boolean = false,
                          textColor: Color = Color.Unspecified) {
    Column(modifier, horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
        for (line in listOf("Имя: ${c.name}", "Отчество: ${c.patronymic}", "Фамилия: ${c.surname}",
            "Мобильный телефон: ${c.phone}", "Адрес: ${c.address}")) {
            Text(line, color = textColor, textAlign = if (centered) TextAlign.Center else TextAlign.Start)
        }
    }
}
@Composable
private fun ContactList() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        examples.forEach { ContactColumn(it, Modifier.fillMaxWidth().background(Color.LightGray).padding(8.dp), true, Color.Black) }
    }
}
@Composable
private fun ContactRow() {
    Row(Modifier.fillMaxWidth().background(Color.LightGray).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ContactColumn(examples.first(), Modifier.weight(1f), true, Color.Black)
        Image(painterResource(R.drawable.favorite), "Избранный контакт", Modifier.size(28.dp))
    }
}
// №7. Две компоновки Column и одна Row, аналогичные трём иллюстрациям задания.
@Composable
internal fun ContactsExercise() {
    ContactColumn(examples.first())
    ContactList()
    ContactRow()
}
@Preview(name = "№7 · Column · один контакт", widthDp = 360, showBackground = true)
@Composable private fun ContactColumnPreview() = Module2Theme { ContactColumn(examples.first()) }
@Preview(name = "№7 · Column · список", widthDp = 360, showBackground = true)
@Composable private fun ContactListPreview() = Module2Theme { ContactList() }
@Preview(name = "№7 · Row · контакт и значок", widthDp = 360, showBackground = true)
@Composable private fun ContactRowPreview() = Module2Theme { ContactRow() }
