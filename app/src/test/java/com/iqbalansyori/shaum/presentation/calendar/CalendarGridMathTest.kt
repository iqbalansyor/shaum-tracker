package com.iqbalansyori.shaum.presentation.calendar

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

/**
 * Regression coverage for [buildDayCells]'s pure date math — the exact
 * function where `LocalDate.minus(LocalDate).days` once silently returned 0
 * across a month boundary (that API yields a calendar-unit `DatePeriod`, not
 * a total day count) and rendered zero day cells. These tests would have
 * caught that bug at the leading-blank / day-count level, without needing a
 * device screenshot.
 */
class CalendarGridMathTest {

    private val anyDate = LocalDate(2000, 1, 1)

    private fun leadingBlanks(year: Int, month: Int): Int =
        buildDayCells(year, month, anyDate, emptyMap()).takeWhile { it == DayCell.Blank }.size

    private fun dayCellCount(year: Int, month: Int): Int =
        buildDayCells(year, month, anyDate, emptyMap()).count { it is DayCell.Day }

    // --- Leading blanks: one real (year, month) per weekday the 1st can land on ---

    @Test
    fun month_starting_on_sunday_has_zero_leading_blanks() {
        // 2026-03-01 is a Sunday.
        assertThat(leadingBlanks(2026, 3)).isEqualTo(0)
    }

    @Test
    fun month_starting_on_monday_has_one_leading_blank() {
        // 2026-06-01 is a Monday.
        assertThat(leadingBlanks(2026, 6)).isEqualTo(1)
    }

    @Test
    fun month_starting_on_tuesday_has_two_leading_blanks() {
        // 2026-09-01 is a Tuesday.
        assertThat(leadingBlanks(2026, 9)).isEqualTo(2)
    }

    @Test
    fun month_starting_on_wednesday_has_three_leading_blanks() {
        // 2026-04-01 is a Wednesday.
        assertThat(leadingBlanks(2026, 4)).isEqualTo(3)
    }

    @Test
    fun month_starting_on_thursday_has_four_leading_blanks() {
        // 2026-01-01 is a Thursday.
        assertThat(leadingBlanks(2026, 1)).isEqualTo(4)
    }

    @Test
    fun month_starting_on_friday_has_five_leading_blanks() {
        // 2026-05-01 is a Friday.
        assertThat(leadingBlanks(2026, 5)).isEqualTo(5)
    }

    @Test
    fun month_starting_on_saturday_has_six_leading_blanks() {
        // 2026-08-01 is a Saturday.
        assertThat(leadingBlanks(2026, 8)).isEqualTo(6)
    }

    // --- Total day-cell count matches the month's real length ---

    @Test
    fun thirty_one_day_month_produces_31_day_cells() {
        assertThat(dayCellCount(2026, 3)).isEqualTo(31)
    }

    @Test
    fun february_in_a_non_leap_year_produces_28_day_cells() {
        assertThat(dayCellCount(2026, 2)).isEqualTo(28)
    }

    @Test
    fun february_in_a_leap_year_produces_29_day_cells() {
        assertThat(dayCellCount(2024, 2)).isEqualTo(29)
    }

    // --- December -> January boundary: the exact class of bug that was fixed ---

    @Test
    fun december_computes_31_days_across_the_year_boundary() {
        val cells = buildDayCells(2025, 12, anyDate, emptyMap())
        val days = cells.filterIsInstance<DayCell.Day>()
        assertThat(days).hasSize(31)
        assertThat(days.last().date).isEqualTo(LocalDate(2025, 12, 31))
    }
}
