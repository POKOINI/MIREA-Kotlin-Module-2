package ru.mirea.kotlin.module2

import org.junit.Assert.*
import org.junit.Test

class PracticeStateTest {
    @Test fun allTenExerciseNumbersKeepStableRoutes() {
        assertEquals((1..8).toList(), PracticeTask.entries.map { it.id })
        assertEquals((1..10).toList(), PracticeTask.entries.flatMap { it.numbers })
        assertEquals("№1–2 · Приветствие и Preview", PracticeTask.fromId(1)?.menuText)
        assertEquals("№8–9 · Трекер воды и UI-тесты", PracticeTask.fromId(7)?.menuText)
        assertNull(PracticeTask.fromId(0))
        assertNull(PracticeTask.fromId(99))
    }

    @Test fun deterministicCartPreservesInitialAndExactFreeDeliveryThreshold() {
        val initial = CartSession.initial()
        assertEquals(306, initial.cart.total)
        var session = initial
        val prices = mutableListOf<Int>()
        repeat(4) {
            session = session.addDemo()
            prices.add(session.prices.last())
            if (it < 3) assertFalse(session.cart.eligibleForFreeDelivery)
        }
        assertEquals(listOf(72, 10, 47, 84), prices)
        assertEquals(519, session.cart.total)
        assertTrue(session.cart.eligibleForFreeDelivery)
        assertEquals(306, initial.cart.total)
        assertEquals(session, generateSequence(initial) { it.addDemo() }.elementAt(4))
    }

    @Test fun removalDoesNotRewindPriceSequenceAndEmptyRemovalIsSafe() {
        val afterFirst = CartSession.initial().addDemo()
        val removed = afterFirst.removeLast()
        assertEquals(306, removed.cart.total)
        assertEquals(10, removed.addDemo().prices.last())
        var empty = removed
        repeat(3) { empty = empty.removeLast() }
        assertFalse(empty.cart.canRemove)
        assertEquals(empty, empty.removeLast())
        assertEquals(10, empty.addDemo().cart.total)
    }

    @Test fun cartSavedStateRoundTripsExactPricesAndNextValue() {
        val edited = CartSession.initial().addDemo().addDemo().removeLast()
        val restored = CartSession.restore(edited.savedState())
        assertEquals(edited, restored)
        assertEquals(edited.addDemo(), restored?.addDemo())
        assertEquals(listOf(100, 150, 56), CartSession.initial().prices)
    }

    @Test fun cartCapacityAndCorruptSavedStateAreBounded() {
        var session = CartSession.initial()
        repeat(CartSession.MAX_ITEMS) { session = session.addDemo() }
        assertEquals(CartSession.MAX_ITEMS, session.prices.size)
        assertFalse(session.canAdd)
        assertEquals(session, session.addDemo())
        assertTrue(session.removeLast().canAdd)
        listOf(emptyList(), listOf(-1), listOf(99), listOf(0, -1), listOf(0, 151),
            List(CartSession.MAX_ITEMS + 2) { 1 }).forEach {
            assertNull(CartSession.restore(it))
        }
        assertEquals(emptyList<Int>(), CartSession.restore(listOf(0))?.prices)
    }

    @Test fun waterSavedStateRoundTripAndInvalidValuesRejected() {
        val water = WaterDay(1250, 3).drink()
        assertEquals(water, WaterDay.restore(water.savedState()))
        assertEquals(WaterDay(streak = 4), WaterDay.restore(water.savedState())?.finish())
        listOf(emptyList(), listOf(0), listOf(1, 0), listOf(-250, 0), listOf(250, -1),
            listOf(250, 1, 2)).forEach { assertNull(WaterDay.restore(it)) }
    }

    @Test fun waterCountersCannotOverflowNegative() {
        val maxVolume = Int.MAX_VALUE / 250 * 250
        val saturated = WaterDay(maxVolume, Int.MAX_VALUE)
        assertEquals(saturated, saturated.drink())
        assertEquals(WaterDay(streak = Int.MAX_VALUE), saturated.finish())
    }
}
