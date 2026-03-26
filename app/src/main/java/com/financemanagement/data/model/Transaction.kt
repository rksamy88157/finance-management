package com.financemanagement.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val date: Long = System.currentTimeMillis(),
    val note: String = ""
)

enum class TransactionType { INCOME, EXPENSE }
