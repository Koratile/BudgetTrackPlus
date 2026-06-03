package com.example.budgettrackplus.data

import android.content.Context
import androidx.room.*
import com.example.budgettrackplus.data.dao.*
import com.example.budgettrackplus.data.entities.*
import com.example.budgettrackplus.utils.*

@Database(
    entities = [
        User::class,
        Category::class,
        Expense::class,
        Budget::class,
        Badge::class,
        CategoryLimit::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun badgeDao(): BadgeDao

   // abstract fun categoryLimitDao(): CategoryDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "budget_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
