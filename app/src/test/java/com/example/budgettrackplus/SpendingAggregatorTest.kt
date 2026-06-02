package com.example.budgettrackplus

import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.data.entities.Expense
import com.example.budgettrackplus.utils.SpendingAggregator
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

/**
 * Unit tests for SpendingAggregator.
 * Tests category spending aggregation, top category lookup, and total calculation.
 * Author: BudgetTrack+ Group 2
 */
class SpendingAggregatorTest {

    // ─── Helpers ─────────────────────────────────────────────────────────────────

    private fun makeCategory(uid: String, id: Long, name: String, color: String = "#1A6B5A") =
        Category(uid = uid, id = id, name = name, color = color)

    private fun makeExpense(amount: Double, categoryId: Long) = Expense(
        uid = "Test user",
        amount = amount,
        date = Date(),
        description = "Test",
        categoryId = categoryId,
        month = 4,
        year = 2026
    )

    // ─── aggregateByCategory ─────────────────────────────────────────────────────

    @Test
    fun `aggregateByCategory - sums expenses per category correctly`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Groceries"),
            makeCategory("test_uid", 2L, "Transport")
        )

        val expenses = listOf(
            makeExpense(200.0, 1L),
            makeExpense(220.0, 1L),
            makeExpense(42.5, 2L)
        )

        val result = SpendingAggregator.aggregateByCategory(expenses, categories)

        val groceries = result.first { it.categoryName == "Groceries" }
        val transport = result.first { it.categoryName == "Transport" }

        assertEquals(420.0, groceries.totalSpent, 0.001)
        assertEquals(42.5, transport.totalSpent, 0.001)
    }

    @Test
    fun `aggregateByCategory - empty expenses returns empty list`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Groceries")
        )
        val result = SpendingAggregator.aggregateByCategory(emptyList(), categories)
        assertTrue("Expected empty result for zero expenses", result.isEmpty())
    }

    @Test
    fun `aggregateByCategory - empty categories returns empty list`() {
        val expenses = listOf(makeExpense(100.0, 1L))
        val result = SpendingAggregator.aggregateByCategory(expenses, emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `aggregateByCategory - category with no expenses is excluded from result`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Groceries"),
            makeCategory("test_uid", 2L, "Unused Category")
        )

        val expenses = listOf(makeExpense(300.0, 1L))
        val result = SpendingAggregator.aggregateByCategory(expenses, categories)

        assertFalse(result.any { it.categoryName == "Unused Category" })
    }

    @Test
    fun `aggregateByCategory - percentages sum to approximately 100`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "A"),
            makeCategory("test_uid", 2L, "B")
        )

        val expenses = listOf(
            makeExpense(300.0, 1L),
            makeExpense(700.0, 2L)
        )

        val result = SpendingAggregator.aggregateByCategory(expenses, categories)
        val totalPct = result.sumOf { it.percentageOfTotal.toDouble() }

        assertEquals(100.0, totalPct, 0.5)
    }

    @Test
    fun `aggregateByCategory - result is sorted by totalSpent descending`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Small"),
            makeCategory("test_uid", 2L, "Big"),
            makeCategory("test_uid", 3L, "Medium")
        )

        val expenses = listOf(
            makeExpense(100.0, 1L),
            makeExpense(900.0, 2L),
            makeExpense(400.0, 3L)
        )

        val result = SpendingAggregator.aggregateByCategory(expenses, categories)

        assertEquals("Big", result[0].categoryName)
        assertEquals("Medium", result[1].categoryName)
        assertEquals("Small", result[2].categoryName)
    }

    @Test
    fun `aggregateByCategory - isOverspent is true when spending exceeds limit`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Dining")
        )

        val expenses = listOf(makeExpense(400.0, 1L))
        val limits = mapOf(1L to 300.0)

        val result = SpendingAggregator.aggregateByCategory(expenses, categories, limits)

        assertTrue(result.first().isOverspent)
    }

    @Test
    fun `aggregateByCategory - isOverspent is false when within limit`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Shopping")
        )

        val expenses = listOf(makeExpense(95.0, 1L))
        val limits = mapOf(1L to 200.0)

        val result = SpendingAggregator.aggregateByCategory(expenses, categories, limits)

        assertFalse(result.first().isOverspent)
    }

    @Test
    fun `aggregateByCategory - no limit means isOverspent is false`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Utilities")
        )

        val expenses = listOf(makeExpense(124.78, 1L))
        val result = SpendingAggregator.aggregateByCategory(expenses, categories)

        assertFalse(result.first().isOverspent)
    }

    // ─── getTopSpendingCategory ──────────────────────────────────────────────────

    @Test
    fun `getTopSpendingCategory - returns category with highest spending`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "Groceries"),
            makeCategory("test_uid", 2L, "Housing")
        )

        val expenses = listOf(
            makeExpense(420.0, 1L),
            makeExpense(900.0, 2L)
        )

        val spending = SpendingAggregator.aggregateByCategory(expenses, categories)
        val top = SpendingAggregator.getTopSpendingCategory(spending)

        assertNotNull(top)
        assertEquals("Housing", top!!.categoryName)
    }

    @Test
    fun `getTopSpendingCategory - returns null for empty list`() {
        val top = SpendingAggregator.getTopSpendingCategory(emptyList())
        assertNull(top)
    }

    // ─── getTotalSpent ───────────────────────────────────────────────────────────

    @Test
    fun `getTotalSpent - sums all category spending`() {
        val categories = listOf(
            makeCategory("test_uid", 1L, "A"),
            makeCategory("test_uid", 2L, "B")
        )

        val expenses = listOf(
            makeExpense(300.0, 1L),
            makeExpense(200.0, 2L)
        )

        val spending = SpendingAggregator.aggregateByCategory(expenses, categories)

        assertEquals(500.0, SpendingAggregator.getTotalSpent(spending), 0.001)
    }

    @Test
    fun `getTotalSpent - returns zero for empty list`() {
        assertEquals(0.0, SpendingAggregator.getTotalSpent(emptyList()), 0.001)
    }
}
