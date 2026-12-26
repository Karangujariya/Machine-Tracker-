package com.example.utils

object GujaratiFormatter {
    private val englishToGujaratiMap = mapOf(
        '0' to '૦',
        '1' to '૧',
        '2' to '૨',
        '3' to '૩',
        '4' to '૪',
        '5' to '૫',
        '6' to '૬',
        '7' to '૭',
        '8' to '૮',
        '9' to '૯'
    )

    fun format(input: String, isGujarati: Boolean): String {
        if (!isGujarati) return input
        return input.map { char ->
            englishToGujaratiMap[char] ?: char
        }.joinToString("")
    }
}
