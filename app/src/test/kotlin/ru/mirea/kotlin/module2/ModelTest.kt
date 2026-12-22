package ru.mirea.kotlin.module2

import org.junit.Assert.*
import org.junit.Test

class ModelTest {
    @Test fun waterIncrements250() {
        assertEquals(500, WaterDay().drink().drink().ml)
    }
    @Test fun threshold1500CountsAndFinishClearsMl() {
        var day = WaterDay()
        repeat(6) { day = day.drink() }
        assertEquals(WaterDay(streak = 1), day.finish())
        assertEquals(WaterDay(streak = 2), day.copy(streak = 1).finish())
    }
    @Test fun belowGoalResetsConsecutiveDays() {
        assertEquals(WaterDay(), WaterDay(1250, 3).finish())
    }
    @Test fun totalsDoNotAccumulateOnRepeatedRead() {
        val cart = Cart(emptyList()).add(100).add(150).add(56)
        repeat(3) { assertEquals(306, cart.total) }
        assertEquals(250, cart.removeLast().total)
    }
    @Test fun freeDeliveryIsStrictlyGreaterThan500() {
        assertFalse(Cart(emptyList()).add(500).eligibleForFreeDelivery)
        assertTrue(Cart(emptyList()).add(501).eligibleForFreeDelivery)
    }
    @Test fun removalUsesLastProductAndSafeWhenEmpty() {
        val empty = Cart(emptyList())
        val cart = empty.add(100).add(150)
        assertEquals(100, cart.removeLast().total)
        assertFalse(cart.removeLast().removeLast().canRemove)
        assertEquals(empty, empty.removeLast())
    }
}
