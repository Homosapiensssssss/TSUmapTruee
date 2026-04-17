package com.example.tsumap

import android.graphics.Point

enum class Places (
    val title: String,
    val coord: Point,
) {
    Prim("Домик", Point(150, 250)),
    Prim2("Сооружение", Point(200, 200)),
    Prim3("Деревянная Арка", Point(134,150 )),
    Prim4("Часы", Point(120, 180)),
    Prim5("Памятник Сергеевской и Крылову", Point(110, 210)),
    Prim6("Срезы Деревьев", Point(160, 220)),
    Prim7("Шахматы", Point(205,150)),
    Prim8("Памятная доска Колпакову", Point(52,100)),
    Prim9("Беличье кафе", Point(180, 100)),
    Prim10("Нет сети", Point(100,80))



}
