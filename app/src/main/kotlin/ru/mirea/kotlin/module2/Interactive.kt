package ru.mirea.kotlin.module2

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val WaterSaver = listSaver<WaterDay, Int>(
    save = { it.savedState() }, restore = { WaterDay.restore(it) },
)
private val CartSaver = listSaver<CartSession, Int>(
    save = { it.savedState() }, restore = { CartSession.restore(it) },
)

// №8. Состояние переживает пересоздание Activity и переходы между заданиями.
@Composable
fun WaterTracker() {
    var day by rememberSaveable(stateSaver = WaterSaver) { mutableStateOf(WaterDay()) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Трекер воды", style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() })
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = MaterialTheme.shapes.large,
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${day.ml} мл", style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                LinearProgressIndicator(
                    progress = { (day.ml.toFloat() / WaterDay.GOAL_ML).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Учебная цель — ${WaterDay.GOAL_ML} мл")
                Text("Дней подряд с 1500 мл и больше: ${day.streak}",
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
        Button(onClick = { day = day.drink() }, modifier = Modifier.fillMaxWidth()) { Text("+250 мл") }
        OutlinedButton(onClick = { day = day.finish() }, modifier = Modifier.fillMaxWidth()) { Text("Завершить день") }
        TextButton(onClick = { day = WaterDay() }, modifier = Modifier.fillMaxWidth()) { Text("Сбросить трекер") }
    }
}

// №10. Derived сумма не накапливается, последовательность цен воспроизводима.
// Toast остаётся только в обработчике добавления, не возникает при восстановлении состояния.
@Composable
internal fun ShoppingCartScreen() {
    var session by rememberSaveable(stateSaver = CartSaver) { mutableStateOf(CartSession.initial()) }
    val cart = remember(session) { session.cart }
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Корзина", style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() })
        if (!cart.canRemove) {
            Text("Корзина пуста", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            // Отдельная ограниченная область списка: 256 учебных товаров
            // не создают сразу 256 видимых строк внутри прокручиваемого экрана.
            LazyColumn(
                Modifier.fillMaxWidth().heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(cart.products, key = { it.id }, contentType = { "cart-product" }) {
                    Text("${it.name} — ${it.price} рублей", modifier = Modifier.padding(vertical = 3.dp))
                }
            }
        }
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Товаров на сумму: ${cart.total} рублей", style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                Text(if (cart.eligibleForFreeDelivery) "Бесплатная доставка доступна"
                    else "До бесплатной доставки: ${501 - cart.total} рублей",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Button(
            enabled = session.canAdd,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val updated = session.addDemo()
                session = updated
                if (updated.cart.eligibleForFreeDelivery) {
                    Toast.makeText(context, "Доставка бесплатная!", Toast.LENGTH_SHORT).show()
                }
            },
        ) { Text("Добавить товар") }
        if (!session.canAdd) Text("Лимит учебного списка: ${CartSession.MAX_ITEMS} товаров")
        if (cart.canRemove) {
            OutlinedButton(onClick = { session = session.removeLast() }, modifier = Modifier.fillMaxWidth()) {
                Text("Удалить товар")
            }
        }
        TextButton(onClick = { session = CartSession.initial() }, modifier = Modifier.fillMaxWidth()) {
            Text("Сбросить корзину")
        }
    }
}
