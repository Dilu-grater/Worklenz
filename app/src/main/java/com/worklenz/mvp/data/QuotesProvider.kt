package com.worklenz.mvp.data

import kotlin.random.Random

object QuotesProvider {
    // Placeholder in MVP; can be swapped with 500+ local quotes dataset in Phase 2.
    private val quotes = listOf(
        "Small progress is still progress.",
        "Discipline is choosing what you want most.",
        "Done is better than perfect.",
        "Focus on the next right action.",
        "Your future is built by today's effort."
    )

    fun dailyQuote(seed: Int = java.time.LocalDate.now().dayOfYear): String {
        return quotes[Random(seed).nextInt(quotes.size)]
    }
}
