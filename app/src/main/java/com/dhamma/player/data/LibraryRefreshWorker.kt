package com.dhamma.player.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class LibraryRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = runCatching {
        LibraryRepository(applicationContext).refreshAll()
        Result.success()
    }.getOrElse { Result.retry() }
}
