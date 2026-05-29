package com.example.budgettrackplus

import com.example.budgettrackplus.utils.CurrencyUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for CurrencyUtils.
 * Tests formatting, parsing, and edge cases for ZAR currency handling.
 * Author: BudgetTrack+ Group 2
 */
class CurrencyUtilsTest {

    // ─── formatWithoutSymbol ─────────────────────────────────────────────────────

    @Test
    fun `formatWithoutSymbol - formats to two decimal places`() {
        val result = CurrencyUtils.formatWithoutSymbol(1234.5)
        assertEquals("1234.50", result)
    }

    @Test
    fun `formatWithoutSymbol - zero amount`() {
        val result = CurrencyUtils.formatWithoutSymbol(0.0)
        assertEquals("0.00", result)
    }

    @Test
    fun `formatWithoutSymbol - rounds to 2 decimal places`() {
        val result = CurrencyUtils.formatWithoutSymbol(99.999)
        assertEquals("100.00", result)
    }

    @Test
    fun `formatWithoutSymbol - large amount`() {
        val result = CurrencyUtils.formatWithoutSymbol(10000.0)
        assertEquals("10000.00", result)
    }

    // ─── parse ───────────────────────────────────────────────────────────────────

    @Test
    fun `parse - strips R symbol and returns double`() {
        val result = CurrencyUtils.parse("R420.00")
        assertNotNull(result)
        assertEquals(420.0, result!!, 0.001)
    }

    @Test
    fun `parse - handles plain number string`() {
        val result = CurrencyUtils.parse("87.62")
        assertNotNull(result)
        assertEquals(87.62, result!!, 0.001)
    }

    @Test
    fun `parse - returns null for non-numeric string`() {
        val result = CurrencyUtils.parse("abc")
        assertNull(result)
    }

    @Test
    fun `parse - handles whitespace`() {
        val result = CurrencyUtils.parse("  500.00  ")
        assertNotNull(result)
        assertEquals(500.0, result!!, 0.001)
    }

    @Test
    fun `parse - handles empty string`() {
        val result = CurrencyUtils.parse("")
        assertNull(result)
    }

    @Test
    fun `parse - strips commas from formatted amounts`() {
        val result = CurrencyUtils.parse("R1,330.00")
        assertNotNull(result)
        assertEquals(1330.0, result!!, 0.001)
    }

    @Test
    fun `parse - handles zero`() {
        val result = CurrencyUtils.parse("R0.00")
        assertNotNull(result)
        assertEquals(0.0, result!!, 0.001)
    }

    // ─── format ──────────────────────────────────────────────────────────────────

    @Test
    fun `format - output contains R symbol`() {
        val result = CurrencyUtils.format(500.0)
        assertTrue("Expected R symbol in: $result", result.contains("R"))
    }

    @Test
    fun `format - output contains decimal part`() {
        val result = CurrencyUtils.format(100.0)
        assertTrue("Expected decimal in: $result", result.contains(".") || result.contains(","))
    }
}
