package com.code.book.data.repository

import com.code.book.data.database.dao.UserDao
import com.code.book.data.model.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface UserRepository {
    fun getAllUsers(): Flow<List<User>>
    fun getAdminUsers(): Flow<List<User>>
    fun getRegularUsers(): Flow<List<User>>
    suspend fun getUserById(userId: String): User?
    suspend fun getUserByEmail(email: String): User?
    suspend fun insertUser(user: User)
    suspend fun updateUser(user: User)
    suspend fun deleteUser(user: User)
    suspend fun getUserStatistics(): UserStatistics
}

data class UserStatistics(
    val totalUsers: Int,
    val adminCount: Int,
    val regularUserCount: Int
)

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {
    
    override fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    
    override fun getAdminUsers(): Flow<List<User>> = userDao.getAdminUsers()
    
    override fun getRegularUsers(): Flow<List<User>> = userDao.getRegularUsers()
    
    override suspend fun getUserById(userId: String): User? = userDao.getUserById(userId)
    
    override suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    
    override suspend fun insertUser(user: User) = userDao.insertUser(user)
    
    override suspend fun updateUser(user: User) = userDao.updateUser(user)
    
    override suspend fun deleteUser(user: User) = userDao.deleteUser(user)
    
    override suspend fun getUserStatistics(): UserStatistics {
        val totalUsers = userDao.getUserCount()
        val adminCount = userDao.getAdminCount()
        val regularUserCount = totalUsers - adminCount
        
        return UserStatistics(
            totalUsers = totalUsers,
            adminCount = adminCount,
            regularUserCount = regularUserCount
        )
    }
}
