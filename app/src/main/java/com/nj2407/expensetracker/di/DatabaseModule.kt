package com.nj2407.expensetracker.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.firestore.FirebaseFirestore
import com.nj2407.expensetracker.data.local.dao.ExpenseDao
import com.nj2407.expensetracker.data.local.database.ExpenseDatabase
import com.nj2407.expensetracker.data.remote.firebase.FirestoreService
import com.nj2407.expensetracker.data.repository.ExpenseRepositoryImpl
import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideExpenseDatabase(
        @ApplicationContext context: Context
    ): ExpenseDatabase {
        return Room.databaseBuilder(
            context,
            ExpenseDatabase::class.java,
            "expense_database"
        ).build()
    }

    @Provides
    fun provideExpenseDao(database: ExpenseDatabase): ExpenseDao {
        return database.expenseDao()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirestoreService(firestore: FirebaseFirestore): FirestoreService = 
        FirestoreService(firestore)

    @Provides
    @Singleton
    fun provideExpenseRepository(
        expenseDao: ExpenseDao,
        firestoreService: FirestoreService
    ): ExpenseRepository {
        return ExpenseRepositoryImpl(expenseDao, firestoreService)
    }
}
