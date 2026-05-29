package com.example.budgettrackplus

import com.example.budgettrackplus.utils.PeriodFilter
import org.junit.Assert.*
import org.junit.Test
import java.util.*

/**
 * Unit tests for PeriodFilter.
 * Tests that date range calculations are correct for each period option.
 * Author: BudgetTrack+ Group 2
 */
class PeriodFilterTest {

    // ─── TODAY ───────────────────────────────────────────────────────────────────

    @Test
    fun `getDateRange TODAY - start is beginning of today`() {
        val (start, end) = PeriodFilter.getDateRange(PeriodFilter.Period.TODAY)
        val calendar = Calendar.getInstance().apply { time = start }
        assertEquals(0, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, calendar.get(Calendar.MINUTE))
        assertEquals(0, calendar.get(Calendar.SECOND))
    }

    @Test
    fun `getDateRange TODAY - end is not before start`() {
        val (start, end) = PeriodFilter.getDateRange(PeriodFilter.Period.TODAY)
        assertFalse("End should not be before start", end.before(start))
    }

    @Test
    fun `getDateRange TODAY - start and end are the same calendar day`() {
        val (start, end) = PeriodFilter.getDateRange(PeriodFilter.Period.TODAY)
        val calStart = Calendar.getInstance().apply { time = start }
        val calEnd = Calendar.getInstance().apply { time = end }
        assertEquals(calStart.get(Calendar.DAY_OF_YEAR), calEnd.get(Calendar.DAY_OF_YEAR))
    }

    // ─── THIS_WEEK ───────────────────────────────────────────────────────────────

    @Test
    fun `getDateRange THIS_WEEK - start is within 7 days of end`() {
        val (start, end) = PeriodFilter.getDateRange(PeriodFilter.Period.THIS_WEEK)
        val diffMs = end.time - start.time
        val diffDays = diffMs / (1000 * 60 * 60 * 24)
        assertTrue("Week range should be at most 7 days, was $diffDays", diffDays <= 7)
    }

    @Test
    fun `getDateRange THIS_WEEK - end is not before start`() {
        val (start, end) = PeriodFilter.getDateRange(PeriodFilter.Period.THIS_WEEK)
        assertFalse(end.before(start))
    }

    // ─── THIS_MONTH ──────────────────────────────────────────────────────────────

    @Test
    fun `getDateRange THIS_MONTH - start is day 1 of current month`() {
        val (start, _) = PeriodFilter.getDateRange(PeriodFilter.Period.THIS_MONTH)
        val cal = Calendar.getInstance().apply { time = start }
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `getDateRange THIS_MONTH - start is in the same month as today`() {
        val today = Calendar.getInstance()
        val (start, _) = PeriodFilter.getDateRange(PeriodFilter.Period.THIS_MONTH)
        val calStart = Calendar.getInstance().apply { time = start }
        assertEquals(today.get(Calendar.MONTH), calStart.get(Calendar.MONTH))
        assertEquals(today.get(Calendar.YEAR), calStart.get(Calendar.YEAR))
    }

    // ─── LAST_30_DAYS ────────────────────────────────────────────────────────────

    @Test
    fun `getDateRange LAST_30_DAYS - range is approximately 30 days`() {
        val (start, end) = PeriodFilter.getDateRange(PeriodFilter.Period.LAST_30_DAYS)
        val diffDays = (end.time - start.time) / (1000 * 60 * 60 * 24)
        assertTrue("30-day range should be ~30 days, was $diffDays", diffDays in 29..31)
    }

    @Test
    fun `getDateRange LAST_30_DAYS - end is not before start`() {
        val (start, end) = PeriodFilter.getDateRange(PeriodFilter.Period.LAST_30_DAYS)
        assertFalse(end.before(start))
    }

    // ─── CUSTOM ──────────────────────────────────────────────────────────────────

    @Test
    fun `getDateRange CUSTOM - uses provided custom start date`() {
        val customStart = Date(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L) // 7 days ago
        val (start, _) = PeriodFilter.getDateRange(PeriodFilter.Period.CUSTOM, customStart = customStart)
        assertEquals(customStart.time, start.time)
    }

    @Test
    fun `getDateRange CUSTOM - falls back to current date when customStart is null`() {
        val before = Date()
        val (start, _) = PeriodFilter.getDateRange(PeriodFilter.Period.CUSTOM, customStart = null)
        val after = Date()
        // start should be between before and after
        assertFalse(start.before(Date(before.time - 1000)))
        assertFalse(start.after(Date(after.time + 1000)))
    }

    // ─── formatDate ──────────────────────────────────────────────────────────────

    @Test
    fun `formatDate - returns non-empty string`() {
        val result = PeriodFilter.formatDate(Date())
        assertTrue(result.isNotBlank())
    }

    @Test
    fun `formatDate - output matches expected format dd MMM yyyy`() {
        // Verify the string has the general shape: digits, space, letters, space, 4 digits
        val result = PeriodFilter.formatDate(Date())
        assertTrue("Expected format 'dd MMM yyyy', got: $result",
            result.matches(Regex("\\d{2} [A-Za-z]{3} \\d{4}")))
    }
}
