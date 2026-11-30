package com.semenova.vkandroidproject.data.repository

import com.semenova.vkandroidproject.data.local.AppDao
import com.semenova.vkandroidproject.data.local.AppItemDbModel
import com.semenova.vkandroidproject.data.mapper.toAppItemEntity
import com.semenova.vkandroidproject.data.mapper.dtoToAppItems
import com.semenova.vkandroidproject.data.mapper.toAppItemsDbModels
import com.semenova.vkandroidproject.data.remote.AppsApiService
import com.semenova.vkandroidproject.data.test.AppItemDto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.IOException

@ExtendWith(MockitoExtension::class)
class AppRepositoryImplTest {
    
    @Mock
    lateinit var apiService: AppsApiService
    @Mock
    lateinit var dao: AppDao
    
    private lateinit var repository: AppRepositoryImpl
    
    @BeforeEach
    fun setUp() {
        repository = AppRepositoryImpl(apiService, dao)
    }
    
    @Test
    fun `getAllApps loads from api and inserts into db when db is empty`() = runTest {
        val dtos = listOf(AppItemDto(id = "1"), AppItemDto(id = "2"))
        val dbModels = dtos.toAppItemsDbModels()
        whenever(dao.count()).thenReturn(0)
        whenever(apiService.getApps()).thenReturn(dtos)
        whenever(dao.getAll()).thenReturn(flowOf(dbModels))
        
        val result = repository.getAllApps().first()
        
        verify(apiService).getApps()
        verify(dao).insert(dbModels)
        assertEquals(dbModels.map { it.toAppItemEntity() }, result)
    }
    
    @Test
    fun `getAllApps does not call api when db is not empty`() = runTest {
        val dbModels = listOf(AppItemDto(id = "1")).toAppItemsDbModels()
        whenever(dao.count()).thenReturn(1)
        whenever(dao.getAll()).thenReturn(flowOf(dbModels))
        
        val result = repository.getAllApps().first()
        
        verify(apiService, never()).getApps()
        assertEquals(dbModels.map { it.toAppItemEntity() }, result)
    }
    
    @Test
    fun `getAllApps returns empty list when api fails and db is empty`() = runTest {
        whenever(dao.count()).thenReturn(0)
        whenever(apiService.getApps()).thenAnswer { throw IOException("NO NETWORK") }
        whenever(dao.getAll()).thenReturn(flowOf(emptyList()))
        
        val result = repository.getAllApps().first()
        
        assertTrue(result.isEmpty())
    }
    @Test
    fun `getAppItemById maps dto to domain`() = runTest {
        val dto = AppItemDto()
        whenever(apiService.getAppById("1")).thenReturn(dto)
        
        val result = repository.getAppItemById("1")
        
        assertEquals(dto.toAppItemEntity(), result)
    }
    
    @Test
    fun `getAppItemById returns default item when api fails`() = runTest {
        whenever(apiService.getAppById("1")).thenAnswer { throw IOException("NO NETWORK") }
        
        val result = repository.getAppItemById("1")
        
        assertEquals(AppItemDto().toAppItemEntity(), result)
    }
    
    @Test
    fun `loadRatingsSequentially returns rating per id`() = runTest {
        whenever(apiService.getRating("1")).thenReturn(4.5f)
        whenever(apiService.getRating("2")).thenReturn(3.0f)
        
        val result = repository.loadRatingsSequentially(listOf("1", "2"))
        
        assertEquals(mapOf("1" to 4.5f, "2" to 3.0f), result)
    }
    
    @Test
    fun `loadRatingsInParallel returns rating per id`() = runTest {
        whenever(apiService.getRating("1")).thenReturn(4.5f)
        whenever(apiService.getRating("2")).thenReturn(3.0f)
        
        val result = repository.loadRatingsInParallel(listOf("1", "2"))
        
        assertEquals(mapOf("1" to 4.5f, "2" to 3.0f), result)
    }
}