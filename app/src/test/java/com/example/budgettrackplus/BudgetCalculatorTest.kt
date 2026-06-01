package com.example.budgettrackplus

import com.example.budgettrackplus.data.entities.Budget
import com.example.budgettrackplus.data.entities.CategoryLimit
import com.example.budgettrackplus.data.entities.Expense
import com.example.budgettrackplus.utils.BudgetCalculator
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

/**
 * Unit tests for BudgetCalculator utility.
 * Tests budget progress calculations, category progress, and status thresholds.
 * Author: BudgetTrack+ Group 2
 */
class BudgetCalculatorTest {

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private fun makeExpense(amount: Double, categoryId: Long = 1L) = Expense(
        uid = "Test user",
        amount = amount,
        date = Date(),
        description = "Test expense",
        categoryId = categoryId,
        month = 4,
        year = 2026
    )

    private fun makeBudget(minGoal: Double, maxGoal: Double) = Budget(
        uid = "Test user",
        month = 4,
        year = 2026,
        minGoal = minGoal,
        maxGoal = maxGoal
    )

    // ─── calculateBudgetProgress ────────────────────────────────────────────────

    @Test
    fun `calculateBudgetProgress - GOOD status when under 75 percent`() {
        val result = BudgetCalculator.calculateBudgetProgress(
            totalSpent = 500.0,
            minimumGoal = 100.0,
            maximumGoal = 1000.0
        )
        assertEquals(BudgetCalculator.ProgressStatus.GOOD, result.status)
        assertFalse(result.isOverMaximum)
    }

    @Test
    fun `calculateBudgetProgress - WARNING status when between 75 and 100 percent`() {
        val result = BudgetCalculator.calculateBudgetProgress(
            totalSpent = 800.0,
            minimumGoal = 100.0,
            maximumGoal = 1000.0
        )
        assertEquals(BudgetCalculator.ProgressStatus.WARNING, result.status)
    }

    @Test
    fun `calculateBudgetProgress - OVER status when exceeding max goal`() {
        val result = BudgetCalculator.calculateBudgetProgress(
            totalSpent = 1200.0,
            minimumGoal = 100.0,
            maximumGoal = 1000.0
        )
        assertEquals(BudgetCalculator.ProgressStatus.OVER, result.status)
        assertTrue(result.isOverMaximum)
    }

    @Test
    fun `calculateBudgetProgress - remaining is zero when overspent`() {
        val result = BudgetCalculator.calculateBudgetProgress(
            totalSpent = 1500.0,
            minimumGoal = 0.0,
            maximumGoal = 1000.0
        )
        assertEquals(0.0, result.remainingAmount, 0.001)
    }

    @Test
    fun `calculateBudgetProgress - correct percentage calculation`() {
        val result = BudgetCalculator.calculateBudgetProgress(
            totalSpent = 250.0,
            minimumGoal = 0.0,
            maximumGoal = 1000.0
        )
        assertEquals(25f, result.percentageUsed, 0.01f)
    }

    @Test
    fun `calculateBudgetProgress - isUnderMinimum is true when below minimum goal`() {
        val result = BudgetCalculator.calculateBudgetProgress(
            totalSpent = 50.0,
            minimumGoal = 200.0,
            maximumGoal = 1000.0
        )
        assertTrue(result.isUnderMinimum)
    }

    @Test
    fun `calculateBudgetProgress - zero max goal returns zero percentage`() {
        val result = BudgetCalculator.calculateBudgetProgress(
            totalSpent = 100.0,
            minimumGoal = 0.0,
            maximumGoal = 0.0
        )
        assertEquals(0f, result.percentageUsed, 0.001f)
    }

    // ─── calculateOverallProgress ───────────────────────────────────────────────

    @Test
    fun `calculateOverallProgress - null budget returns zero progress`() {
        val expenses = listOf(makeExpense(500.0))
        val result = BudgetCalculator.calculateOverallProgress(expenses, null)
        assertEquals(0.0, result.totalBudget, 0.001)
        assertEquals(0f, result.percentageUsed, 0.001f)
    }

    @Test
    fun `calculateOverallProgress - empty expenses returns zero spent`() {
        val budget = makeBudget(100.0, 3500.0)
        val result = BudgetCalculator.calculateOverallProgress(emptyList(), budget)
        assertEquals(0.0, result.totalSpent, 0.001)
        assertEquals(BudgetCalculator.ProgressStatus.GOOD, result.status)
    }

    @Test
    fun `calculateOverallProgress - sums all expense amounts`() {
        val budget = makeBudget(0.0, 5000.0)
        val expenses = listOf(makeExpense(420.0), makeExpense(280.0), makeExpense(900.0))
        val result = BudgetCalculator.calculateOverallProgress(expenses, budget)
        assertEquals(1600.0, result.totalSpent, 0.001)
    }

    @Test
    fun `calculateOverallProgress - WARNING at 80 percent of max goal`() {
        val budget = makeBudget(0.0, 1000.0)
        val expenses = listOf(makeExpense(800.0))
        val result = BudgetCalculator.calculateOverallProgress(expenses, budget)
        assertEquals(BudgetCalculator.ProgressStatus.WARNING, result.status)
    }

    @Test
    fun `calculateOverallProgress - OVER when exceeding max goal`() {
        val budget = makeBudget(0.0, 1000.0)
        val expenses = listOf(makeExpense(1100.0))
        val result = BudgetCalculator.calculateOverallProgress(expenses, budget)
        assertEquals(BudgetCalculator.ProgressStatus.OVER, result.status)
        assertTrue(result.isOverMaximum)
    }

    // ─── calculateCategoryProgress (single category) ────────────────────────────

    @Test
    fun `calculateCategoryProgress single - not overspent when under limit`() {
        val result = BudgetCalculator.calculateCategoryProgress(spent = 300.0, limit = 500.0)
        assertFalse(result.isOverspent)
        assertEquals(200.0, result.remaining, 0.001)
    }

    @Test
    fun `calculateCategoryProgress single - overspent when over limit`() {
        val result = BudgetCalculator.calculateCategoryProgress(spent = 600.0, limit = 500.0)
        assertTrue(result.isOverspent)
        assertEquals(0.0, result.remaining, 0.001)
    }

    @Test
    fun `calculateCategoryProgress single - zero limit returns zero percentage`() {
        val result = BudgetCalculator.calculateCategoryProgress(spent = 200.0, limit = 0.0)
        assertEquals(0f, result.percentage, 0.001f)
        assertFalse(result.isOverspent)
    }

    @Test
    fun `calculateCategoryProgress single - 100 percent exactly at limit`() {
        val result = BudgetCalculator.calculateCategoryProgress(spent = 500.0, limit = 500.0)
        // The overloaded single-category method stores percentage as a 0.0–1.0 fraction
        assertEquals(1.0f, result.percentage, 0.01f)
        assertFalse(result.isOverspent) // exactly at limit is not over
    }

    // ─── calculateCategoryProgress (list) ───────────────────────────────────────

    @Test
    fun `calculateCategoryProgress list - correctly maps spending to category limits`() {
        val expenses = listOf(
            makeExpense(200.0, categoryId = 1L),
            makeExpense(100.0, categoryId = 1L),
            makeExpense(400.0, categoryId = 2L)
        )
        val limits = listOf(
            CategoryLimit(categoryId = 1L, minLimit = 0.0, maxLimit = 500.0, month = 4, year = 2026, uid = "Test user"),
            CategoryLimit(categoryId = 2L, minLimit = 0.0, maxLimit = 300.0, month = 4, year = 2026, uid = "Test user")
        )
        val result = BudgetCalculator.calculateCategoryProgress(expenses, limits)

        val cat1 = result.first { it.categoryId == 1L }
        val cat2 = result.first { it.categoryId == 2L }

        assertEquals(300.0, cat1.spent, 0.001)
        assertFalse(cat1.isOverBudget)

        assertEquals(400.0, cat2.spent, 0.001)
        assertTrue(cat2.isOverBudget)
    }

    @Test
    fun `calculateCategoryProgress list - category with no expenses has zero spent`() {
        val expenses = listOf(makeExpense(200.0, categoryId = 1L))
        val limits = listOf(
            CategoryLimit(categoryId = 2L, minLimit = 0.0, maxLimit = 300.0, month = 4, year = 2026,  uid = "Test user")
        )
        val result = BudgetCalculator.calculateCategoryProgress(expenses, limits)
        assertEquals(0.0, result.first().spent, 0.001)
    }

    // Note: getProgressColor() calls android.graphics.Color.parseColor() which is an
    // Android framework method and cannot be meaningfully tested on the JVM.
    // Color behaviour is verified through instrumented (device/emulator) tests instead.
}
