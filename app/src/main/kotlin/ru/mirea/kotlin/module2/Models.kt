package ru.mirea.kotlin.module2

internal data class WaterDay(val ml: Int = 0, val streak: Int = 0) {
    fun drink(): WaterDay = copy(ml = ml + 250)
    fun finish(): WaterDay = WaterDay(streak = if (ml >= 1500) streak + 1 else 0)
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
