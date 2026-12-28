package com.cleary.app.srs

import java.util.concurrent.TimeUnit

/** Grades a user can give during a review — same idea as Anki's four buttons. */
enum class Grade(val label: String, val quality: Int) {
    AGAIN("Again", 0),
    HARD("Hard", 3),
    GOOD("Good", 4),
    EASY("Easy", 5)
}

/** The scheduling fields every reviewable item (Card, Question) carries. */
data class SchedulingState(
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int
)

data class Sm2Result(
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val dueAt: Long,
    val lastReviewedAt: Long
)

/**
 * SM-2 spaced-repetition scheduler — the same algorithm family Anki is built on.
 * Works on a generic SchedulingState so both flashcards and quiz questions share it.
 */
object Sm2 {

    private const val MIN_EASE = 1.3

    fun schedule(state: SchedulingState, grade: Grade, now: Long = System.currentTimeMillis()): Sm2Result {
        val quality = grade.quality

        if (quality < 3) {
            // Failed recall: reset repetitions, review again soon (10 minutes).
            return Sm2Result(
                easeFactor = adjustEase(state.easeFactor, quality),
                intervalDays = 0,
                repetitions = 0,
                dueAt = now + TimeUnit.MINUTES.toMillis(10),
                lastReviewedAt = now
            )
        }

        val newEase = adjustEase(state.easeFactor, quality)
        val newRepetitions = state.repetitions + 1

        val newInterval = when (newRepetitions) {
            1 -> 1
            2 -> 6
            else -> Math.round(state.intervalDays * newEase).toInt().coerceAtLeast(1)
        }

        return Sm2Result(
            easeFactor = newEase,
            intervalDays = newInterval,
            repetitions = newRepetitions,
            dueAt = now + TimeUnit.DAYS.toMillis(newInterval.toLong()),
            lastReviewedAt = now
        )
    }

    /** Convenience for quiz questions: correct -> GOOD, incorrect -> AGAIN. */
    fun gradeForCorrectness(isCorrect: Boolean): Grade = if (isCorrect) Grade.GOOD else Grade.AGAIN

    private fun adjustEase(currentEase: Double, quality: Int): Double {
        val delta = 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
        return (currentEase + delta).coerceAtLeast(MIN_EASE)
    }
}
