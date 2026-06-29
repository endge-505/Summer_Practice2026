package com.example.homework

import kotlin.text.iterator

fun main() {
    checkPasswordStrength("someTestPassword")
}

fun checkPasswordStrength(password: String) {
    var noconditions = 0

    if (password.length >= 8) {
        noconditions++
    }

    var hasDigit = false
    for (char in password) {
        if (char.isDigit()) {
            hasDigit = true
            break
        }
    }
    if (hasDigit) {
        noconditions++
    }

    var upperCase = false
    for (char in password) {
        if (char.isUpperCase()) {
            upperCase = true
            break
        }
    }
    if (upperCase) {
        noconditions++
    }

    var lowerCase = false
    for (char in password) {
        if (char.isLowerCase()) {
            lowerCase = true
            break
        }
    }
    if (lowerCase) {
        noconditions++
    }

    var specialSimb = false
    for (char in password) {
        if (!char.isLetterOrDigit()) {
            specialSimb = true
            break
        }
    }
    if (specialSimb) {
        noconditions++
    }

    val strength: String
    return when (noconditions) {
        5 -> strength = "надежный"
        4 -> strength = "хороший"
        2, 3 -> strength = "средний"
        else -> strength = "ненадежный"
    }
}