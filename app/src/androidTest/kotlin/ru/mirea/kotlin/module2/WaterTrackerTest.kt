package ru.mirea.kotlin.module2

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WaterTrackerTest {
    @get:Rule val composeRule = createComposeRule()

    private fun start() = composeRule.setContent { Module2Theme { WaterTracker() } }
    private fun drink(times: Int) = repeat(times) { composeRule.onNodeWithText("+250 мл").performClick() }
    private fun finish() = composeRule.onNodeWithText("Завершить день").performClick()
    private fun assertStreak(days: Int) =
        composeRule.onNodeWithText("Дней подряд с 1500 мл и больше: $days").assertIsDisplayed()

    @Test fun addButtonIsVisibleAndAdds250EachTime() {
        start()
        composeRule.onNodeWithText("+250 мл").assertIsDisplayed()
        drink(2)
        composeRule.onNodeWithText("500 мл").assertIsDisplayed()
    }

    @Test fun finishButtonIsVisibleAndClearsVolume() {
        start()
        drink(1)
        composeRule.onNodeWithText("Завершить день").assertIsDisplayed()
        finish()
        composeRule.onNodeWithText("0 мл").assertIsDisplayed()
    }

    @Test fun streakCountsConsecutiveGoalsAndResetsIfMissed() {
        start()
        assertStreak(0)
        repeat(2) { drink(6); finish() }
        assertStreak(2)
        drink(5)
        finish()
        assertStreak(0)
    }
}
