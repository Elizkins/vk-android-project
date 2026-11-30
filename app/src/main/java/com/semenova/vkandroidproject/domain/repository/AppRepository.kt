package com.semenova.vkandroidproject.domain.repository

import com.semenova.vkandroidproject.domain.AppItem
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    suspend fun getAllApps(): Flow<List<AppItem>>
    suspend fun getAppItemById(appId: String): AppItem
    suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float>
    suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float>
    
    fun observeAppDetails(id: String): Flow<AppItem>
    suspend fun changeFavouriteStatus(appId: String)
}