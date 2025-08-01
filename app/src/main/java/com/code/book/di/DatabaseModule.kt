package com.code.book.di

import android.content.Context
import androidx.room.Room
import com.code.book.data.database.BookDatabase
import com.code.book.data.database.dao.BookDao
import com.code.book.data.database.dao.BorrowRecordDao
import com.code.book.data.database.dao.UserDao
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
    fun provideBookDatabase(@ApplicationContext context: Context): BookDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            BookDatabase::class.java,
            BookDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    fun provideUserDao(database: BookDatabase): UserDao = database.userDao()
    
    @Provides
    fun provideBookDao(database: BookDatabase): BookDao = database.bookDao()
    
    @Provides
    fun provideBorrowRecordDao(database: BookDatabase): BorrowRecordDao = database.borrowRecordDao()
}
