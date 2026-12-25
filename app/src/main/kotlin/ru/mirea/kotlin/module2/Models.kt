package ru.mirea.kotlin.module2

internal data class WaterDay(val ml: Int = 0, val streak: Int = 0) {
    fun drink(): WaterDay = if (ml > Int.MAX_VALUE - 250) this else copy(ml = ml + 250)
    fun finish(): WaterDay = WaterDay(
        streak = if (ml >= GOAL_ML) (streak.toLong() + 1).coerceAtMost(Int.MAX_VALUE.toLong()).toInt() else 0,
    )

    // В Bundle сохраняются только два целых числа, а не объект модели.
    fun savedState(): List<Int> = listOf(ml, streak)

    companion object {
        const val GOAL_ML = 1500

        fun restore(saved: List<Int>): WaterDay? {
            if (saved.size != 2 || saved[0] < 0 || saved[0] % 250 != 0 || saved[1] < 0) return null
            return WaterDay(saved[0], saved[1])
        }
    }
}

internal data class Product(val id: Int, val name: String, val price: Int)

internal data class Cart(val products: List<Product>) {
    val total: Int get() = products.sumOf { it.price }
    val canRemove: Boolean get() = products.isNotEmpty()
    val eligibleForFreeDelivery: Boolean get() = total > 500

    fun add(price: Int): Cart {
        val id = (products.lastOrNull()?.id ?: -1) + 1
        return Cart(products + Product(id, "Товар #${id + 1}", price))
    }
    fun removeLast(): Cart = Cart(products.dropLast(1))
}

// Номера маршрутов не зависят от порядка отображения в меню.
// Два задания Preview и два задания тестирования объединены в исходные экраны.
internal enum class PracticeTask(
    val id: Int,
    val numbers: IntRange,
    val title: String,
    val description: String,
) {
    GREETING(1, 1..2, "Приветствие и Preview", "Два варианта сборки и три предпросмотра"),
    TEXT(2, 3..3, "Оформление текста", "Одна строка из ресурсов, три вида оформления"),
    BUTTON(3, 4..4, "Кнопка", "Форма, рамка, тень и цвет"),
    AVATAR(4, 5..5, "Аватар", "Размеры, отступы и круглые инициалы"),
    VECTOR(5, 6..6, "Векторный круг", "Позиционирование и масштабирование изображения"),
    CONTACTS(6, 7..7, "Контакты", "Column, список и Row с иконкой"),
    WATER(7, 8..9, "Трекер воды и UI-тесты", "Состояние, счётчик воды и серия дней"),
    CART(8, 10..10, "Корзина", "Изменение списка, сумма и бесплатная доставка");

    val label: String
        get() = if (numbers.first == numbers.last) "№${numbers.first}" else "№${numbers.first}–${numbers.last}"
    val menuText: String get() = "$label · $title"

    companion object {
        fun fromId(id: Int): PracticeTask? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Учебная сессия корзины: исходные цены, удаление последнего товара,
 * воспроизводимая последовательность псевдослучайных цен от 1 до 99.
 * Индекс не меняется при удалении — следующий товар не повторяет удалённый.
 */
@ConsistentCopyVisibility
internal data class CartSession private constructor(
    val prices: List<Int>,
    private val priceCursor: Int,
) {
    val cart: Cart get() = Cart(prices.mapIndexed { index, price -> Product(index, "Товар #${index + 1}", price) })
    val canAdd: Boolean get() = prices.size < MAX_ITEMS

    fun addDemo(): CartSession {
        if (!canAdd) return this
        // Шаг 37 взаимно прост с 99: весь диапазон цен проходится по циклу без повторов.
        val price = (priceCursor * 37 + 71) % PRICE_COUNT + 1
        return CartSession(prices + price, (priceCursor + 1) % PRICE_COUNT)
    }

    fun removeLast(): CartSession = if (prices.isEmpty()) this else CartSession(prices.dropLast(1), priceCursor)

    // Первый элемент — позиция последовательности, остальные — цены.
    // 256 товаров достаточно для практики и ограничивает размер saved instance state.
    fun savedState(): List<Int> = listOf(priceCursor) + prices

    companion object {
        const val MAX_ITEMS = 256
        private const val PRICE_COUNT = 99
        private const val MAX_SAVED_PRICE = 150

        fun initial(): CartSession = CartSession(listOf(100, 150, 56), 0)

        fun restore(saved: List<Int>): CartSession? {
            if (saved.isEmpty() || saved.size > MAX_ITEMS + 1 || saved[0] !in 0 until PRICE_COUNT) return null
            val prices = saved.drop(1)
            if (prices.any { it !in 1..MAX_SAVED_PRICE }) return null
            return CartSession(prices, saved[0])
        }
    }
}
