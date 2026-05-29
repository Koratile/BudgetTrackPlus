package com.example.budgettrackplus

import com.example.budgettrackplus.utils.DateUtils
import org.junit.Assert.*
import org.junit.Test
import java.util.*

/**
 * Unit tests for DateUtils.
 * Tests date formatting, budget cycle calculation, and month/year helpers.
 * Author: BudgetTrack+ Group 2
 */
class DateUtilsTest {

    // ─── getCurrentMonth / getCurrentYear ────────────────────────────────────────

    @Test
    fun `getCurrentMonth - returns value between 1 and 12`() {
        val month = DateUtils.getCurrentMonth()
        assertTrue("Month should be 1-12, was $month", month in 1..12)
    }

    @Test
    fun `getCurrentYear - returns a plausible year`() {
        val year = DateUtils.getCurrentYear()
        assertTrue("Year should be >= 2020, was $year", year >= 2020)
    }

    @Test
    fun `getCurrentMonth - matches system calendar`() {
        val expected = Calendar.getInstance().get(Calendar.MONTH) + 1
        assertEquals(expected, DateUtils.getCurrentMonth())
    }

    // ─── formatDate ──────────────────────────────────────────────────────────────

    @Test
    fun `formatDate - returns non-empty string`() {
        val result = DateUtils.formatDate(System.currentTimeMillis())
        assertTrue(result.isNotBlank())
    }

    @Test
    fun `formatDate - output matches dd MMM yyyy pattern`() {
        val result = DateUtils.formatDate(System.currentTimeMillis())
        assertTrue("Expected 'dd MMM yyyy' format, got: $result",
            result.matches(Regex("\\d{2} [A-Za-z]{3} \\d{4}")))
    }

    @Test
    fun `formatDate - formats a known timestamp correctly`() {
        // 1st January 2026 midnight UTC
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(2026, Calendar.JANUARY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val result = DateUtils.formatDate(cal.timeInMillis)
        assertTrue("Expected to contain 'Jan 2026', got: $result",
            result.contains("Jan") && result.contains("2026"))
    }

    // ─── getBudgetCycleDates ─────────────────────────────────────────────────────

    @Test
    fun `getBudgetCycleDates - start is before end`() {
        val (start, end) = DateUtils.getBudgetCycleDates(25)
        assertTrue("Start $start should be before end $end", start < end)
    }

    @Test
    fun `getBudgetCycleDates - range spans at most 31 days`() {
        val (start, end) = DateUtils.getBudgetCycleDates(1)
        val diffDays = (end - start) / (1000 * 60 * 60 * 24)
        assertTrue("Cycle should be at most 31 days, was $diffDays", diffDays <= 31)
    }

    @Test
    fun `getBudgetCycleDates - start time is midnight`() {
        val (start, _) = DateUtils.getBudgetCycleDates(15)
        val cal = Calendar.getInstance().apply { timeInMillis = start }
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
    }

    @Test
    fun `getBudgetCycleDates - end time is 23-59`() {
        val (_, end) = DateUtils.getBudgetCycleDates(15)
        val cal = Calendar.getInstance().apply { timeInMillis = end }
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, cal.get(Calendar.MINUTE))
    }

    // ─── getMonthYearString ───────────────────────────────────────────────────────

    @Test
    fun `getMonthYearString - contains year`() {
        val result = DateUtils.getMonthYearString(4, 2026)
        assertTrue("Expected year 2026 in: $result", result.contains("2026"))
    }

    @Test
    fun `getMonthYearString - April 2026 contains April`() {
        val result = DateUtils.getMonthYearString(4, 2026)
        assertTrue("Expected 'April' in: $result", result.contains("April"))
    }

    @Test
    fun `getMonthYearString - January 2026 contains January`() {
        val result = DateUtils.getMonthYearString(1, 2026)
        assertTrue("Expected 'January' in: $result", result.contains("January"))
    }
}
