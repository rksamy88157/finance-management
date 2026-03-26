package com.financemanagement.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.financemanagement.data.dao.BudgetDao
import com.financemanagement.data.dao.CategoryDao
import com.financemanagement.data.dao.TransactionDao
import com.financemanagement.data.model.Budget
import com.financemanagement.data.model.Category
import com.financemanagement.data.model.Transaction
import com.financemanagement.data.model.TransactionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TransactionTypeConverter {
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}

@Database(
    entities = [Transaction::class, Category::class, Budget::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(TransactionTypeConverter::class)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        fun createCallback(scope: CoroutineScope): Callback {
            return object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    scope.launch(Dispatchers.IO) {
                        db.execSQL("""
                            INSERT INTO categories (name, type, iconName, colorHex) VALUES
                            ('Salary', 'INCOME', 'work', '#4CAF50'),
                            ('Freelance', 'INCOME', 'laptop', '#8BC34A'),
                            ('Investment', 'INCOME', 'trending_up', '#009688'),
                            ('Gift', 'INCOME', 'card_giftcard', '#00BCD4'),
                            ('Other Income', 'INCOME', 'attach_money', '#2196F3'),
                            ('Food', 'EXPENSE', 'restaurant', '#F44336'),
                            ('Transport', 'EXPENSE', 'directions_car', '#FF5722'),
                            ('Shopping', 'EXPENSE', 'shopping_cart', '#E91E63'),
                            ('Entertainment', 'EXPENSE', 'movie', '#9C27B0'),
                            ('Health', 'EXPENSE', 'local_hospital', '#F44336'),
                            ('Education', 'EXPENSE', 'school', '#3F51B5'),
                            ('Bills', 'EXPENSE', 'receipt', '#607D8B'),
                            ('Other Expense', 'EXPENSE', 'money_off', '#795548')
                        """.trimIndent())
                    }
                }
            }
        }
    }
}
