package com.example.data

import kotlinx.coroutines.flow.Flow

class ProgressRepository(private val progressDao: ProgressDao) {
    val allProgress: Flow<List<ProgressEntity>> = progressDao.getAllProgress()

    suspend fun getProgressForTopic(topicName: String): ProgressEntity? {
        return progressDao.getProgressForTopic(topicName)
    }

    suspend fun insertProgress(progress: ProgressEntity) {
        progressDao.insertProgress(progress)
    }

    suspend fun clearAll() {
        progressDao.clearAll()
    }
}
