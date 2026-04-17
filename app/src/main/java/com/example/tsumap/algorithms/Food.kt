package com.example.tsumap

import android.graphics.Point
import java.time.LocalTime

enum class Food(
    val title: String,
    val coord: Point,
    val menu: List<String>,
    val startWork: LocalTime,
    val endWork: LocalTime,
    val lastOrderMinutes: Int = 30
) {
    Pancakes(
        title = "Сибирские Блины",
        coord = Point(125, 80),
        menu = listOf("Блины", "Чай"),
        startWork = LocalTime.of(8, 0),
        endWork = LocalTime.of(22, 0)
    ),
    XOBakery(
        title = "XOBakery",
        coord = Point(95, 123),
        menu = listOf("Выпечка", "Кофе", "Круассан"),
        startWork = LocalTime.of(7, 30),
        endWork = LocalTime.of(21, 0)
    ),
    StarBooks(
        title = "StarBooks",
        coord = Point(120, 87),
        menu = listOf("Выпечка", "Кофе", "Капучино", "Латте"),
        startWork = LocalTime.of(7, 0),
        endWork = LocalTime.of(23, 0)
    ),
    Rostics(
        title = "Rostics",
        coord = Point(240, 111),
        menu = listOf("Бургер", "Картошка фри", "Наггетсы", "Кола"),
        startWork = LocalTime.of(10, 0),
        endWork = LocalTime.of(23, 0)
    ),
    Nauchka(
        title = "Научка",
        coord = Point(210, 169),
        menu = listOf("Холодный обед", "Салат", "Суп"),
        startWork = LocalTime.of(11, 0),
        endWork = LocalTime.of(18, 0)
    ),
    SirBor(
        title = "Сыр-Бор",
        coord = Point(130, 37),
        menu = listOf("Горячий обед", "Паста", "Суп", "Салат"),
        startWork = LocalTime.of(10, 0),
        endWork = LocalTime.of(20, 0)
    ),
    UkrPlace(
        title = "Укромное местечко",
        coord = Point(270, 108),
        menu = listOf("Горячий обед", "Пельмени", "Борщ", "Компот"),
        startWork = LocalTime.of(9, 0),
        endWork = LocalTime.of(21, 0)
    ),
    Gerbariy(
        title = "Гербарий",
        coord = Point(250, 60),
        menu = listOf("Деликатес", "Суши", "Роллы", "Суп"),
        startWork = LocalTime.of(11, 0),
        endWork = LocalTime.of(22, 0)
    ),
    Stol1(
        title = "Столовая №1",
        coord = Point(130, 75),
        menu = listOf("Горячий обед", "Каша", "Котлета", "Компот", "Салат"),
        startWork = LocalTime.of(8, 0),
        endWork = LocalTime.of(17, 0),
        lastOrderMinutes = 15
    ),
    CafeMinet(
        title = "Кафе Минутка",
        coord = Point(130, 101),
        menu = listOf("Томям", "Кофе", "Завтрак", "Омлет", "Бутерброд"),
        startWork = LocalTime.of(7, 0),
        endWork = LocalTime.of(20, 0)
    ),
    BurgerKing(
        title = "Burger King",
        coord = Point(200, 95),
        menu = listOf("Бургер", "Картошка фри", "Мороженое", "Кола"),
        startWork = LocalTime.of(9, 0),
        endWork = LocalTime.of(23, 30)
    ),
    PirogiDom(
        title = "Домашние пироги",
        coord = Point(160, 140),
        menu = listOf("Пироги", "Чай", "Кофе", "Выпечка"),
        startWork = LocalTime.of(8, 0),
        endWork = LocalTime.of(19, 0)
    ),
    WokMaster(
        title = "Wok Master",
        coord = Point(185, 75),
        menu = listOf("Лапша", "Рис", "Спринг-роллы", "Чай"),
        startWork = LocalTime.of(10, 30),
        endWork = LocalTime.of(22, 0)
    ),
    PizzaHut(
        title = "Pizza House",
        coord = Point(155, 55),
        menu = listOf("Пицца", "Салат", "Кола", "Десерт"),
        startWork = LocalTime.of(10, 0),
        endWork = LocalTime.of(23, 0)
    );

    fun isOpenNow(currentTime: LocalTime): Boolean {
        return currentTime.isAfter(startWork) && currentTime.isBefore(endWork)
    }

    fun minutesUntilClose(currentTime: LocalTime): Long {
        val closeAdjusted = endWork.minusMinutes(lastOrderMinutes.toLong())
        return java.time.Duration.between(currentTime, closeAdjusted).toMinutes()
    }

    fun closingPriority(currentTime: LocalTime): Double {
        val minutesLeft = minutesUntilClose(currentTime)
        return when {
            minutesLeft <= 0 -> Double.MAX_VALUE
            minutesLeft <= 30 -> 10.0
            minutesLeft <= 60 -> 5.0
            minutesLeft <= 120 -> 2.0
            else -> 1.0
        }
    }

    fun canOrder(currentTime: LocalTime): Boolean {
        return minutesUntilClose(currentTime) > 0
    }
}

enum class MealType(val displayName: String, val dishes: List<String>) {
    BREAKFAST(
        displayName = "Завтрак",
        dishes = listOf("Кофе", "Выпечка", "Круассан", "Омлет", "Завтрак", "Бутерброд", "Каша")
    ),
    LUNCH(
        displayName = "Обед",
        dishes = listOf("Горячий обед", "Суп", "Салат", "Паста", "Бургер", "Лапша", "Рис", "Пицца")
    ),
    DINNER(
        displayName = "Ужин",
        dishes = listOf("Горячий обед", "Деликатес", "Суши", "Роллы", "Пельмени", "Борщ", "Пицца")
    ),
    SNACK(
        displayName = "Перекус",
        dishes = listOf("Блины", "Выпечка", "Картошка фри", "Наггетсы", "Пироги", "Мороженое")
    ),
    DRINKS(
        displayName = "Напитки",
        dishes = listOf("Кофе", "Чай", "Капучино", "Латте", "Кола", "Компот")
    ),
    CUSTOM(
        displayName = "Свой выбор",
        dishes = emptyList()
    )
}