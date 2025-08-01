package com.code.book.di

import com.code.book.data.repository.BookRepository
import com.code.book.data.repository.BookRepositoryImpl
import com.code.book.data.repository.BorrowRepository
import com.code.book.data.repository.BorrowRepositoryImpl
import com.code.book.data.repository.UserRepository
import com.code.book.data.repository.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository
    
    @Binds
    @Singleton
    abstract fun bindBookRepository(
        bookRepositoryImpl: BookRepositoryImpl
    ): BookRepository
    
    @Binds
    @Singleton
    abstract fun bindBorrowRepository(
        borrowRepositoryImpl: BorrowRepositoryImpl
    ): BorrowRepository
}
