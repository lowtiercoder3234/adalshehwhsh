package com.ankiklon.app.srs

import com.ankiklon.app.data.Card
import java.util.concurrent.TimeUnit

/**
 * Grades a user can give a card during review — same four buttons Anki uses.
 */
enum class Grade(val label: String, val quality: Int) {
    AGAIN("Lagi", 0),
    HARD("Sulit", 3),
    GOOD("Bagus", 4),
    EASY("Mudah", 5)
}

/**
 * SM-2 spaced-repetition scheduler (the same algorithm family Anki is built on).
 * Given a card's current state and a review grade, returns the card's next state:
 * new interval (days), updated ease factor, repetition count, and the next due time.
 */
object Sm2 {

    private const val MIN_EASE = 1.3

    fun schedule(card: Card, grade: Grade, now: Long = System.currentTimeMillis()): Card {
        val quality = grade.quality

        if (quality < 3) {
            // Failed recall: reset repetitions, review again soon (10 minutes).
            return card.copy(
                repetitions = 0,
                intervalDays = 0,
                easeFactor = adjustEase(card.easeFactor, quality),
                dueAt = now + TimeUnit.MINUTES.toMillis(10),
                lastReviewedAt = now
            )
        }

        val newEase = adjustEase(card.easeFactor, quality)
        val newRepetitions = card.repetitions + 1

        val newInterval = when (newRepetitions) {
            1 -> 1
            2 -> 6
            else -> Math.round(card.intervalDays * newEase).toInt().coerceAtLeast(1)
        }

        return card.copy(
            repetitions = newRepetitions,
            intervalDays = newInterval,
            easeFactor = newEase,
            dueAt = now + TimeUnit.DAYS.toMillis(newInterval.toLong()),
            lastReviewedAt = now
        )
    }

    private fun adjustEase(currentEase: Double, quality: Int): Double {
        val delta = 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
        return (currentEase + delta).coerceAtLeast(MIN_EASE)
    }
}
