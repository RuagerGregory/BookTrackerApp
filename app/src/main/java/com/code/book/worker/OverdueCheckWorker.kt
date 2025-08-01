package com.code.book.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.code.book.data.model.BorrowStatus
import com.code.book.data.repository.BorrowRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.concurrent.TimeUnit

@HiltWorker
class OverdueCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val borrowRepository: BorrowRepository
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            checkOverdueBooks()
            
            val outputData = workDataOf(
                KEY_CHECK_RESULT to "逾期检查完成",
                KEY_CHECK_TIME to System.currentTimeMillis()
            )
            
            Result.success(outputData)
        } catch (exception: Exception) {
            val outputData = workDataOf(
                KEY_CHECK_RESULT to "逾期检查失败: ${exception.message}"
            )
            Result.failure(outputData)
        }
    }
    
    private suspend fun checkOverdueBooks() {
        val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        
        // 获取所有当前借阅的图书
        val currentBorrowedBooks = borrowRepository.getBorrowRecordsByStatus(BorrowStatus.BORROWED).first()
        
        var overdueCount = 0
        
        // 检查每本书是否逾期
        for (record in currentBorrowedBooks) {
            if (record.dueDate < currentTime) {
                // 更新状态为逾期
                val updatedRecord = record.copy(
                    status = BorrowStatus.OVERDUE,
                    updatedAt = currentTime
                )
                borrowRepository.updateBorrowRecord(updatedRecord)
                overdueCount++
            }
        }
        
        // 这里可以发送通知给用户或管理员
        if (overdueCount > 0) {
            // 发送逾期通知
            sendOverdueNotification(overdueCount)
        }
    }
    
    private fun sendOverdueNotification(overdueCount: Int) {
        // 这里可以实现发送通知的逻辑
        // 例如：推送通知、邮件通知等
    }
    
    companion object {
        const val WORK_NAME = "overdue_check_work"
        const val KEY_CHECK_RESULT = "check_result"
        const val KEY_CHECK_TIME = "check_time"
        
        fun createPeriodicWorkRequest(): PeriodicWorkRequest {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(false) // 逾期检查比较重要，不需要等待电量充足
                .build()
            
            return PeriodicWorkRequestBuilder<OverdueCheckWorker>(
                repeatInterval = 1, // 每天执行一次
                repeatIntervalTimeUnit = TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.HOURS) // 1小时后开始执行
                .build()
        }
    }
}
