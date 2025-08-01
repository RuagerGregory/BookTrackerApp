package com.code.book.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.code.book.data.database.dao.BookDao
import com.code.book.data.database.dao.BorrowRecordDao
import com.code.book.data.database.dao.UserDao
import com.code.book.data.model.Book
import com.code.book.data.model.BorrowRecord
import com.code.book.data.model.User

@Database(
    entities = [
        User::class,
        Book::class,
        BorrowRecord::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class BookDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun bookDao(): BookDao
    abstract fun borrowRecordDao(): BorrowRecordDao
    
    companion object {
        const val DATABASE_NAME = "book_database"
        
        @Volatile
        private var INSTANCE: BookDatabase? = null
        
        fun getDatabase(context: Context): BookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BookDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
