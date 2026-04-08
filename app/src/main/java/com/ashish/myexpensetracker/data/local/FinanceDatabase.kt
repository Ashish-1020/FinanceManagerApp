package com.ashish.myexpensetracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ashish.myexpensetracker.data.local.dao.TransactionDao
import com.ashish.myexpensetracker.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}
