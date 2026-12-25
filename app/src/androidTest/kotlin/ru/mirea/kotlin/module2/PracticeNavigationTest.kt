package ru.mirea.kotlin.module2

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PracticeNavigationTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun open(text: String) {
        app.onNodeWithText("Все задания").performClick()
        app.onNodeWithText(text).performScrollTo().performClick()
    }

    @Test fun waterRetainsStateAcrossNavigationAndActivityRecreation() {
        open("№8–9 · Трекер воды и UI-тесты")
        repeat(2) { app.onNodeWithText("+250 мл").performClick() }
        open("№10 · Корзина")
        open("№8–9 · Трекер воды и UI-тесты")
        app.onNodeWithText("500 мл").assertIsDisplayed()
        app.activityRule.scenario.recreate()
        app.onNodeWithText("500 мл").assertIsDisplayed()
        app.onNodeWithText("Сбросить трекер").performScrollTo().performClick()
        app.onNodeWithText("0 мл").assertIsDisplayed()
    }

    @Test fun cartSurvivesNavigationAndRecreationWithPredictableNextPrice() {
        open("№10 · Корзина")
        app.onNodeWithText("Добавить товар").performScrollTo().performClick()
        app.onNodeWithText("Товаров на сумму: 378 рублей").performScrollTo().assertIsDisplayed()
        open("№8–9 · Трекер воды и UI-тесты")
        open("№10 · Корзина")
        app.onNodeWithText("Товаров на сумму: 378 рублей").performScrollTo().assertIsDisplayed()
        app.activityRule.scenario.recreate()
        app.onNodeWithText("Добавить товар").performScrollTo().performClick()
        app.onNodeWithText("Товаров на сумму: 388 рублей").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Сбросить корзину").performScrollTo().performClick()
        app.onNodeWithText("Товаров на сумму: 306 рублей").performScrollTo().assertIsDisplayed()
    }

    @Test fun cartShowsStrictDeliveryStateAndRemoveDisappearsWhenEmpty() {
        open("№10 · Корзина")
        repeat(4) { app.onNodeWithText("Добавить товар").performScrollTo().performClick() }
        app.onNodeWithText("Товаров на сумму: 519 рублей").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Бесплатная доставка доступна").performScrollTo().assertIsDisplayed()
        repeat(7) { app.onNodeWithText("Удалить товар").performScrollTo().performClick() }
        app.onNodeWithText("Корзина пуста").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Удалить товар").assertDoesNotExist()
    }
}
