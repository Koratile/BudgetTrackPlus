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
        CategoryLimit::class,
        Badge::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun categoryLimitDao(): CategoryLimitDao
    abstract fun badgeDao(): BadgeDao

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
