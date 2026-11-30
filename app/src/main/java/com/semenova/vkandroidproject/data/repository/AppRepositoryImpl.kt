package com.semenova.vkandroidproject.data.repository

import android.util.Log
import com.semenova.vkandroidproject.data.local.AppDao
import com.semenova.vkandroidproject.data.mapper.toAppItemEntity
import com.semenova.vkandroidproject.data.mapper.toAppItemsDbModels
import com.semenova.vkandroidproject.data.mapper.dtoToAppItems
import com.semenova.vkandroidproject.data.remote.AppsApiService
import com.semenova.vkandroidproject.data.test.AppItemDto
import com.semenova.vkandroidproject.domain.AppItem
import com.semenova.vkandroidproject.domain.repository.AppRepository
import jakarta.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlin.coroutines.cancellation.CancellationException

class AppRepositoryImpl @Inject constructor(
    private val apiService: AppsApiService,
    private val appDao: AppDao
) : AppRepository {
    
    override suspend fun getAllApps(): Flow<List<AppItem>> {
        if (appDao.count() == 0) loadApps()
        return appDao.getAll().map { list -> list.map { it.toAppItemEntity() } }
    }
    
    override suspend fun getAppItemById(appId: String): AppItem {
        appDao.getById(appId)?.let { return it.toAppItemEntity() }
        return loadApp(appId).toAppItemEntity()
    }
    
    private suspend fun loadApps(): List<AppItemDto> {
        return try {
            val apps = apiService.getApps()
            appDao.insert(apps.toAppItemsDbModels())
            apps
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            Log.e("AppRepository", e.stackTraceToString())
            listOf<AppItemDto>()
        }
    }
    
    private suspend fun loadApp(id: String): AppItemDto {
        return try {
            apiService.getAppById(id)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            Log.e("AppRepository", e.stackTraceToString())
            AppItemDto()
        }
    }
    
    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        return ids.associateWith { id ->
            apiService.getRating(id)
        }
    }
    
    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> =
        coroutineScope {
            ids.map { id ->
                async {
                    id to apiService.getRating(id)
                }
            }.awaitAll().toMap()
        }
    
    override fun observeAppDetails(id: String): Flow<AppItem> {
        return appDao.observeById(id)
            .mapNotNull { it?.toAppItemEntity() }
    }
    
    override suspend fun changeFavouriteStatus(appId: String) {
        val currentEntity = appDao.observeById(appId).first()
        currentEntity?.let {
            appDao.setWishlist(appId, !it.isInWishlist)
        }
    }
}