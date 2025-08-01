package com.code.book.worker

import android.content.Context
import androidx.work.*
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerInitializer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val workManager = WorkManager.getInstance(context)
    
    fun initializeWorkers() {
        // 启动定期数据同步任务
        startDataSyncWork()
        
        // 启动逾期检查任务
        startOverdueCheckWork()
    }
    
    private fun startDataSyncWork() {
        val dataSyncWork = DataSyncWorker.createPeriodicWorkRequest()
        
        workManager.enqueueUniquePeriodicWork(
            DataSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // 如果已存在则保持现有的
            dataSyncWork
        )
    }
    
    private fun startOverdueCheckWork() {
        val overdueCheckWork = OverdueCheckWorker.createPeriodicWorkRequest()
        
        workManager.enqueueUniquePeriodicWork(
            OverdueCheckWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            overdueCheckWork
        )
    }
    
    fun triggerManualDataSync() {
        val oneTimeWork = DataSyncWorker.createOneTimeWorkRequest()
        workManager.enqueue(oneTimeWork)
    }
    
    fun cancelAllWork() {
        workManager.cancelUniqueWork(DataSyncWorker.WORK_NAME)
        workManager.cancelUniqueWork(OverdueCheckWorker.WORK_NAME)
    }
    
    fun getWorkInfos() = workManager.getWorkInfosByTagLiveData("book_management")
}
