package com.ashish.myexpensetracker.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ashish.myexpensetracker.data.local.FinanceDatabase
import com.ashish.myexpensetracker.data.local.dao.TransactionDao
import com.ashish.myexpensetracker.data.repository.TransactionRepositoryImpl
import com.ashish.myexpensetracker.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FinanceDatabase =
        Room.databaseBuilder(context, FinanceDatabase::class.java, "finance_db")
            .addCallback(object : RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    seedDummyTransactionsForPreviousMonths(db)
                }
            })
            .fallbackToDestructiveMigration()
            .build()

    private fun seedDummyTransactionsForPreviousMonths(db: SupportSQLiteDatabase) {
        val year = LocalDate.now().year
        val monthPrefixes = listOf(
            String.format("%04d-01", year),
            String.format("%04d-02", year),
            String.format("%04d-03", year)
        )

        monthPrefixes.forEach { prefix ->
            val hasMonthData = db.query(
                "SELECT COUNT(*) FROM transactions WHERE date LIKE '$prefix%'"
            ).use {
                it.moveToFirst() && it.getInt(0) > 0
            }

            if (!hasMonthData) {
                insertDummyMonth(db, prefix)
            }
        }
    }

    private fun insertDummyMonth(db: SupportSQLiteDatabase, monthPrefix: String) {
        when {
            monthPrefix.endsWith("-01") -> db.execSQL(
                """
                INSERT INTO transactions (title, amount, type, category, date, note) VALUES
                ('Salary Credit', 50000.0, 'INCOME', 'SALARY', '${monthPrefix}-02', 'Monthly salary'),
                ('Groceries', 4200.0, 'EXPENSE', 'FOOD', '${monthPrefix}-05', 'Supermarket shopping'),
                ('Cab Rides', 1600.0, 'EXPENSE', 'TRANSPORT', '${monthPrefix}-11', 'Office commute'),
                ('Movie Night', 900.0, 'EXPENSE', 'ENTERTAINMENT', '${monthPrefix}-20', 'Weekend outing')
                """.trimIndent()
            )

            monthPrefix.endsWith("-02") -> db.execSQL(
                """
                INSERT INTO transactions (title, amount, type, category, date, note) VALUES
                ('Salary Credit', 50000.0, 'INCOME', 'SALARY', '${monthPrefix}-01', 'Monthly salary'),
                ('Electricity Bill', 2400.0, 'EXPENSE', 'UTILITIES', '${monthPrefix}-06', 'Power bill'),
                ('Dining Out', 1900.0, 'EXPENSE', 'FOOD', '${monthPrefix}-14', 'Valentine dinner'),
                ('Online Shopping', 3600.0, 'EXPENSE', 'SHOPPING', '${monthPrefix}-22', 'Clothes and accessories')
                """.trimIndent()
            )

            monthPrefix.endsWith("-03") -> db.execSQL(
                """
                INSERT INTO transactions (title, amount, type, category, date, note) VALUES
                ('Salary Credit', 52000.0, 'INCOME', 'SALARY', '${monthPrefix}-01', 'Monthly salary + bonus'),
                ('Flight Tickets', 7800.0, 'EXPENSE', 'TRAVEL', '${monthPrefix}-07', 'Spring trip'),
                ('Medicine', 1200.0, 'EXPENSE', 'HEALTH', '${monthPrefix}-12', 'Pharmacy purchase'),
                ('Course Fee', 3000.0, 'EXPENSE', 'EDUCATION', '${monthPrefix}-18', 'Online course')
                """.trimIndent()
            )
        }
    }

    @Provides
    fun provideTransactionDao(db: FinanceDatabase): TransactionDao = db.transactionDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository
}
