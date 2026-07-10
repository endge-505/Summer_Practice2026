package com.example.homework_29_06

fun main(){
    analyzeIntList(listOf(67, -14, 22, -8, -15))
}

fun analyzeIntList(input: List<Int>){
    if(input.isEmpty()){
        println("Список пустой.")
        return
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
    println("Минимальное: $min_numb")
    println("Максимальное: $max_numb")
    println("Сумма: $sum_numb")
    println("Четных: $cht_numb")
    println("Нечетных: $necht_numb")
}