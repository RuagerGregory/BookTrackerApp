package com.code.book.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.code.book.data.repository.BookRepository
import com.code.book.data.repository.BorrowRepository
import com.code.book.data.repository.UserRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@HiltWorker
class DataSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val bookRepository: BookRepository,
    private val userRepository: UserRepository,
    private val borrowRepository: BorrowRepository
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            // 执行数据同步任务
            syncData()
            
            // 设置输出数据
            val outputData = workDataOf(
                KEY_SYNC_RESULT to "数据同步成功",
                KEY_SYNC_TIME to System.currentTimeMillis()
            )
            
            Result.success(outputData)
        } catch (exception: Exception) {
            // 如果是网络错误或临时错误，可以重试
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                val outputData = workDataOf(
                    KEY_SYNC_RESULT to "数据同步失败: ${exception.message}"
                )
                Result.failure(outputData)
            }
        }
    }
    
    private suspend fun syncData() {
        // 这里可以实现具体的数据同步逻辑
        // 例如：
        // 1. 同步图书数据到远程服务器
        // 2. 从远程服务器获取最新的图书信息
        // 3. 清理过期的数据
        // 4. 备份重要数据
        
        // 示例：获取统计信息并记录
        val bookStats = bookRepository.getBookStatistics()
        val userStats = userRepository.getUserStatistics()
        val borrowStats = borrowRepository.getBorrowStatistics()
        
        // 这里可以将统计信息发送到分析服务
        // 或者执行其他后台任务
    }
    
    companion object {
        const val WORK_NAME = "data_sync_work"
        const val KEY_SYNC_RESULT = "sync_result"
        const val KEY_SYNC_TIME = "sync_time"
        
        fun createPeriodicWorkRequest(): PeriodicWorkRequest {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()
            
            return PeriodicWorkRequestBuilder<DataSyncWorker>(
                repeatInterval = 6, // 每6小时执行一次
                repeatIntervalTimeUnit = TimeUnit.HOURS,
                flexTimeInterval = 1, // 允许1小时的灵活时间
                flexTimeIntervalUnit = TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.LINEAR,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()
        }
        
        fun createOneTimeWorkRequest(): OneTimeWorkRequest {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            return OneTimeWorkRequestBuilder<DataSyncWorker>()
                .setConstraints(constraints)
                .build()
        }
    }
}
