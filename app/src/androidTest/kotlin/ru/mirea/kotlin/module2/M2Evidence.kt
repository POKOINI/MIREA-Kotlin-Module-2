package ru.mirea.kotlin.module2

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Optional evidence on a real device/emulator, not generated illustrations.
 * Run explicitly via adb with "-e m2Evidence true -e class ru.mirea.kotlin.module2.M2Evidence".
 */
@RunWith(AndroidJUnit4::class)
class M2Evidence {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun open(text: String) {
        app.onNodeWithText("Все задания").performClick()
        app.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun save(name: String, waitMs: Long = 900) {
        app.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val directory = File(instrumentation.targetContext.filesDir, "m2-evidence")
        check(directory.isDirectory || directory.mkdirs()) { "Cannot create ${directory.name}" }
        // The system compositor can present an older frame after Compose settles.
        android.os.SystemClock.sleep(waitMs)
        val bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot()) {
            "UiAutomation returned no screenshot for $name"
        }
        try {
            File(directory, "$name.png").outputStream().use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) { "PNG encoding failed: $name" }
            }
        } finally {
            bitmap.recycle()
        }
    }

    @Test fun captureActualScreensWhenExplicitlyRequested() {
        assumeTrue(
            "Optional visual evidence requires -e m2Evidence true",
            InstrumentationRegistry.getArguments().getString("m2Evidence") == "true",
        )
        app.onNodeWithText("Привет, Гость!").assertIsDisplayed()
        save("01-greeting-named")

        open("№3 · Оформление текста")
        app.onAllNodesWithText("Jetpack Compose — это современный", substring = true)[0].assertIsDisplayed()
        save("03-text")

        open("№4 · Кнопка")
        app.onNodeWithText("Кнопка").assertIsDisplayed()
        save("04-button")

        open("№5 · Аватар")
        app.onNodeWithText("ДП").assertIsDisplayed()
        save("05-avatar")

        open("№6 · Векторный круг")
        app.onNodeWithContentDescription("Оранжевый круг").assertIsDisplayed()
        app.onNodeWithContentDescription("Фиолетовый круг").assertIsDisplayed()
        save("06-circles")

        open("№7 · Контакты")
        app.onNodeWithText("Имя: Василий").performScrollTo().assertIsDisplayed()
        app.onNodeWithContentDescription("Избранный контакт").performScrollTo().assertIsDisplayed()
        save("07-contacts")

        open("№8–9 · Трекер воды и UI-тесты")
        app.onNodeWithText("0 мл").assertIsDisplayed()
        app.onNodeWithText("Дней подряд с 1500 мл и больше: 0").assertIsDisplayed()
        save("08-water-initial")
        repeat(6) { app.onNodeWithText("+250 мл").performClick() }
        app.onNodeWithText("1500 мл").assertIsDisplayed()
        save("08-water-goal")
        app.onNodeWithText("Завершить день").performClick()
        app.onNodeWithText("0 мл").assertIsDisplayed()
        app.onNodeWithText("Дней подряд с 1500 мл и больше: 1").assertIsDisplayed()
        save("08-water-streak")

        open("№10 · Корзина")
        app.onNodeWithText("Товаров на сумму: 306 рублей").performScrollTo().assertIsDisplayed()
        save("10-cart-initial")
        app.onNodeWithText("Добавить товар").performScrollTo().performClick()
        app.onNodeWithText("Товар #4", substring = true).performScrollTo().assertIsDisplayed()
        save("10-cart-added")
        app.onNodeWithText("Удалить товар").performScrollTo().performClick()
        app.onNodeWithText("Товар #4", substring = true).assertDoesNotExist()
        app.onNodeWithText("Товаров на сумму: 306 рублей").performScrollTo().assertIsDisplayed()
        repeat(3) { app.onNodeWithText("Удалить товар").performScrollTo().performClick() }
        app.onNodeWithText("Корзина пуста").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Удалить товар").assertDoesNotExist()
        save("10-cart-empty")
        
        open("№8–9 · Трекер воды и UI-тесты")
        open("№10 · Корзина")
        // Навигация больше не сбрасывает данные. Проверяем пустую корзину,
        // затем начинаем явно новый демонстрационный сеанс.
        app.onNodeWithText("Корзина пуста").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Сбросить корзину").performScrollTo().performClick()
        fun total(): Int = app.onNodeWithText("Товаров на сумму:", substring = true)
            .fetchSemanticsNode().config[SemanticsProperties.Text].joinToString()
            .substringAfter("Товаров на сумму: ").substringBefore(" рублей").toInt()
        check(total() == 306)
        var attempts = 0
        while (total() <= 500 && attempts++ < 25) {
            app.onNodeWithText("Добавить товар").performScrollTo().performClick()
        }
        check(total() > 500) { "Deterministic cart did not cross free-delivery threshold" }
        save("10-cart-toast", 350)
    }
}
