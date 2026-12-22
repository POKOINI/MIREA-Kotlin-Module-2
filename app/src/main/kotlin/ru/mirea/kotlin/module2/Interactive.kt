package ru.mirea.kotlin.module2

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.random.Random

// №8. Состояние переживает пересоздание Activity, например поворот.
@Composable
fun WaterTracker() {
    var ml by rememberSaveable { mutableIntStateOf(0) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Трекер воды", style = MaterialTheme.typography.headlineMedium)
        Text("$ml мл", style = MaterialTheme.typography.displaySmall)
        Text("Дней подряд с 1500 мл и больше: $streak")
        Button(onClick = { ml = WaterDay(ml, streak).drink().ml }) { Text("+250 мл") }
        OutlinedButton(onClick = {
            val next = WaterDay(ml, streak).finish()
            ml = next.ml
            streak = next.streak
        }) { Text("Завершить день") }
    }
}

// №10. Сумма вычисляется заново по данным, а Toast вызывается только из обработчика.
@Composable
internal fun ShoppingCartScreen() {
    var items by rememberSaveable { mutableStateOf(arrayListOf(100, 150, 56)) }
    val cart = Cart(items.mapIndexed { index, price -> Product(index, "Товар #${index + 1}", price) })
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Корзина", style = MaterialTheme.typography.headlineMedium)
        if (!cart.canRemove) Text("Корзина пуста")
        cart.products.forEach { Text("${it.name} — ${it.price} рублей") }
        Text("Товаров на сумму: ${cart.total} рублей")
        Button(onClick = {
            val updated = cart.add(Random.nextInt(1, 100))
            items = ArrayList(updated.products.map { it.price })
            if (updated.eligibleForFreeDelivery) {
                Toast.makeText(context, "Доставка бесплатная!", Toast.LENGTH_SHORT).show()
            }
        }) { Text("Добавить товар") }
        if (cart.canRemove) {
            OutlinedButton(onClick = {
                items = ArrayList(cart.removeLast().products.map { it.price })
            }) { Text("Удалить товар") }
        }
    }
}
