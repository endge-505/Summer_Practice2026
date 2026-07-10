package com.example.homework

fun analyzeIntList(input: List<Int>): String {
    if(input.isEmpty()){
        println("Список пустой.")

    }

    val min_numb = input.min()
    val max_numb = input.max()
    val sum_numb = input.sum()
    var cht_numb = 0
    var necht_numb = 0

    for (number in input) {
        if (number % 2 == 0) {
            cht_numb++
        } else {
            necht_numb++
        }
    }
    return buildString {
        appendLine("Минимальное: $min_numb")
        appendLine("Максимальное: $max_numb")
        appendLine("Сумма: $sum_numb")
        appendLine("Четных: $cht_numb")
        appendLine("Нечетных: $necht_numb")
    }
}