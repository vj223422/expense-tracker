package com.expensetracker.app.di

import androidx.room.Room
import com.expensetracker.app.data.local.ExpenseDatabase
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.data.notification.NotificationHelper
import com.expensetracker.app.data.prefs.AppPreferences
import com.expensetracker.app.data.repository.BudgetRepository
import com.expensetracker.app.data.repository.BudgetRepositoryImpl
import com.expensetracker.app.data.repository.ExpenseRepository
import com.expensetracker.app.data.repository.ExpenseRepositoryImpl
import com.expensetracker.app.data.repository.ProfileRepository
import com.expensetracker.app.data.repository.ProfileRepositoryImpl
import com.expensetracker.app.feature.addexpense.AddExpenseViewModel
import com.expensetracker.app.feature.budgets.BudgetsViewModel
import com.expensetracker.app.data.local.dao.BillDao
import com.expensetracker.app.data.local.dao.FuelLogDao
import com.expensetracker.app.feature.dashboard.DashboardViewModel
import com.expensetracker.app.feature.profileswitcher.ProfileSwitcherViewModel
import com.expensetracker.app.feature.settings.SettingsViewModel
import com.expensetracker.app.feature.transactions.TransactionsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), ExpenseDatabase::class.java, ExpenseDatabase.DATABASE_NAME)
            .addMigrations(ExpenseDatabase.MIGRATION_1_2, ExpenseDatabase.MIGRATION_2_3, ExpenseDatabase.MIGRATION_3_4, ExpenseDatabase.MIGRATION_4_5, ExpenseDatabase.MIGRATION_5_6, ExpenseDatabase.MIGRATION_6_7, ExpenseDatabase.MIGRATION_7_8, ExpenseDatabase.MIGRATION_8_9, ExpenseDatabase.MIGRATION_9_10, ExpenseDatabase.MIGRATION_10_11, ExpenseDatabase.MIGRATION_11_12, ExpenseDatabase.MIGRATION_12_13, ExpenseDatabase.MIGRATION_13_14, ExpenseDatabase.MIGRATION_14_15)
            .fallbackToDestructiveMigrationOnDowngrade().build()
    }
    single { get<ExpenseDatabase>().expenseDao() }
    single { get<ExpenseDatabase>().budgetLimitDao() }
    single { get<ExpenseDatabase>().profileDao() }
    single { get<ExpenseDatabase>().billDao() }
    // Keep the legacy DAO registered: ExpenseRepository still uses it to clean up old fuel-linked records.
    single<FuelLogDao> { get<ExpenseDatabase>().fuelLogDao() }
}
val dataModule = module {
    single { AppPreferences(androidContext()) }
    single { NotificationHelper(androidContext()) }
    single<ExpenseRepository> { ExpenseRepositoryImpl(get(), get(), get(), get(), get(), get()) }
    single<BudgetRepository> { BudgetRepositoryImpl(get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(get(), get()) }
}
val viewModelModule = module {
    viewModel { DashboardViewModel(get(), get(), get(), get(), get()) }
    viewModel { BillsViewModel(get(), get(), get()) }
    viewModel { TransactionsViewModel(get(), get(), get(), get()) }
    viewModel { (expenseId: Long?, initialIncome: Boolean) -> AddExpenseViewModel(get(), get(), expenseId, initialIncome) }
    viewModel { BudgetsViewModel(get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { ProfileSwitcherViewModel(get()) }
}
val appModules = listOf(databaseModule, dataModule, viewModelModule)
